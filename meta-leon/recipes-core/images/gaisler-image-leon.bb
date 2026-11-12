SUMMARY = "Frontgrade Gaisler LEON system image (Linux + rootfs)"

require recipes-core/images/gaisler-image-base.bb

IMAGE_FSTYPES += "ext4"

# The RAM image GRMON and TSIM boot
do_build[depends] += "linux-ramimage:do_deploy"

COMPATIBLE_MACHINE = "leon"
