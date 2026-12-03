SUMMARY = "Linux kernel for Frontgrade Gaisler LEON and NOEL-V, from gaisler-linux"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://COPYING;md5=6bc538ed5bd9a7fc9398086aedcd7e46"

inherit kernel kernel-yocto grlib-kernel-drivers

# The statuses of the kernel CVEs that oe-core records for linux-yocto
include recipes-kernel/linux/cve-exclusion.inc

GAISLER_LINUX_GIT ?= "git://github.com/gaisler-com/gaisler-linux.git;protocol=https"
GAISLER_LINUX_TAG ?= "gaisler-6.18-1.1"

LINUX_VERSION = "6.18.62"
PV = "${LINUX_VERSION}+git"

SRCREV = "7a9a46b31d035622873f9d91108e125931e3ce9a"
SRC_URI = "${GAISLER_LINUX_GIT};nobranch=1;tag=${GAISLER_LINUX_TAG}"

# The BSP layers name their in-tree defconfig (KBUILD_DEFCONFIG) and add
# their fragments.
KCONFIG_MODE = "--alldefconfig"

# GAISLER_PREEMPT_RT = "1" builds a PREEMPT_RT kernel, as
# kas/features/preempt-rt.yml does.
GAISLER_PREEMPT_RT ??= "0"
SRC_URI:append = "${@' file://preempt-rt.cfg' if bb.utils.to_boolean(d.getVar('GAISLER_PREEMPT_RT')) else ''}"

# GAISLER_FTRACE = "1" adds the function and latency tracers, as
# kas/features/ftrace.yml does.
GAISLER_FTRACE ??= "0"
SRC_URI:append = "${@' file://ftrace.cfg' if bb.utils.to_boolean(d.getVar('GAISLER_FTRACE')) else ''}"

# GAISLER_LOCALVERSION_AUTO = "1" adds the git revision to the kernel
# version, as kas/features/kernel-local.yml does.
GAISLER_LOCALVERSION_AUTO ??= "0"
SRC_URI:append = "${@'' if bb.utils.to_boolean(d.getVar('GAISLER_LOCALVERSION_AUTO')) else ' file://localversion.cfg'}"

SRC_URI:append = " git://git.yoctoproject.org/yocto-kernel-cache;type=kmeta;name=meta;branch=yocto-6.18;destsuffix=kernel-meta;protocol=https"
SRCREV_meta ?= "2f71b0a288c307062fc60948ac793d8d51c685e2"
SRCREV_FORMAT = "default_meta"

KERNEL_FEATURES:append = "${@bb.utils.contains('DISTRO_FEATURES', 'virtualization', ' features/cgroups/cgroups.scc features/netfilter/netfilter.scc cfg/net/bridge.scc', '', d)}"
SRC_URI:append = "${@bb.utils.contains('DISTRO_FEATURES', 'virtualization', ' file://seccomp.cfg', '', d)}"

# A systemd distro gets the kernel options systemd needs
SRC_URI:append = "${@bb.utils.contains('DISTRO_FEATURES', 'systemd', ' file://systemd.cfg', '', d)}"

COMPATIBLE_MACHINE = "leon|noel64|noel32"
