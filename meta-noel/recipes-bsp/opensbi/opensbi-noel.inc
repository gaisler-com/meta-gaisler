# The NOEL-V patches and payload setup of OpenSBI.

# The payload is the machine's kernel, so build OpenSBI per machine.
PACKAGE_ARCH = "${MACHINE_ARCH}"

SRC_URI:append = " file://0001-Revert-firmware-remove-copy-base-relocation.patch \
                   file://0002-serial-gaisler-Add-shared-regions.patch \
                   file://0003-Add-default-commit-with-most-things-disabled.patch \
                   file://0004-lib-utils-irqchip-Skip-empty-delegation-slots-when-a.patch"

require recipes-bsp/opensbi/include/opensbi-noel-payloads.inc

EXTRA_OEMAKE:append = " ${@riscv_get_extra_oemake_fw(d)}"

COMPATIBLE_MACHINE = "noel64|noel32"
do_compile[depends] += "${@'virtual/kernel:do_deploy' if d.getVar('INITRAMFS_IMAGE_BUNDLE') == '1' else ''}"

# The payload is the kernel: link its build in the SPDX
do_create_spdx[depends] += "${@'virtual/kernel:do_create_spdx' if d.getVar('INITRAMFS_IMAGE_BUNDLE') == '1' else ''}"
