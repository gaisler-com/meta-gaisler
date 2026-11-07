FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI:append:sparc = " file://0001-stress-regs-Make-sparc-implementation-work-on-sparc3.patch"
