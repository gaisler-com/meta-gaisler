import os
import time
import pexpect

from functools import wraps
from pexpect.exceptions import ExceptionPexpect

GRMON_PROMPT = "grmon4>"
LINUX_LOGIN  = "noel64 login: "
LINUX_PROMPT = "root@noel64:~#"
LINUX_USER   = "root"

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

class GrmonTimeoutException(Exception):
    pass

class GrmonExitException(Exception):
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
            self.logger.error(f'Last output before timeout: {repr(self.child.before[-500:])}')
            raise GrmonProcessException(e)
    return wrapper

def handle_expect_exception(func):
    @wraps(func)
    def wrapper(self, *args, **kwargs):
        try:
            return func(self, *args, **kwargs)
        except pexpect.TIMEOUT:
            self.logger.error(f'{func.__name__} timed out and the last output is: {repr(self.child.before[-50:])}')
            raise GrmonTimeoutException(f'{func.__name__} timed out.')
        except pexpect.EOF:
            self.logger.error(f'{func.__name__} process exited unexpectedly and the last output is: {repr(self.child.before[-50:])}')
            raise GrmonExitException(f'{func.__name__} process exited unexpectedly')
    return wrapper

class GrmonTarget:
    ''' Yocto NOEL-V test target using pexpect to drive GRMON '''

    def __init__(self, logger, target_ip, server_ip, bootlog, **kwargs):
        self.logger    = logger
        self.child     = None
        self.ip = target_ip
        self.bootlog = bootlog

        os.environ['PATH'] = f"/usr/bin:/bin:/usr/sbin:/sbin:{os.environ.get('PATH', '')}"

        self.grmon_ip = os.environ.get("GRMON_TARGET_IP", "")
        if not self.grmon_ip:
            raise ValueError("Environment variable GRMON_TARGET_IP is not set")

        self.grmon_bin = os.environ.get("GRMON_BIN", "")
        if not self.grmon_bin:
            raise ValueError("Environment variable GRMON_BIN is not set")

        self.elf       = os.environ.get("GRMON_ELF", "")
        if not self.elf:
            raise ValueError("Environment variable GRMON_ELF is not set")

        self.dtb = os.environ.get("GRMON_BOARD_DTB", "")
        if not os.path.exists(self.dtb):
            raise FileNotFoundError(f"DTB file not found: {self.dtb}")


        self._spawned  = False
        self._booted   = False
        self._loggedin = False

    @handle_spawn_exception
    def _spawn(self):
        cmd_args = [
                "-eth", self.grmon_ip,
                "-nb",
                "-u",
                "-e", f"dtb {self.dtb}",
                "-e", f"load {self.elf};run",
                ]
        self.child = pexpect.spawn(
                self.grmon_bin,
                args=cmd_args,
                encoding="utf-8",
                timeout=120,
                echo=False,
                )
        self.child.logfile_read = open(self.bootlog, 'w')
        self._spawned = True

    def _wait_for_login(self, timeout=500):
        ''' Wait for Linux login prompt after board boots.'''

        self.logger.info("Waiting for login prompt...")
        idx = self.child.expect([LINUX_LOGIN, pexpect.TIMEOUT, pexpect.EOF]
                                + BOOT_FAILURES, timeout=timeout)
        if idx == 0:
            self._booted = True
            try:
                self.child.expect(LINUX_LOGIN, timeout=5)
            except pexpect.TIMEOUT:
                self.logger.info("No second prompt — proceeding")
            return

        if idx == 1:
            what = f"no login prompt after {timeout} s"
        elif idx == 2:
            what = "GRMON exited"
        else:
            what = BOOT_FAILURES[idx - 3]
            # Read the rest of the kernel's report into the log.
            self.child.expect([pexpect.TIMEOUT, pexpect.EOF], timeout=5)
        self.child.logfile_read.flush()
        with open(self.bootlog) as f:
            tail = "".join(f.readlines()[-20:])
        raise GrmonBootException(
            f"Boot failed: {what}. Last lines of {self.bootlog}:\n{tail}")

    @handle_expect_exception
    def _login(self, timeout=30):
        ''' Login as root. '''

        login_username = LINUX_USER + '\r'
        self.logger.info(f"SENDING: {login_username}")
        self.child.send(login_username)
        time.sleep(0.5)

        idx = self.child.expect([
            LINUX_PROMPT,
            "Login incorrect",
            LINUX_LOGIN,
            ], timeout=timeout)

        if idx == 0:
            self._loggedin = True

        elif idx == 1:
            raise GrmonExitException("Login incorrect")

        elif idx == 2:
            self.logger.warning(f'before : {repr(self.child.before)}')
            raise GrmonExitException("Back at login prompt")

    def _is_running(self):
        return self.child is not None and self.child.isalive()

    def start(self, params=None, runqemuparams=None, **kwargs):
        self.logger.info(f"Starting GRMON: {self.grmon_bin} -eth {self.grmon_ip} -nb -u -e 'dtb {self.dtb}' -e 'load {self.elf};run'")
        self._spawn()
        self._wait_for_login()
        self._login()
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
            if self._loggedin:
                self.logger.info("Send 'exit' to logout...")
                self.child.send('exit\r')
                try:
                    self.child.expect(LINUX_LOGIN, timeout=10)
                    self.logger.info("Logged out")
                except (pexpect.TIMEOUT, pexpect.EOF):
                    self.logger.warning("Could not logout cleanly")

            if self._booted:
                self.logger.info("Send Ctrl+C...")
                self.child.sendcontrol('c')
                try:
                    self.child.expect(GRMON_PROMPT, timeout=10)
                    self.logger.info("Send Ctrl+D...")
                    self.child.sendcontrol('d')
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

    def run(self, cmd, timeout=30, raw=False):
        ''' Run shell on target '''
        if not self._is_running():
            self.logger.error("GRMON process is not running")
            return False, ""

        self.logger.info(f'Running: {cmd}')
        self.child.send(cmd + '\r')

        try:
            self.child.expect(LINUX_PROMPT, timeout=timeout)
        except pexpect.TIMEOUT:
            self.logger.error(f'Command "{cmd}" timed out')
            raise GrmonTimeoutException(f'Command "{cmd}" timed out')
        except pexpect.EOF:
            raise GrmonExitException(f'Process exited during "{cmd}"')

        output = self.child.before.strip()
        lines  = output.splitlines()
        if lines and cmd in lines[0]:
            output = "\n".join(lines[1:]).strip()

        self.logger.info(f'Output: {output}')
        status = 1 if "error" in output.lower() else 0
        return status, output
