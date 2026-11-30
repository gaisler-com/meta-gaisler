SUMMARY = "Frontgrade Gaisler system image (OpenSBI + Linux + initramfs)"

require recipes-core/images/gaisler-image-base.bb

do_image[depends] += "opensbi:do_deploy"
do_build[depends] += "opensbi:do_build"

# The boot file in the image's SBOM
inherit gaisler-boot-spdx
GAISLER_BOOT_SPDX_FILES = "opensbi:fw_payload.elf"

IMAGE_FSTYPES += "ext4"

COMPATIBLE_MACHINE = "noel64|noel32"
