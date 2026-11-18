# Console settings shared by all Gaisler targets.
GAISLER_CONSOLE_BAUD ?= "115200"

# systemd's getty generator starts the console getty. A console entry
# would add serial-getty@console, which waits for a device udev never adds.
SERIAL_CONSOLES ?= "${@bb.utils.contains('DISTRO_FEATURES', 'systemd', '', '${GAISLER_CONSOLE_BAUD};console', d)}"
