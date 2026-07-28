FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

SRC_URI:append = " ${@bb.utils.contains('DISTRO_FEATURES', 'quiet-init', 'file://init-quiet.cfg', '', d)}"
