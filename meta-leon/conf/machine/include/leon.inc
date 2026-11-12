require conf/machine/include/leon-tunes.inc
require conf/machine/include/gaisler-console.inc

GAISLER_TARGET = "leon"

# Shared override for every LEON machine (leon3, leon5, leon-gr740, ...),
# so recipes can key on ":leon" instead of listing each machine.
MACHINEOVERRIDES =. "leon:"

PREFERRED_PROVIDER_virtual/kernel = "linux-gaisler"

# glibc builds its static start files as PIC when gcc defaults to PIE.
GCCPIE = ""

KERNEL_IMAGETYPE = "vmlinux"

# LEON boots a RAM image produced by mklinuximg rather than a bootloader.
PREFERRED_PROVIDER_virtual/bootloader = ""

INITRAMFS_IMAGE        ?= ""
INITRAMFS_IMAGE_BUNDLE ?= "0"
INITRAMFS_DEPLOY       = "0"
INITRAMFS_FSTYPES      = "cpio.gz"

# --- Machine features ---
MACHINE_FEATURES = "serial"
MACHINE_FEATURES_OPTED_OUT = "rtc"
MACHINE_EXTRA_RRECOMMENDS += " kernel-modules"

# --- Timers ---
# High resolution timers on LEON need the GPTIMER timer driver: a
# PREEMPT_RT kernel (GAISLER_PREEMPT_RT) gets it and the up-counter
# clocksource.
GRLIB_KERNEL_DRIVERS:append = "${@' gptimer-timer leon-clksrc' if bb.utils.to_boolean(d.getVar('GAISLER_PREEMPT_RT')) else ''}"

# --- RAM image ---
# The RAM image linux-ramimage deploys: the kernel, with the bundled
# initramfs if any, wrapped by mklinuximg for GRMON and TSIM. With a
# bundled initramfs it is named after that image, for example
# gaisler-image-leon-initramfs-<machine>.ram or
# core-image-minimal-initramfs-<machine>.ram, and otherwise
# vmlinux-<machine>.ram.
GAISLER_RAMIMAGE ?= "${@d.getVar('INITRAMFS_IMAGE').removesuffix('-initramfs') + '-initramfs' if bb.utils.to_boolean(d.getVar('INITRAMFS_IMAGE_BUNDLE')) else d.getVar('KERNEL_IMAGETYPE')}-${MACHINE}.ram"

# --- GRMON (testimage) ---
GRMON_OPTIONS ?= "-nb"
GRMON_LOAD ?= "load ${DEPLOY_DIR_IMAGE}/${GAISLER_RAMIMAGE}; run"
