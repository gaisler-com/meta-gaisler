SUMMARY     = "Frontgrade Gaisler GRLIB modules package group"
DESCRIPTION = "Package group containing all GRLIB kernel modules"
LICENSE     = "MIT"


inherit packagegroup

RDEPENDS:${PN} = " \
    kernel-module-grspw \
    kernel-module-grspw-router \
    kernel-module-grspw-user \
    kernel-module-grspfi \
    kernel-module-grspfi-drv \
    kernel-module-maplib \
"

RRECOMMENDS:${PN} = "\
    kernel-module-regmap-mmio \
"
