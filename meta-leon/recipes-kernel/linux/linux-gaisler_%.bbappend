FILESEXTRAPATHS:prepend:leon := "${THISDIR}/files:"

require ${THISDIR}/leon-bundle-initramfs.inc

KBUILD_DEFCONFIG:leon = "leon_defconfig"

# leon3/leon5 are tunes rather than overrides, so select on TUNE_FEATURES:
# this stays correct for the SoC machines (leon-gr740, leon-gr765) too.
SRC_URI:append:leon = " ${@bb.utils.contains('TUNE_FEATURES', 'leon5', \
    'file://leon5.cfg', 'file://leon3.cfg', d)}"

KERNEL_FEATURES:remove:leon = "cfg/virtio.scc"
