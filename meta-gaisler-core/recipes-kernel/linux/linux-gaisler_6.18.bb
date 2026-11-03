SUMMARY = "Linux kernel for Frontgrade Gaisler LEON and NOEL-V, from gaisler-linux"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

inherit kernel kernel-yocto grlib-kernel-drivers

require recipes-kernel/linux/grlib-extension.inc

GAISLER_LINUX_GIT ?= "git://github.com/gaisler-com/gaisler-linux.git;protocol=https"
GAISLER_LINUX_TAG ?= "gaisler-linux-6.18-1.0"

LINUX_VERSION = "6.18.46"
PV = "${LINUX_VERSION}+git"
PR = "r0"

#TODO Set SRCREV when gaisler-linux-6.18-1.0 is available.
SRCREV = "ad00edc781541120bde0a3004abb9c4d03d141d8"
SRC_URI = "${GAISLER_LINUX_GIT};nobranch=1;tag=${GAISLER_LINUX_TAG}"

# The BSP layers name their in-tree defconfig (KBUILD_DEFCONFIG) and add
# their fragments.
KCONFIG_MODE = "--alldefconfig"
COMPATIBLE_MACHINE = "leon|noel64|noel32"
