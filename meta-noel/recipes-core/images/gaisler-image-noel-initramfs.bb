SUMMARY = "Gaisler NOEL-V initramfs image"
LICENSE = "MIT"

require recipes-core/images/gaisler-image-base.bb

IMAGE_LINGUAS = ""
IMAGE_FSTYPES = "${INITRAMFS_FSTYPES}"
IMAGE_NAME_SUFFIX = ""

# OpenSBI with the kernel that bundles this image. The kernel waits for
# the image, so only its do_build can wait for OpenSBI.
do_build[depends] += "${@'opensbi:do_build' if bb.utils.to_boolean(d.getVar('INITRAMFS_IMAGE_BUNDLE')) else ''}"

# The boot file in the image's SBOM
inherit gaisler-boot-spdx
GAISLER_BOOT_SPDX_FILES = "${@'opensbi:fw_payload.elf' if bb.utils.to_boolean(d.getVar('INITRAMFS_IMAGE_BUNDLE')) else ''}"

IMAGE_INSTALL += "packagegroup-gaisler-boot"
inherit core-image

IMAGE_ROOTFS_SIZE = "8192"
IMAGE_ROOTFS_EXTRA_SPACE = "0"

IMAGE_DEVICE_TABLES = "${THISDIR}/files/device_table-noel.txt"
USE_DEVFS = "0"
