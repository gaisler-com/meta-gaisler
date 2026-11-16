FILESEXTRAPATHS:prepend:gaisler := "${THISDIR}/files:"

SRC_URI:append:gaisler = " ${@bb.utils.contains('DISTRO_FEATURES', 'quiet-init', 'file://init-quiet.cfg', '', d)}"
