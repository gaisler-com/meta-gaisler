SUMMARY     = "Gaisler RISC-V rv64-lp64d GCC 13 toolchain (Linux 6.13 headers)"
HOMEPAGE    = "https://www.gaisler.com"
LICENSE     = "CLOSED"
PV = "1.0"
TOOLCHAIN_ARCHIVE = "riscv-gaisler-rv64-lp64d-linux6.13-${PV}.tar.xz"
SRC_URI = "https://download.gaisler.com/anonftp/linux/linux-6/toolchains/${TOOLCHAIN_ARCHIVE}"
SRC_URI[sha256sum] = "0b7d706838894688b618395d06a6fd76005f42d2dc3f4898b6332a02291c4842"

S = "${UNPACKDIR}/riscv64-gaisler-linux6.13"
inherit native

do_configure[noexec] = "1"
do_compile[noexec]   = "1"
do_install() {
    install -d ${D}/usr
    cp -a ${S}/. ${D}/usr/
}
do_install[cleandirs] = "${D}"

SYSROOT_PREPROCESS_FUNCS += "gaisler_sysroot_setup"

gaisler_sysroot_setup() {
    # Copy into the path Yocto actually stages from
    NATIVE_DESTDIR="${SYSROOT_DESTDIR}${STAGING_DIR_NATIVE}"
    install -d ${NATIVE_DESTDIR}/usr/bin
    install -d ${NATIVE_DESTDIR}/usr/lib
    install -d ${NATIVE_DESTDIR}/usr/libexec
    install -d ${NATIVE_DESTDIR}/usr/include
    install -d ${NATIVE_DESTDIR}/usr/share
    install -d ${NATIVE_DESTDIR}/usr/riscv64-gaisler-linux6.13
    install -d ${NATIVE_DESTDIR}/usr/sysroot
    cp -a ${S}/bin/.                       ${NATIVE_DESTDIR}/usr/bin/
    cp -a ${S}/lib/.                       ${NATIVE_DESTDIR}/usr/lib/
    cp -a ${S}/libexec/.                   ${NATIVE_DESTDIR}/usr/libexec/
    cp -a ${S}/include/.                   ${NATIVE_DESTDIR}/usr/include/
    cp -a ${S}/share/.                     ${NATIVE_DESTDIR}/usr/share/
    cp -a ${S}/riscv64-gaisler-linux6.13/. ${NATIVE_DESTDIR}/usr/riscv64-gaisler-linux6.13/
    cp -a ${S}/sysroot/.                   ${NATIVE_DESTDIR}/usr/sysroot/
}


FILES:${PN} = "/usr"
INSANE_SKIP:${PN} += "already-stripped arch"
INHIBIT_PACKAGE_STRIP = "1"
INHIBIT_SYSROOT_STRIP  = "1"
INHIBIT_PACKAGE_DEBUG_SPLIT = "1"
