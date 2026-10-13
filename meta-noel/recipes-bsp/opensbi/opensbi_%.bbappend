FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append = " file://0001-Revert-firmware-remove-copy-base-relocation.patch \
                   file://0002-serial-gaisler-Add-shared-regions.patch \
                   file://0003-Add-default-commit-with-most-things-disabled.patch \
                   file://0004-lib-utils-irqchip-Skip-empty-delegation-slots-when-a.patch"

# Out-of-tree patches - ignore patch status checks
ERROR_QA:remove = "patch-status"
WARN_QA:remove = "patch-status"

require recipes-bsp/opensbi/include/opensbi-noel-payloads.inc

EXTRA_OEMAKE:append = " ${@riscv_get_extra_oemake_fw(d)}"

COMPATIBLE_MACHINE = "noel64|noel32"
do_compile[depends] += "${@'virtual/kernel:do_deploy' if d.getVar('INITRAMFS_IMAGE_BUNDLE') == '1' else ''}"
