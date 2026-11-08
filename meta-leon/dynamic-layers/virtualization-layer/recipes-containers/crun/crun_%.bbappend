FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI:append:sparc = " \
    file://0001-linux-Tell-the-child-from-the-parent-after-clone-on-SPARC.patch \
"
