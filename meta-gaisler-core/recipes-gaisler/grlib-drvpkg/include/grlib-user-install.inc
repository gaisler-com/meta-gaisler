SUMMARY = "GRLIB userspace applications"

# The applications are GPL-2.0-or-later. The uapi headers in the -dev package
# carry the Linux-syscall-note, so applications built with them are not
# covered by the GPL.
GRLIB_UAPI = "kernel/drivers/grlib/include/uapi/linux/grlib"
LICENSE = "GPL-2.0-or-later & GPL-2.0-with-Linux-syscall-note"
LICENSE:${PN} = "GPL-2.0-or-later"
LICENSE:${PN}-dev = "GPL-2.0-with-Linux-syscall-note"
LIC_FILES_CHKSUM = "\
    file://user/grspw_user/grspwlib.c;beginline=4;endline=10;md5=4bd0f699b82d77e36c664617fac2f4fe \
    file://${GRLIB_UAPI}/grspw_user.h;endline=1;md5=c5ae71fb5b4af592311f0350643aaef9 \
    file://${GRLIB_UAPI}/grspw_router.h;endline=1;md5=c5ae71fb5b4af592311f0350643aaef9 \
    file://${GRLIB_UAPI}/grspfi.h;endline=1;md5=20e24f5a6f1f8520d549d520eef5d4b7 \
"

require recipes-gaisler/grlib-drvpkg/include/grlib-drvpkg-src.inc

SRC_URI:append = " \
    ${GRLIB_DRVPKG_URI} \
"

S = "${UNPACKDIR}/grlib-linux-drvpkg-${GRLIB_DRV_PV}"

EXTRA_OEMAKE += "CC='${CC}' CFLAGS='${CFLAGS}' LDFLAGS='${LDFLAGS}'"

# The Makefiles append the driver package's include paths to CFLAGS.
do_compile() {
    for dir in grspw_user grspw_router grspfi_user; do
        oe_runmake -C ${S}/user/${dir} all
    done
}

do_install() {
    install -d ${D}${bindir}
    for bin in grspw128 grspw256 grspw512 grspw1k grspw2k \
               grspw4k grspw8k grspw16k grspw32k \
               grspw_dual128 grspw_dual1k grspw_dual32k grspw_api; do
        install -m 0755 ${S}/user/grspw_user/${bin} ${D}${bindir}/${bin}
    done
    for bin in spwrouter_custom_config spwrtr spwrtr_api; do
        install -m 0755 ${S}/user/grspw_router/${bin} ${D}${bindir}/${bin}
    done
    install -m 0755 \
        ${S}/user/grspfi_user/grspfi_user \
        ${D}${bindir}/grspfi_user
    install -d ${D}${datadir}/spwrtr
    install -m 0644 \
        ${S}/user/grspw_router/base.cfg \
        ${D}${datadir}/spwrtr/
    install -d ${D}${includedir}/linux/grlib
    install -m 0644 \
        ${S}/kernel/drivers/grlib/include/uapi/linux/grlib/*.h \
        ${D}${includedir}/linux/grlib/
}

FILES:${PN} = "\
    ${bindir}/grspw* \
    ${bindir}/spwrouter_custom_config \
    ${bindir}/spwrtr* \
    ${bindir}/grspfi_user \
    ${datadir}/spwrtr \
"
