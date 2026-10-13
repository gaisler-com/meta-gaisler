SUMMARY = "Frontgrade Gaisler LEON system image (Linux + rootfs)"

require recipes-core/images/gaisler-image-base.bb

inherit ramimage

IMAGE_FSTYPES += "ext4 ramimage"

COMPATIBLE_MACHINE = "leon"
