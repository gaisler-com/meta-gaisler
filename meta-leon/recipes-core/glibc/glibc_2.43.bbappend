FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

# The clone3 wrapper for sparc, and the syscall list from glibc 2.44 that
# gives sparc __NR_clone3: glibc takes syscall numbers from its own
# arch-syscall.h, not from the kernel headers.
SRC_URI:append:sparc = " \
    file://0001-Update-syscall-lists-for-Linux-7.1.patch \
    file://0002-sparc-Add-the-clone3-wrapper.patch \
"
