SUMMARY = "GRLIB userspace applications"

LICENSE = "CLOSED"

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

require recipes-gaisler/grlib-drvpkg/include/grlib-drvpkg-src.inc

SRC_URI:append = " \
    ${GRLIB_DRVPKG_URI} \
    file://0001-grlib-user-Provide-LD_FLAGS-when-linking-user-applic.patch \
"

S = "${UNPACKDIR}/grlib-linux-drvpkg-${GRLIB_DRV_PV}"

EXTRA_OEMAKE += "CC='${CC}' CFLAGS='${CFLAGS}' LDFLAGS='${LDFLAGS}'"

do_compile() {
    oe_runmake -C ${S}/user/grspw_user \
        CC="${CC}" \
        CFLAGS="${CFLAGS} \
                -DSPWLIB_PKT_EXTRA_DATA=1 \
                -I${S}/kernel/drivers/grlib/include" \
        LDFLAGS="${LDFLAGS}" \
            all test_maplib
    oe_runmake -C ${S}/user/grspw_router \
        CC="${CC}" \
        CFLAGS="${CFLAGS} \
                -I${S}/kernel/drivers/grlib/include" \
        LDFLAGS="${LDFLAGS}"
    oe_runmake -C ${S}/user/grspfi_user \
        CC="${CC}" \
        CFLAGS="${CFLAGS} \
                -I${S}/kernel/drivers/grlib/include" \
        LDFLAGS="${LDFLAGS}"
}

do_install() {
    install -d ${D}${bindir}
    for bin in grspw128 grspw256 grspw512 grspw1k grspw2k \
               grspw4k grspw8k grspw16k grspw32k \
               grspw_dual128 grspw_dual1k grspw_dual32k test_maplib; do
        install -m 0755 ${S}/user/grspw_user/${bin} ${D}${bindir}/${bin}
    done
    install -m 0755 \
        ${S}/user/grspw_router/spwrouter_custom_config \
        ${D}${bindir}/spwrouter_custom_config
    install -m 0755 ${S}/user/devnodes-init.sh \
        ${D}${bindir}/devnodes-init.sh
    install -m 0755 \
        ${S}/user/grspfi_user/grspfi_user \
        ${D}${bindir}/grspfi_user
}

FILES:${PN} = "\
    ${bindir}/grspw* \
    ${bindir}/test_maplib \
    ${bindir}/spwrouter_custom_config \
    ${bindir}/devnodes-init.sh \
    ${bindir}/grspfi_user \
"
