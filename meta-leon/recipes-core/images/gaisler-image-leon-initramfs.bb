SUMMARY = "Frontgrade Gaisler LEON initramfs image"
LICENSE = "MIT"

require recipes-core/images/gaisler-image-base.bb

IMAGE_LINGUAS = ""
IMAGE_FSTYPES = "${INITRAMFS_FSTYPES}"
IMAGE_NAME_SUFFIX = ""

IMAGE_INSTALL += "packagegroup-gaisler-boot"
inherit core-image

IMAGE_ROOTFS_SIZE = "8192"
IMAGE_ROOTFS_EXTRA_SPACE = "0"

IMAGE_DEVICE_TABLES = "${THISDIR}/files/device_table-leon.txt"
USE_DEVFS = "0"

# The RAM image of the kernel that bundles this image. The kernel waits
# for the image, so only its do_build can wait for the RAM image.
do_build[depends] += "${@'linux-ramimage:do_deploy' if bb.utils.to_boolean(d.getVar('INITRAMFS_IMAGE_BUNDLE')) else ''}"

COMPATIBLE_MACHINE = "leon"
