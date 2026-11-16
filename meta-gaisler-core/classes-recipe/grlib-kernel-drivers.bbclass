GRLIB_KERNEL_DRIVERS_DIR = "${GAISLER_CORE_LAYERDIR}/recipes-kernel/linux/grlib-kernel-drivers"
FILESEXTRAPATHS:prepend := "${GRLIB_KERNEL_DRIVERS_DIR}:"

GRLIB_KERNEL_DRIVERS ??= ""
GRLIB_KERNEL_DRIVERS[doc] = "GRLIB drivers for the IP cores the system has, \
each <driver>[=y|m|n] with a fragment gaisler-grlib/<driver>.cfg. The default \
is y, and the last entry for a driver wins."

def grlib_kernel_drivers(d):
    drivers = gaisler.grlib.kernel_drivers(d)
    # Without the package in the tree, its drivers have no symbols to
    # turn off.
    package = d.getVar('GRLIB_DRVPKG_DRIVERS').split()
    modes = [mode for name, mode in drivers.items() if name in package]
    if 'y' in modes or 'm' in modes:
        drivers['drvpkg'] = 'y' if 'y' in modes else 'm'
    else:
        for name in package:
            drivers.pop(name, None)
    return drivers

require recipes-gaisler/grlib-drvpkg/include/grlib-drvpkg-src.inc
GRLIB_DRVPKG_DRIVERS = "spw spwrouter grspfi"
GRLIB_DRVPKG_DIR ?= "${UNPACKDIR}/grlib-linux-drvpkg-${GRLIB_DRV_PV}/kernel/drivers/grlib"

# Modules to load at boot when a driver is built as a module.
#
# grspfi and grspw_user are character device modules with no device of
# their own, so nothing loads them otherwise. Loading them also loads
# grspfi_drv and grspw, which they depend on.
#
# grspw_router is bound by its device tree node, but only a device
# manager such as udev loads modules for devices. The BusyBox images have
# none, so it is listed too.
#
# The modules are listed in a modules-load.d file, which both BusyBox init
# (modutils-initscripts) and systemd (systemd-modules-load) read.
GRLIB_KERNEL_DRIVERS_AUTOLOAD[doc] = "Modules to load at boot by GRLIB_KERNEL_DRIVERS driver built as a module"
GRLIB_KERNEL_DRIVERS_AUTOLOAD[grspfi] = "grspfi"
GRLIB_KERNEL_DRIVERS_AUTOLOAD[spw] = "grspw_user"
GRLIB_KERNEL_DRIVERS_AUTOLOAD[spwrouter] = "grspw_router"

def grlib_kernel_drivers_autoload(d):
    modules = []
    for name, mode in grlib_kernel_drivers(d).items():
        if mode == 'm':
            modules += (d.getVarFlag('GRLIB_KERNEL_DRIVERS_AUTOLOAD', name) or '').split()
    return ' '.join(modules)

KERNEL_MODULE_AUTOLOAD += "${@grlib_kernel_drivers_autoload(d)}"

def grlib_kernel_drivers_fragments(d):
    drivers = grlib_kernel_drivers(d)
    return list(drivers) + (['modules'] if 'm' in drivers.values() else [])

def grlib_kernel_drivers_fragment(d, name):
    return os.path.join(d.getVar('UNPACKDIR'), 'gaisler-grlib', f'{name}.cfg')

# kernel-yocto reads a .cfg in SRC_URI from the layer, where it still has
# @MODE@. Take the fragments from the unpacked directory as kernel features.
SRC_URI:append = " file://gaisler-grlib;type=kmeta"
KERNEL_FEATURES:append = " ${@' '.join(f'{name}.cfg' for name in grlib_kernel_drivers_fragments(d))}"
SRC_URI:append = " ${@'${GRLIB_DRVPKG_URI}' if 'drvpkg' in grlib_kernel_drivers(d) else ''}"

python () {
    if not bb.data.inherits_class('kernel-yocto', d):
        bb.fatal(f"grlib-kernel-drivers: {d.getVar('PN')} does not inherit kernel-yocto, which applies the fragments")
    fragments = d.expand('${GRLIB_KERNEL_DRIVERS_DIR}/gaisler-grlib')
    known = sorted(f[:-len('.cfg')] for f in os.listdir(fragments) if f not in ('modules.cfg', 'drvpkg.cfg'))
    for entry in d.getVar('GRLIB_KERNEL_DRIVERS').split():
        name = entry.partition('=')[0]
        if name not in known:
            bb.fatal(f"GRLIB_KERNEL_DRIVERS: {name}: no such driver, the drivers are: {' '.join(known)}")
}

# The fragments give the driver's own symbols as @MODE@. A driver turned
# off keeps only those lines, so it does not turn on what it depends on.
python do_unpack:append () {
    for name, mode in grlib_kernel_drivers(d).items():
        path = grlib_kernel_drivers_fragment(d, name)
        with open(path) as f:
            lines = f.read().splitlines()
        if not any('@MODE@' in line for line in lines):
            bb.fatal(f"{path} has no @MODE@ line")
        if mode == 'n':
            lines = [f"# {line.split('=')[0]} is not set" for line in lines if '@MODE@' in line]
        else:
            lines = [line.replace('@MODE@', mode) for line in lines]
        with open(path, 'w') as f:
            f.write(''.join(f'{line}\n' for line in lines))
}
do_unpack[vardeps] += "GRLIB_KERNEL_DRIVERS"

grlib_drvpkg_inject() {
    ktree="$1"

    rm -rf "${ktree}/drivers/grlib"
    cp -r "${GRLIB_DRVPKG_DIR}" "${ktree}/drivers/grlib"

    if ! grep -q 'drivers/grlib/Kconfig' "${ktree}/drivers/Kconfig"; then
        sed -i '/^endmenu/i source "drivers/grlib/Kconfig"\n' "${ktree}/drivers/Kconfig"
    fi

    if ! grep -q 'obj-$(CONFIG_GRLIB_DRVPKG) += grlib/' "${ktree}/drivers/Makefile"; then
        echo 'obj-$(CONFIG_GRLIB_DRVPKG) += grlib/' >> "${ktree}/drivers/Makefile"
    fi
}

do_patch:append() {
    if [ -n "${@grlib_kernel_drivers(d).get('drvpkg', '')}" ]; then
        grlib_drvpkg_inject "${S}"
    fi
}

# kernel-yocto's audit only warns. At KCONF_AUDIT_LEVEL 1 it warns only
# for the symbols it classifies as important.
python do_grlib_kernel_drivers_check () {
    config = {}
    with open(os.path.join(d.getVar('B'), '.config')) as f:
        for line in f:
            if line.startswith('CONFIG_'):
                symbol, _, value = line.strip().partition('=')
                config[symbol] = value
    dropped = []
    for name in grlib_kernel_drivers_fragments(d):
        path = grlib_kernel_drivers_fragment(d, name)
        with open(path) as f:
            for line in f.read().splitlines():
                if line.startswith('# CONFIG_'):
                    symbol, wanted = line.split()[1], 'n'
                elif line.startswith('CONFIG_'):
                    symbol, _, wanted = line.partition('=')
                else:
                    continue
                if config.get(symbol, 'n') != wanted:
                    dropped.append(f"{name}: {symbol} is {config.get(symbol, 'n')}, not {wanted}")
    if dropped:
        bb.fatal("GRLIB_KERNEL_DRIVERS did not make it into the kernel configuration:\n" + '\n'.join(dropped))
}
addtask grlib_kernel_drivers_check after do_configure before do_compile
do_grlib_kernel_drivers_check[vardeps] += "GRLIB_KERNEL_DRIVERS"
