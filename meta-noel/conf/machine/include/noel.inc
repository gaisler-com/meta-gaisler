require noel-tunes.inc

PREFERRED_PROVIDER_virtual/kernel = "linux-noel"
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

# Console device for getty/login.
#   8250/16550 UARTs | '8250/16550'        | ttyS0, ttyS1, ...
#   Gaisler APBUART  | 'apbuart' (default) | | ttyGR0, ...
# Default: ttyS0. Boards override in their machine conf or user in local conf by setting:
# GAISLER_UART_TYPE  ?= "apbuart"
GAISLER_UART_INDEX ?= "0"
GAISLER_CONSOLE_BAUD ?= "115200"
GAISLER_TTY_PREFIX = "${@{'8250/16550':'ttyS','apbuart':'ttyGR'}.get(d.getVar('GAISLER_UART_TYPE'),'ttyS')}"
SERIAL_CONSOLES = "${GAISLER_CONSOLE_BAUD};${GAISLER_TTY_PREFIX}${GAISLER_UART_INDEX}"

# --- Machine features ---
MACHINE_FEATURES = "serial"
MACHINE_FEATURES:remove = "rtc"
MACHINE_EXTRA_RRECOMMENDS += " kernel-modules"

# Kernel cmdline console + serial-getty check (merged from noel-uart.inc)
CMDLINE_CONSOLE       = "console=${GAISLER_TTY_PREFIX}${GAISLER_UART_INDEX},${GAISLER_CONSOLE_BAUD}"
SERIAL_CONSOLES_CHECK = "${GAISLER_TTY_PREFIX}${GAISLER_UART_INDEX}"
