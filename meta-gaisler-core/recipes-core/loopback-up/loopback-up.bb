SUMMARY = "Bring up the loopback interface"
DESCRIPTION = "Brings up lo at boot on images without the networking init \
script, which otherwise does it."
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://loopback-up.init"
S = "${UNPACKDIR}"

inherit allarch update-rc.d

INITSCRIPT_NAME = "loopback-up"
INITSCRIPT_PARAMS = "start 02 S ."

do_install() {
    install -D -m 0755 ${S}/loopback-up.init ${D}${sysconfdir}/init.d/loopback-up
}
