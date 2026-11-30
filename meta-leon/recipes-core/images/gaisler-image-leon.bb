SUMMARY = "Frontgrade Gaisler LEON system image (Linux + rootfs)"

require recipes-core/images/gaisler-image-base.bb

IMAGE_FSTYPES += "ext4"

# The RAM image GRMON and TSIM boot
do_build[depends] += "linux-ramimage:do_build"

# The boot file in the image's SBOM
inherit gaisler-boot-spdx
GAISLER_BOOT_SPDX_FILES = "linux-ramimage:${GAISLER_RAMIMAGE}"

COMPATIBLE_MACHINE = "leon"
