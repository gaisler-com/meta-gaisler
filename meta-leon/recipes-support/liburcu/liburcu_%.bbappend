FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI:append:sparc =  " file://0001-Added-LEON-arch-support.patch"