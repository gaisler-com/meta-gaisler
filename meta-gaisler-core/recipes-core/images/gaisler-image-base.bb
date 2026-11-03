SUMMARY = "Frontgrade Gaisler base image"
LICENSE = "MIT"

require recipes-core/images/core-image-minimal.bb

IMAGE_INSTALL += " \
    packagegroup-core-boot \
    kernel-modules \
    ${@bb.utils.contains('DISTRO_FEATURES', 'grlib-user', 'packagegroup-gaisler', '', d)} \
"
require recipes-core/images/start-syslog.inc
ROOTFS_POSTPROCESS_COMMAND += "start_loopback_without_networking;"
start_loopback_without_networking() {
    grep -q '/etc/init.d/networking start' ${IMAGE_ROOTFS}${sysconfdir}/inittab || \
        echo '::sysinit:/sbin/ip link set lo up' >> ${IMAGE_ROOTFS}${sysconfdir}/inittab
}
ROOTFS_POSTPROCESS_COMMAND += "start_dropbear_if_present;"
start_dropbear_if_present() {
    if [ -f ${IMAGE_ROOTFS}${sysconfdir}/init.d/dropbear ]; then
        grep -q '/etc/init.d/dropbear start' ${IMAGE_ROOTFS}${sysconfdir}/inittab || \
            echo '::sysinit:/etc/init.d/dropbear start' >> ${IMAGE_ROOTFS}${sysconfdir}/inittab
    fi
}
IMAGE_INSTALL += "${@bb.utils.contains('IMAGE_FEATURES', 'empty-root-password', 'root-login-notice', '', d)}"