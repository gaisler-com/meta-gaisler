# Console selection shared by all Gaisler targets.
#
# Which serial driver claims the console decides the tty name:
#   8250/16550 UARTs | '8250/16550'        | ttyS0, ttyS1, ...
#   Gaisler APBUART  | 'apbuart'           | ttyGR0, ...
# On SPARC the APBUART driver registers as ttyS, so 'ttyS' is the right
# default there too. Boards override in their machine conf, or the user in
# local.conf, by setting:
# GAISLER_UART_TYPE  ?= "apbuart"
GAISLER_UART_INDEX ?= "0"
GAISLER_CONSOLE_BAUD ?= "115200"
GAISLER_TTY_PREFIX = "${@{'8250/16550':'ttyS','apbuart':'ttyGR'}.get(d.getVar('GAISLER_UART_TYPE'),'ttyS')}"
SERIAL_CONSOLES = "${GAISLER_CONSOLE_BAUD};${GAISLER_TTY_PREFIX}${GAISLER_UART_INDEX}"

# Kernel cmdline console + serial-getty check
CMDLINE_CONSOLE       = "console=${GAISLER_TTY_PREFIX}${GAISLER_UART_INDEX},${GAISLER_CONSOLE_BAUD}"
SERIAL_CONSOLES_CHECK = "${GAISLER_TTY_PREFIX}${GAISLER_UART_INDEX}"
