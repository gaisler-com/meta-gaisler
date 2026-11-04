SUMMARY = "Notice of a root login without a password"
DESCRIPTION = "Writes a notice to the kernel log at boot and above the \
console's login prompt. Images in which root has no password install it."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://notice file://root-login-notice.init"
S = "${UNPACKDIR}"

inherit allarch

do_install() {
    install -D -m 0644 ${S}/notice ${D}${datadir}/root-login-notice/notice
    install -D -m 0755 ${S}/root-login-notice.init ${D}${sysconfdir}/init.d/root-login-notice
    install -d ${D}${sysconfdir}/rcS.d
    ln -s ../init.d/root-login-notice ${D}${sysconfdir}/rcS.d/S01root-login-notice
}

pkg_postinst:${PN}() {
    { cat $D${datadir}/root-login-notice/notice; echo; } >> $D${sysconfdir}/issue
}
