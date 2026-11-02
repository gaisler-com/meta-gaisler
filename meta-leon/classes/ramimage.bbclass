# RAM image type (ramimage) used for booting Frontgrade Gaisler LEON boards.
#
# mklinuximg wraps the kernel ELF in a small loader that GRMON/TSIM can load
# and run directly, so no separate bootloader is deployed for LEON.

do_image_ramimage[depends] += "mklinuximg-native:do_populate_sysroot"
do_image_ramimage[depends] += "virtual/kernel:do_deploy"

DEPENDS += "mklinuximg-native virtual/cross-cc"

GAISLER_MKLINUXIMG_BASE ?= "0x40000000"
GAISLER_MKLINUXIMG_BASE[doc] = "Linux Base Address. Optional physical base address. \
The Linux kernel will be placed at this address in main memory. \
The default is 0x40000000."
GAISLER_MKLINUXIMG_CMDLINE ?= "${CMDLINE_CONSOLE}"
GAISLER_MKLINUXIMG_CMDLINE[doc] = "Commandline to pass to the kernel"
GAISLER_MKLINUXIMG_XML ?= ""
GAISLER_MKLINUXIMG_XML[doc] = "XML file with device tree additions"
GAISLER_MKLINUXIMG_ARGS ?= ""
GAISLER_MKLINUXIMG_ARGS[doc] = "Additional arguments to pass to the mklinuximg call"

do_image_ramimage[file-checksums] += "${@'${GAISLER_MKLINUXIMG_XML}:True' if d.getVar('GAISLER_MKLINUXIMG_XML') else ''}"

GAISLER_MKLINUXIMG_KERNEL ?= "${@bb.utils.contains('INITRAMFS_IMAGE_BUNDLE', '1', '${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE}-initramfs-${MACHINE}.bin', '${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE}-${MACHINE}.bin', d)}"
GAISLER_MKLINUXIMG_RAMIMAGE ?= "${@bb.utils.contains('INITRAMFS_IMAGE_BUNDLE', '1', '${IMGDEPLOYDIR}/${IMAGE_BASENAME}-initramfs-${MACHINE}.ram', '${IMGDEPLOYDIR}/${IMAGE_BASENAME}-${MACHINE}.ram', d)}"

IMAGE_CMD:ramimage() {
    xml="${GAISLER_MKLINUXIMG_XML}"
    CFLAGS="-I${STAGING_INCDIR}/linux -I${STAGING_INCDIR}" \
    CROSS_COMPILE=${STAGING_BINDIR_TOOLCHAIN}/${TARGET_PREFIX} \
    mklinuximg "${GAISLER_MKLINUXIMG_KERNEL}" "${GAISLER_MKLINUXIMG_RAMIMAGE}" \
        -base "${GAISLER_MKLINUXIMG_BASE}" -cmdline "${GAISLER_MKLINUXIMG_CMDLINE}" \
        ${xml:+-xml "$xml"} -mcpu - ${GAISLER_MKLINUXIMG_ARGS}
}
