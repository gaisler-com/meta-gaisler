# Additional OpenSBI FW_* build knobs, driven by RISCV_SBI_* machine variables.
# Each knob is always passed to make: with its value if set, empty otherwise.
def riscv_get_extra_oemake_fw(d):
    args = []
    knobs = [
        ("PLATFORM_DEFCONFIG",     "RISCV_SBI_PLATFORM_DEFCONFIG"),
        ("FW_PAYLOAD",             "RISCV_SBI_FW_PAYLOAD"),
        ("FW_JUMP",                "RISCV_SBI_FW_JUMP"),
        ("FW_DYNAMIC",             "RISCV_SBI_FW_DYNAMIC"),
        ("FW_PAYLOAD_OFFSET",      "RISCV_SBI_FW_PAYLOAD_OFFSET"),
        ("FW_PAYLOAD_FDT_OFFSET",  "RISCV_SBI_FW_PAYLOAD_FDT_OFFSET"),
        ("FW_PAYLOAD_FDT_ADDR",    "RISCV_SBI_FW_PAYLOAD_FDT_ADDR"),
        ("FW_JUMP_OFFSET",         "RISCV_SBI_FW_JUMP_OFFSET"),
        ("FW_JUMP_FDT_OFFSET",     "RISCV_SBI_FW_JUMP_FDT_OFFSET"),
        ("FW_JUMP_FDT_ADDR",       "RISCV_SBI_FW_JUMP_FDT_ADDR"),
        ("FW_PIC",                 "RISCV_SBI_FW_PIC"),
    ]
    for make_arg, var in knobs:
        val = d.getVar(var) or ""
        args.append("%s=%s" % (make_arg, val.strip()))
    return " ".join(args)
