SUMMARY = "Gaisler base boot package set"

inherit packagegroup

RDEPENDS:${PN} = "\
    ${@bb.utils.contains('DISTRO_FEATURES', 'network-init', 'init-ifupdown', '', d)} \
    busybox-udhcpc \
    "
