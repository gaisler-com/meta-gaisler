TEST_TARGET    = "GrmonTarget"
TEST_TARGET_IP ??= ""
TEST_SUITES    = "ping ssh noel_system_test"
export TEST_TARGET_IP
export GRMON_TARGET_IP ??= ""
export GRMON_BIN       ??= "/gsl/tools/bin64/grmon"
export GRMON_OPTIONS
export GRMON_LOAD

inherit python3-dir

TESTIMAGEDEPENDS += "python3-pexpect-native:do_populate_sysroot python3-ptyprocess-native:do_populate_sysroot"

# bitbake's Python may be buildtools', which has no pexpect.
python gaisler_testimage_pexpect() {
    import sys
    sys.path.insert(0, d.expand('${STAGING_LIBDIR_NATIVE}/${PYTHON_DIR}/site-packages'))
}
do_testimage[prefuncs] += "gaisler_testimage_pexpect"
