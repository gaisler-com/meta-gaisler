SUMMARY = "mklinuximg: LEON Linux RAM Loader"
DESCRIPTION = "Supports Linux Kernels: 2.6.36 and later. Supports LEON SPARCv7 and SPARCv8 with/out hardware FPU"
LICENSE = "GPL-2.0-or-later"
LIC_FILES_CHKSUM = "file://doc/gpl-2.0.txt;md5=b234ee4d69f5fce4486a80fdaf4a4263 \
                    file://src/prom.c;beginline=5;endline=8;md5=9e72e9b0618520c46589d976c9ca1de6"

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
