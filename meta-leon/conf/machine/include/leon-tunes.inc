# SPARC / LEON tune definitions.
#
# oe-core carries no sparc tune files, so the architecture basics live here
# alongside the LEON-specific tunes rather than in conf/machine/include/sparc/.

DEFAULTTUNE ?= "leon3"

TUNE_PKGARCH = "${TUNE_PKGARCH:tune-${DEFAULTTUNE}}"

TUNEVALID[v8] = "Enable instructions for SPARC V8"

TUNEVALID[m32] = "SPARC 32-bit environment"
TUNE_CCARGS .= "${@bb.utils.contains('TUNE_FEATURES', 'm32', ' -m32', '', d)}"
TUNE_ARCH .= "${@bb.utils.contains('TUNE_FEATURES', 'm32', 'sparc', '', d)}"

TUNEVALID[fpu-hard] = "Use hardware FPU."
TUNE_CCARGS .= "${@bb.utils.contains('TUNE_FEATURES', 'fpu-hard', ' -mhard-float', '', d)}"

# GCC has no -mcpu=leon4; LEON4 (GR740) is built as leon3.
TUNEVALID[leon3] = "Enable LEON3/LEON4 specific processor optimizations"
TUNE_CCARGS .= "${@bb.utils.contains('TUNE_FEATURES', 'leon3', ' -mcpu=leon3', '', d)}"

TUNEVALID[leon5] = "Enable LEON5 specific processor optimizations"
TUNE_CCARGS .= "${@bb.utils.contains('TUNE_FEATURES', 'leon5', ' -mcpu=leon5', '', d)}"

# Basic tune definitions
AVAILTUNES += "sparc leon3 leon5"

TUNE_FEATURES:tune-sparc = "v8 m32 fpu-hard"
BASE_LIB:tune-sparc = "lib"
TUNE_PKGARCH:tune-sparc = "sparc"
PACKAGE_EXTRA_ARCHS:tune-sparc = "sparc"

# qemu-sparc defaults to a CPU without CASA, so anything built with
# -mcpu=leon3/leon5 dies with SIGILL under the qemuwrapper that meson and
# libc-package use to run target binaries at build time. QEMU has no LEON5
# model; LEON5 is also SPARC V8 with CASA, so LEON3 emulation covers it.
QEMU_EXTRAOPTIONS:tune-leon3 = " -cpu LEON3"
QEMU_EXTRAOPTIONS:tune-leon5 = " -cpu LEON3"
QEMU_TARGETS:append:pn-qemu-native = " sparc"
QEMU_TARGETS:append:pn-nativesdk-qemu = " sparc"
QEMU_TARGETS:append:pn-qemu = " sparc"
QEMU_TARGETS:append:pn-qemu-system-native = " sparc"
SRC_URI:append:pn-qemu-system-native = " file://0001-hw-sparc-leon3-Set-sp-to-end-of-RAM-in-the-kernel-bo.patch"

TUNE_FEATURES:tune-leon3 = "v8 m32 fpu-hard leon3"
BASE_LIB:tune-leon3 = "lib"
TUNE_PKGARCH:tune-leon3 = "leon3"
PACKAGE_EXTRA_ARCHS:tune-leon3 = "${PACKAGE_EXTRA_ARCHS:tune-sparc} leon3"

TUNE_FEATURES:tune-leon5 = "v8 m32 fpu-hard leon5"
BASE_LIB:tune-leon5 = "lib"
TUNE_PKGARCH:tune-leon5 = "leon5"
PACKAGE_EXTRA_ARCHS:tune-leon5 = "${PACKAGE_EXTRA_ARCHS:tune-sparc} leon5"
