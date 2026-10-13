SUMMARY = "Gaisler base boot package set"

inherit packagegroup

RDEPENDS:${PN} = "\
    init-ifupdown \
    busybox-udhcpc \
    "
