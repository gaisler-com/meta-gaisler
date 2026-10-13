require conf/machine/include/riscv/tune-riscv.inc

TUNEVALID[zca] = "Compressed integer subset of the C extension"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zca', '_zca', '', d)}"

TUNEVALID[zcd] = "Compressed double-precision load/store subset of the C extension"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zcd', '_zcd', '', d)}"

TUNEVALID[zfhmin] = "Minimal half-precision floating-point: transfer and convert only"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zfhmin', '_zfhmin', '', d)}"

TUNEVALID[zicntr] = "Base counters and timers extension"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zicntr', '_zicntr', '', d)}"

TUNEVALID[zihpm] = "Hardware performance counters extension"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zihpm', '_zihpm', '', d)}"

TUNEVALID[zkn] = "NIST algorithm suite scalar cryptography extension"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zkn', '_zkn', '', d)}"

TUNEVALID[zkt] = "Data-independent execution latency extension"
TUNE_RISCV_MARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'zkt', '_zkt', '', d)}"
