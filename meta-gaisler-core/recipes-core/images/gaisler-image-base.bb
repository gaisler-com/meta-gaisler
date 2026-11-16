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

# The kernel waits only for the image it bundles to be complete, not for
# the rest of that image's build, such as its SBOM. Build the bundled image
# fully, so that there is an SBOM for the root filesystem that boots.
do_build[depends] += "${@d.getVar('INITRAMFS_IMAGE') + ':do_build' if bb.utils.to_boolean(d.getVar('INITRAMFS_IMAGE_BUNDLE')) and d.getVar('INITRAMFS_IMAGE') not in (None, '', d.getVar('PN')) else ''}"
