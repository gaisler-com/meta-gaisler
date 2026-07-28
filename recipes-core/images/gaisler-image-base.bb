SUMMARY = "Frontgrade Gaisler base image"
LICENSE = "MIT"

require recipes-core/images/core-image-minimal.bb

IMAGE_INSTALL += " \
    packagegroup-core-boot \
    packagegroup-gaisler   \
"
