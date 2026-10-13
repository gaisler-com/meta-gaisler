SUMMARY = "Frontgrade Gaisler LEON minimal initramfs image"
LICENSE = "MIT"

require recipes-core/images/gaisler-image-base.bb

# A real init system: busybox init + inittab + boot scripts + console setup
PACKAGE_INSTALL += " ${ROOTFS_BOOTSTRAP_INSTALL}"
IMAGE_LINGUAS = ""
IMAGE_FSTYPES = "${INITRAMFS_FSTYPES}"
IMAGE_NAME_SUFFIX = ""

PACKAGE_INSTALL:append = " packagegroup-gaisler-boot"
PACKAGE_INSTALL:append = " ${IMAGE_INSTALL}"
inherit core-image

IMAGE_ROOTFS_SIZE = "8192"
IMAGE_ROOTFS_EXTRA_SPACE = "0"

IMAGE_DEVICE_TABLES = "${THISDIR}/files/device_table-leon.txt"
USE_DEVFS = "0"

COMPATIBLE_MACHINE = "leon"
