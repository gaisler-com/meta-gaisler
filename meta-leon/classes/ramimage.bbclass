# RAM image type (ramimage) used for booting Frontgrade Gaisler LEON boards.
#
# mklinuximg wraps the kernel ELF in a small loader that GRMON/TSIM can load
# and run directly, so no separate bootloader is deployed for LEON.

do_image_ramimage[depends] += "mklinuximg-native:do_populate_sysroot"
do_image_ramimage[depends] += "virtual/kernel:do_deploy"

DEPENDS += "mklinuximg-native virtual/cross-cc"

# Kernel command line for the two supported rootfs sources. The console part
# comes from the machine config (gaisler-console.inc) so it stays in sync with
# SERIAL_CONSOLES.
GAISLER_MKIMAGE_NFS_ROOT ?= "192.168.0.1:/home/exports/nfsroot"
GAISLER_MKIMAGE_NFS_IP   ?= "192.168.0.31:192.168.0.1::255.255.255.0:leon:eth0:none:192.168.0.1"
GAISLER_MKIMAGE_NFS_CMDLINE ?= "${CMDLINE_CONSOLE} root=/dev/nfs nfsroot=${GAISLER_MKIMAGE_NFS_ROOT},nolock,tcp,vers=3 rw ip=${GAISLER_MKIMAGE_NFS_IP}"
GAISLER_MKIMAGE_INITRAMFS_CMDLINE ?= "${CMDLINE_CONSOLE} root=/dev/ram0"
# RAM start address compiled into the loader as CONFIG_RAM_START. This is
# mklinuximg's own default; boards whose memory starts elsewhere set it in
# their machine config.
GAISLER_MKIMAGE_BASE_ADDRESS ?= "0x40000000"

GAISLER_LINUX_CMDLINE ?= "${@bb.utils.contains('INITRAMFS_IMAGE_BUNDLE', '1', '${GAISLER_MKIMAGE_INITRAMFS_CMDLINE}', '${GAISLER_MKIMAGE_NFS_CMDLINE}', d)}"
GAISLER_LINUX_IMAGE ?= "${@bb.utils.contains('INITRAMFS_IMAGE_BUNDLE', '1', '${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE}-initramfs-${MACHINE}.bin', '${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE}-${MACHINE}.bin', d)}"
GAISLER_LINUX_RAMIMAGE ?= "${@bb.utils.contains('INITRAMFS_IMAGE_BUNDLE', '1', '${IMGDEPLOYDIR}/${IMAGE_BASENAME}-initramfs-${MACHINE}.ram', '${IMGDEPLOYDIR}/${IMAGE_BASENAME}-${MACHINE}.ram', d)}"

IMAGE_CMD:ramimage() {
    CFLAGS="-I${STAGING_INCDIR}/linux -I${STAGING_INCDIR}" \
    CROSS_COMPILE=${STAGING_BINDIR_TOOLCHAIN}/${TARGET_PREFIX} \
    mklinuximg "${GAISLER_LINUX_IMAGE}" "${GAISLER_LINUX_RAMIMAGE}" \
        -base "${GAISLER_MKIMAGE_BASE_ADDRESS}" -cmdline "${GAISLER_LINUX_CMDLINE}" -mcpu -
}
