import os
import shlex
import shutil
import time
import pexpect

from functools import wraps
from pexpect.exceptions import ExceptionPexpect
from oeqa.core.target.ssh import OESSHTarget

GRMON_PROMPT = r"grmon\d+>"
LINUX_LOGIN  = " login:"

# A boot that prints one of these has failed. GRMON's prompt means it
# stopped the CPUs.
BOOT_FAILURES = [
    "Kernel panic",
    "Oops",
    "BUG:",
    "Unable to handle kernel",
    "AMBA plug&play not found",
    GRMON_PROMPT,
]

class GrmonProcessException(Exception):
    pass

class GrmonBootException(Exception):
    pass

def handle_spawn_exception(func):
    @wraps(func)
    def wrapper(self, *args, **kwargs):
        try:
            return func(self, *args, **kwargs)
        except ExceptionPexpect as e:
            self.logger.error(f'Failed to spawn GRMON: {e}')
            raise GrmonProcessException(e)
    return wrapper

class GrmonTarget(OESSHTarget):
    ''' Yocto test target booted by GRMON, with commands over SSH '''

    def __init__(self, logger, target_ip, server_ip, bootlog, **kwargs):
        super().__init__(logger, target_ip, server_ip, **kwargs)
        self.child     = None
        self.bootlog = bootlog

        if not self.ip:
            raise ValueError("TEST_TARGET_IP is not set")

        self.grmon_ip = os.environ.get("GRMON_TARGET_IP", "")
        if not self.grmon_ip:
            raise ValueError("Environment variable GRMON_TARGET_IP is not set")

        grmon = os.environ.get("GRMON_BIN", "")
        self.grmon_bin = shutil.which(grmon)
        if not self.grmon_bin:
            raise FileNotFoundError(
                f"GRMON '{grmon}' not found: set GRMON_BIN or add grmon to PATH")

        self.load = os.environ.get("GRMON_LOAD", "")
        if not self.load:
            raise ValueError("Environment variable GRMON_LOAD is not set")
        for cmd in self.load.split(';'):
            words = cmd.split()
            if words and words[0] in ("dtb", "load") and not os.path.isfile(words[-1]):
                raise FileNotFoundError(f"GRMON_LOAD: {cmd.strip()}: file not found")

        if "GRMON_OPTIONS" not in os.environ:
            raise ValueError("Environment variable GRMON_OPTIONS is not set")
        self.options = shlex.split(os.environ["GRMON_OPTIONS"])

        self._spawned  = False
        self._booted   = False

    @handle_spawn_exception
    def _spawn(self):
        cmd_args = [
                "-eth", self.grmon_ip,
                *self.options,
                "-u",
                "-e", self.load,
                ]
        self.logger.info(f"Starting GRMON: {shlex.join([self.grmon_bin, *cmd_args])}")
        self.child = pexpect.spawn(
                self.grmon_bin,
                args=cmd_args,
                encoding="utf-8",
                timeout=120,
                echo=False,
                )
        self.child.logfile_read = open(self.bootlog, 'w')
        self._spawned = True

    def _boot_failed(self, what):
        self.child.logfile_read.flush()
        with open(self.bootlog) as f:
            tail = "".join(f.readlines()[-20:])
        raise GrmonBootException(
            f"Boot failed: {what}. Last lines of {self.bootlog}:\n{tail}")

    def _wait_for_login(self, timeout=500):
        ''' Wait for Linux login prompt after board boots.'''

        self.logger.info("Waiting for login prompt...")
        idx = self.child.expect([LINUX_LOGIN, pexpect.TIMEOUT, pexpect.EOF]
                                + BOOT_FAILURES, timeout=timeout)
        if idx == 0:
            self._booted = True
            return

        if idx == 1:
            what = f"no login prompt after {timeout} s"
        elif idx == 2:
            what = "GRMON exited"
        else:
            what = self.child.after
            # Read the rest of the kernel's report into the log.
            self.child.expect([pexpect.TIMEOUT, pexpect.EOF], timeout=5)
        self._boot_failed(what)

    def _wait_for_ssh(self, timeout=300):
        ''' Wait for the SSH server, which may still create its host key. '''

        self.logger.info(f"Waiting for SSH on {self.ip}...")
        end = time.time() + timeout
        while time.time() < end:
            status, _ = self.run("true", timeout=10, ignore_ssh_fails=True)
            if status == 0:
                return
            time.sleep(5)
        self._boot_failed(f"no SSH on {self.ip} after {timeout} s")

    def _is_running(self):
        return self.child is not None and self.child.isalive()

    def start(self, params=None, runqemuparams=None, **kwargs):
        self._spawn()
        self._wait_for_login()
        self._wait_for_ssh()
        self.logger.info("Target ready for commands")

    def stop(self):
        if not self.child:
            self.logger.warning("GRMON never started")
            return

        if not self._is_running():
            self.logger.warning("GRMON already stopped")
            self.child.close()
            self.child.logfile_read.close()
            return
        try:
            if self._booted:
                self.logger.info("Send Ctrl+C...")
                self.child.sendcontrol('c')
                try:
                    self.child.expect(GRMON_PROMPT, timeout=10)
                    self.logger.info("Send quit...")
                    self.child.send('quit\r')
                    self.child.expect(pexpect.EOF, timeout=10)
                    self.logger.info("GRMON exited cleanly")

                except (pexpect.TIMEOUT, pexpect.EOF):
                    self.logger.warning("Terminate GRMON")
                    self.child.terminate(force=True)

            elif self._spawned:
                self.child.terminate(force=True)

        except Exception as e:
            self.logger.warning(f'Exception during stop: {e}')
            try:
                self.child.terminate(force=True)
            except Exception:
                pass

        finally:
            self.child.close()
            self.child.logfile_read.close()
            self.logger.info("GRMON stopped")
