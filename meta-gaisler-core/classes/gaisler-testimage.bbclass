TEST_TARGET    = "GrmonTarget"
TEST_TARGET_IP ??= ""
TEST_SUITES    = "ping ssh noel_system_test"
export TEST_TARGET_IP
export GRMON_TARGET_IP ??= ""
export GRMON_BIN       ??= "/gsl/tools/bin64/grmon"
export GRMON_ELF       ??= "${DEPLOY_DIR_IMAGE}/fw_payload.elf"
export GRMON_BOARD_DTB

