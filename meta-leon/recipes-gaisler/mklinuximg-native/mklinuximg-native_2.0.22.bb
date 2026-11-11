SUMMARY = "mklinuximg: LEON Linux RAM Loader"
DESCRIPTION = "Supports Linux Kernels: 2.6.36 and later. Supports LEON SPARCv7 and SPARCv8 with/out hardware FPU"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/GPL-2.0-only;md5=801f80980d171dd6425610833a22dbe6"

inherit native

SRC_URI = "https://download.gaisler.com/anonftp/linux/linux-2.6/kernel/mklinuximg-${PV}.tar.bz2"
SRC_URI[sha256sum] = "a0cfbe84e967eb29949c792906e31d9c28cf331aa9d6788a50f2295592914f27"

S = "${UNPACKDIR}/mklinuximg-${PV}"

# mklinuximg is a source tree that is compiled at image-creation time against
# the target kernel, so it is shipped as-is rather than built here.
do_configure[noexec] = "1"
do_compile[noexec] = "1"

do_install() {
    install -d ${D}${bindir}
    cp -r ${S}/* ${D}${bindir}
}
