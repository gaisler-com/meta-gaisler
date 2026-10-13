SUMMARY = "GRLIB userspace applications"

LICENSE = "CLOSED"

FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

GRLIB_DRV_PV = "1.4.0"

SRC_URI:append = " \
    https://download.gaisler.com/anonftp/linux/linux-2.6/kernel/grlib-linux-drvpkg-${GRLIB_DRV_PV}.tar.bz2;name=grlib \
    file://0001-grlib-user-Provide-LD_FLAGS-when-linking-user-applic.patch \
"

SRC_URI[grlib.sha256sum] = "44b0e3b1d7887117c2c3a5802c1875a712cbf8a0745d7afd222d746997885ee6"

S = "${UNPACKDIR}/grlib-linux-drvpkg-${PV}"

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
