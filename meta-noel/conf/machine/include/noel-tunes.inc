require conf/machine/include/riscv/tune-riscv.inc

TUNEVALID[zicond] = "Integer conditional operations"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zicond', '_zicond', '', d)}"

TUNEVALID[zfa] = "Additional floating-point instructions"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zfa', '_zfa', '', d)}"

TUNEVALID[zfbfmin] = "Scalar BF16 converts"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zfbfmin', '_zfbfmin', '', d)}"

TUNEVALID[zfh] = "Half-precision floating-point"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zfh', '_zfh', '', d)}"

TUNEVALID[zcb] = "Additional compressed instructions"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zcb', '_zcb', '', d)}"

TUNEVALID[zkn] = "NIST algorithm suite scalar cryptography extension"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zkn', '_zkn', '', d)}"
