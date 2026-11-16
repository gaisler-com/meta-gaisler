# oe-core's QEMU_TARGETS has no sparc, so qemu-native builds no qemu-sparc.
# meson's cross-compile wrapper (meson-qemuwrapper) needs it to run the test
# executables it builds, and without it recipes such as kmod fail do_configure
# with "Executables created by c compiler ... are not runnable".
QEMU_TARGETS:append:leon = " sparc"
