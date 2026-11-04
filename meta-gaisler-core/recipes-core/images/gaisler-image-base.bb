SUMMARY = "Frontgrade Gaisler base image"
LICENSE = "MIT"

require recipes-core/images/core-image-minimal.bb

IMAGE_INSTALL += " \
    packagegroup-core-boot \
    kernel-modules \
    ${@bb.utils.contains('DISTRO_FEATURES', 'grlib-user', 'packagegroup-gaisler', '', d)} \
"
IMAGE_INSTALL += "${@bb.utils.contains('DISTRO_FEATURES', 'network-init', '', 'loopback-up', d)}"
IMAGE_INSTALL += "${@bb.utils.contains('IMAGE_FEATURES', 'empty-root-password', 'root-login-notice', '', d)}"
