from oeqa.runtime.case import OERuntimeTestCase
from oeqa.core.decorator.depends import OETestDepends

class GaislerSystemTest(OERuntimeTestCase):
    ''' LEON and NOEL-V system tests '''

    @OETestDepends(['ssh.SSHTest.test_ssh'])
    def test_01_machine(self):
        ''' The kernel runs on the target's architecture '''
        status, output = self.target.run("uname -m")
        self.assertEqual(status, 0, output)
        self.assertEqual(output.strip(), self.td['TARGET_ARCH'])

    @OETestDepends(['ssh.SSHTest.test_ssh'])
    def test_02_eth0(self):
        ''' eth0 is UP '''
        status, output = self.target.run("ip a show eth0")
        self.assertEqual(status, 0, output)
        self.assertIn("UP", output)
