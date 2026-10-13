SUMMARY     = "Frontgrade Gaisler userspace tools package group"
DESCRIPTION = "Package group containing all Gaisler userspace tools and utilities"
LICENSE     = "CLOSED"


inherit packagegroup

RDEPENDS:${PN} = " \
    grlib-user \
"
