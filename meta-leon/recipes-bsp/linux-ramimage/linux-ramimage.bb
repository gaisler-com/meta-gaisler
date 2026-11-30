SUMMARY = "RAM image of the LEON kernel"
DESCRIPTION = "MKLINUXIMG is a tool that creates a RAM image with a second \
stage boot loader for LEON SPARC systems that sets up MMU and a way for the \
kernel to populate the device tree and continues to boot the Linux kernel. \
With INITRAMFS_IMAGE_BUNDLE the kernel carries its root filesystem and the \
RAM image boots the whole system. More information can be found in the \
user's manual: https://download.gaisler.com/products/leon-linux/doc/mklinuximg.pdf"
# The RAM image is the kernel and mklinuximg's boot loader
LICENSE = "GPL-2.0-only & GPL-2.0-or-later"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/GPL-2.0-only;md5=801f80980d171dd6425610833a22dbe6 \
                    file://${COMMON_LICENSE_DIR}/GPL-2.0-or-later;md5=fed54355545ffd980b814dab4a3b312c"

COMPATIBLE_MACHINE = "leon"
PACKAGE_ARCH = "${MACHINE_ARCH}"

inherit deploy nopackages

DEPENDS = "mklinuximg-native"

GAISLER_MKLINUXIMG_BASE ?= "0x40000000"
GAISLER_MKLINUXIMG_BASE[doc] = "Linux Base Address. Optional physical base address. \
The Linux kernel will be placed at this address in main memory. \
The default is 0x40000000."
GAISLER_MKLINUXIMG_CMDLINE ?= "console=ttyS0,${GAISLER_CONSOLE_BAUD}"
GAISLER_MKLINUXIMG_CMDLINE[doc] = "Commandline to pass to the kernel"
GAISLER_MKLINUXIMG_XML ?= ""
GAISLER_MKLINUXIMG_XML[doc] = "XML file with device tree additions"
GAISLER_MKLINUXIMG_ARGS ?= ""
GAISLER_MKLINUXIMG_ARGS[doc] = "Additional arguments to pass to the mklinuximg call"

# The mklinuximg options a driver of GRLIB_KERNEL_DRIVERS needs for its
# device tree nodes, as a flag by driver: the RAM image gets those of the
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

# The kernel the kernel recipe deploys: with the bundled initramfs, if any
GAISLER_MKLINUXIMG_KERNEL ?= "${KERNEL_IMAGETYPE}${@bb.utils.contains('INITRAMFS_IMAGE_BUNDLE', '1', '-initramfs', '', d)}-${MACHINE}.bin"

do_configure[noexec] = "1"

do_compile() {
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
    mklinuximg "${DEPLOY_DIR_IMAGE}/${GAISLER_MKLINUXIMG_KERNEL}" "${B}/${GAISLER_RAMIMAGE}" \
        -base "${GAISLER_MKLINUXIMG_BASE}" -cmdline "${GAISLER_MKLINUXIMG_CMDLINE}" \
        ${xml:+-xml "$xml"} -mcpu - ${GAISLER_MKLINUXIMG_ARGS} $drivers
}
do_compile[cleandirs] = "${B}"
do_compile[depends] += "virtual/kernel:do_deploy"
do_compile[file-checksums] += "${@'${GAISLER_MKLINUXIMG_XML}:True' if d.getVar('GAISLER_MKLINUXIMG_XML') else ''}"

do_deploy() {
    install -m 0644 ${B}/${GAISLER_RAMIMAGE} ${DEPLOYDIR}/
}
addtask deploy after do_compile before do_build

# The RAM image is made from the kernel: link its build in the SPDX
do_create_spdx[depends] += "virtual/kernel:do_create_spdx"
