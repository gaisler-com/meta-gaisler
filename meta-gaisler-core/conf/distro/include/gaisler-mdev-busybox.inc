# The sysvinit feature makes the packages install the rc.d links of their
# init scripts, which the rcS of BusyBox init runs.
DISTRO_FEATURES:append = " sysvinit"
# BusyBox's inittab mounts the file systems.
VIRTUAL-RUNTIME_initscripts = ""
# Leave out the device manager. devtmpfs creates the device nodes, and
# modules load by hand or from KERNEL_MODULE_AUTOLOAD.
VIRTUAL-RUNTIME_dev_manager = ""
