import os
import unittest

from oeqa.utils.sshcontrol import SSHControl
from oeqa.runtime.case import OERuntimeTestCase
from oeqa.core.decorator.depends import OETestDepends

class NoelSystemTest(OERuntimeTestCase):
    ''' NOEL-V system tests '''

    def test_01_uname(self):
        ''' Kernel version contains noel '''
        status, output = self.tc.target.run("uname -r")
        self.assertIn("noel", output.lower())

    def test_02_eth0(self):
        ''' eth0 is UP '''
        status, output = self.tc.target.run("ip a show eth0")
        self.assertIn("UP", output)

    @OETestDepends(['ssh.SSHTest.test_ssh'])
    def test_03_ssh_uname(self):
        from oeqa.utils.sshcontrol import SSHControl

        ssh = SSHControl(
                ip=self.tc.target.ip,
                user='root',
                timeout=30,
        )
        status, output = ssh.run("uname -r")
        self.logger.info(f"SSH status: {status}")
        self.logger.info(f"SSH output: {output}")
