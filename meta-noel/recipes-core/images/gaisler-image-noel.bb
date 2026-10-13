SUMMARY = "Frontgrade Gaisler system image (OpenSBI + Linux + initramfs)"

require recipes-core/images/gaisler-image-base.bb

do_image[depends] += "opensbi:do_deploy"

IMAGE_FSTYPES += "ext4"

COMPATIBLE_MACHINE = "noel64|noel32"
