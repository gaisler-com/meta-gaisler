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

# The mklinuximg options a driver of GRLIB_KERNEL_DRIVERS needs for its
# device tree nodes, as a flag by driver: the image gets those of the
# drivers built.
GAISLER_MKLINUXIMG_DRIVER_ARGS[doc] = "mklinuximg options by GRLIB_KERNEL_DRIVERS driver"
GAISLER_MKLINUXIMG_DRIVER_ARGS[gptimer-timer] = "-hrtimers"
GAISLER_MKLINUXIMG_DRIVER_ARGS[irqamp5-timer] = "-hrtimers"
GAISLER_MKLINUXIMG_DRIVER_ARGS[leon-clksrc] = "-leon-clksrc"
GAISLER_MKLINUXIMG_DRIVER_ARGS[grcg] = "-clockgate"
GAISLER_MKLINUXIMG_DRIVER_ARGS[gptimer-wdt] = "-watchdog"
GAISLER_MKLINUXIMG_DRIVER_ARGS[grwatchdog] = "-watchdog"

def ramimage_driver_args(d):
    args = []
    for name, mode in gaisler.grlib.kernel_drivers(d).items():
        if mode == 'n':
            continue
        for arg in (d.getVarFlag('GAISLER_MKLINUXIMG_DRIVER_ARGS', name) or '').split():
            if arg not in args:
                args.append(arg)
    return ' '.join(args)

RAMIMAGE_DRIVER_ARGS = "${@ramimage_driver_args(d)}"
RAMIMAGE_DRIVER_ARGS[vardepvalue] = "${RAMIMAGE_DRIVER_ARGS}"

do_image_ramimage[file-checksums] += "${@'${GAISLER_MKLINUXIMG_XML}:True' if d.getVar('GAISLER_MKLINUXIMG_XML') else ''}"

GAISLER_MKLINUXIMG_KERNEL ?= "${@bb.utils.contains('INITRAMFS_IMAGE_BUNDLE', '1', '${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE}-initramfs-${MACHINE}.bin', '${DEPLOY_DIR_IMAGE}/${KERNEL_IMAGETYPE}-${MACHINE}.bin', d)}"
GAISLER_MKLINUXIMG_RAMIMAGE ?= "${@bb.utils.contains('INITRAMFS_IMAGE_BUNDLE', '1', '${IMGDEPLOYDIR}/${IMAGE_BASENAME}-initramfs-${MACHINE}.ram', '${IMGDEPLOYDIR}/${IMAGE_BASENAME}-${MACHINE}.ram', d)}"

IMAGE_CMD:ramimage() {
    xml="${GAISLER_MKLINUXIMG_XML}"
    # mklinuximg stops with its usage text on an option it does not know.
    # Pass a driver's option only if this mklinuximg has it, and warn
    # otherwise.
    drivers=
    for arg in ${RAMIMAGE_DRIVER_ARGS}; do
        if grep -q -- "$arg" "$(command -v mklinuximg)"; then
            drivers="$drivers $arg"
        else
            bbwarn "mklinuximg has no $arg: the drivers that need it get no device tree nodes"
        fi
    done
    CFLAGS="-I${STAGING_INCDIR}/linux -I${STAGING_INCDIR}" \
    CROSS_COMPILE=${STAGING_BINDIR_TOOLCHAIN}/${TARGET_PREFIX} \
    mklinuximg "${GAISLER_MKLINUXIMG_KERNEL}" "${GAISLER_MKLINUXIMG_RAMIMAGE}" \
        -base "${GAISLER_MKLINUXIMG_BASE}" -cmdline "${GAISLER_MKLINUXIMG_CMDLINE}" \
        ${xml:+-xml "$xml"} -mcpu - ${GAISLER_MKLINUXIMG_ARGS} $drivers
}
