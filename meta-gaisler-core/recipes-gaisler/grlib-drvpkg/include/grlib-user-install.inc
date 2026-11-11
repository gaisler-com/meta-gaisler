SUMMARY = "GRLIB userspace applications"

LICENSE = "CLOSED"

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
