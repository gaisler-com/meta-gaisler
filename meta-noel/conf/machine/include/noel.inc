require noel-tunes.inc

# Shared override for every NOEL-V machine (noel32, noel64, noelv-gr765),
# so recipes can key on ":noel" instead of listing each machine.
MACHINEOVERRIDES =. "noel:"

PREFERRED_PROVIDER_virtual/kernel = "linux-gaisler"
KERNEL_IMAGETYPE = "Image"

RISCV_SBI_PLAT ?= "generic"

# --- Board memory / boot addresses (from your .dts memory node) ---
RISCV_SBI_FW_TEXT_START         ?= "0x0"
RISCV_SBI_PLATFORM_DEFCONFIG    ?= "noel_defconfig"
RISCV_SBI_FW_PAYLOAD            ?= "y"
RISCV_SBI_FW_JUMP               ?= "y"
RISCV_SBI_FW_DYNAMIC            ?= "y"
RISCV_SBI_FW_PIC                ?= "n"
RISCV_SBI_PAYLOAD ?= "${@d.expand('${KERNEL_IMAGETYPE}-initramfs-${MACHINE}.bin') \ 
                     if d.getVar('INITRAMFS_IMAGE_BUNDLE') == '1' else \
                        d.expand('${KERNEL_IMAGETYPE}-${MACHINE}.bin')}"

require conf/machine/include/gaisler-console.inc

# --- Machine features ---
MACHINE_FEATURES = "serial"
MACHINE_FEATURES:remove = "rtc"
MACHINE_EXTRA_RRECOMMENDS += " kernel-modules"

# --- GRMON (testimage) ---
GRMON_OPTIONS ?= "-nswb"
GRMON_LOAD ?= "dtb ${GRMON_BOARD_DTB}; load ${DEPLOY_DIR_IMAGE}/fw_payload.elf; run"
