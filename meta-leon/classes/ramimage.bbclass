# RAM image type (ramimage) used for booting Frontgrade Gaisler LEON boards.
#
# mklinuximg wraps the kernel ELF in a small loader that GRMON/TSIM can load
# and run directly, so no separate bootloader is deployed for LEON.

do_image_ramimage[depends] += "mklinuximg-native:do_populate_sysroot"
do_image_ramimage[depends] += "virtual/kernel:do_deploy"

DEPENDS += "mklinuximg-native virtual/cross-cc"

GAISLER_MKLINUXIMG_INITRAMFS_CMDLINE ?= "${CMDLINE_CONSOLE} root=/dev/ram0"
# RAM start address compiled into the loader as CONFIG_RAM_START. This is
# mklinuximg's own default; boards whose memory starts elsewhere set it in
# their machine config.
GAISLER_MKLINUXIMG_BASE ?= "0x40000000"

GAISLER_MKLINUXIMG_CMDLINE ?= "${@bb.utils.contains('INITRAMFS_IMAGE_BUNDLE', '1', '${GAISLER_MKLINUXIMG_INITRAMFS_CMDLINE}', '${CMDLINE_CONSOLE}', d)}"
GAISLER_MKLINUXIMG_KERNEL ?= "${@bb.utils.contains('INITRAMFS_IMAGE_BUNDLE', '1', '${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE}-initramfs-${MACHINE}.bin', '${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE}-${MACHINE}.bin', d)}"
GAISLER_MKLINUXIMG_RAMIMAGE ?= "${@bb.utils.contains('INITRAMFS_IMAGE_BUNDLE', '1', '${IMGDEPLOYDIR}/${IMAGE_BASENAME}-initramfs-${MACHINE}.ram', '${IMGDEPLOYDIR}/${IMAGE_BASENAME}-${MACHINE}.ram', d)}"

IMAGE_CMD:ramimage() {
    CFLAGS="-I${STAGING_INCDIR}/linux -I${STAGING_INCDIR}" \
    CROSS_COMPILE=${STAGING_BINDIR_TOOLCHAIN}/${TARGET_PREFIX} \
    mklinuximg "${GAISLER_MKLINUXIMG_KERNEL}" "${GAISLER_MKLINUXIMG_RAMIMAGE}" \
        -base "${GAISLER_MKLINUXIMG_BASE}" -cmdline "${GAISLER_MKLINUXIMG_CMDLINE}" -mcpu -
}
