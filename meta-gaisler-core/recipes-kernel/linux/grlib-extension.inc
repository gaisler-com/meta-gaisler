FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

GRLIB_DRV_PV = "1.4.0"

SRC_URI:append = " \
    https://download.gaisler.com/anonftp/linux/linux-2.6/kernel/grlib-linux-drvpkg-${GRLIB_DRV_PV}.tar.bz2;name=grlib \
    ${@bb.utils.contains('DISTRO_FEATURES', 'grlib-builtin', 'file://grlib-builtin.scc', '', d)} \
    ${@bb.utils.contains('DISTRO_FEATURES', 'grlib-modules', 'file://grlib-module.scc', '', d)} \
"

SRC_URI[grlib.sha256sum] = "44b0e3b1d7887117c2c3a5802c1875a712cbf8a0745d7afd222d746997885ee6"

GRLIB_DRVPKG_DIR ?= "${UNPACKDIR}/grlib-linux-drvpkg-${GRLIB_DRV_PV}/kernel/drivers/grlib"

grlib_inject() {
    ktree="$1"

    rm -rf "${ktree}/drivers/grlib"
    cp -r "${GRLIB_DRVPKG_DIR}" "${ktree}/drivers/grlib"

    VERSION=$(grep -E "^VERSION =" "$ktree/Makefile" | head -n 1 | awk '{print $3}')
    PATCHLEVEL=$(grep -E "^PATCHLEVEL =" "$ktree/Makefile" | head -n 1 | awk '{print $3}')

    if [ "$VERSION" -gt 6 ] || { [ "$VERSION" -eq 6 ] && [ "$PATCHLEVEL" -ge 15 ]; }; then
        echo "Kernel version is ${VERSION}.${PATCHLEVEL} (>= 6.15). Applying EXTRA_CFLAGS replacement..."
        find ${ktree}/drivers/grlib -type f -exec sed -i 's/\bEXTRA_CFLAGS\b/ccflags-y/g' {} +
    else
        echo "Kernel version is ${VERSION}.${PATCHLEVEL} (< 6.15). Skipping replacement."
    fi

    if ! grep -q 'drivers/grlib/Kconfig' "${ktree}/drivers/Kconfig"; then
        sed -i '/^endmenu/i source "drivers/grlib/Kconfig"\n' "${ktree}/drivers/Kconfig"
    fi

    if ! grep -q 'obj-$(CONFIG_GRLIB_DRVPKG) += grlib/' "${ktree}/drivers/Makefile"; then
        echo 'obj-$(CONFIG_GRLIB_DRVPKG) += grlib/' >> "${ktree}/drivers/Makefile"
    fi
}

do_patch:append() {
    grlib_inject "${S}"
}

KCONF_AUDIT_LEVEL = "1"

python () {
    builtin = bb.utils.contains('DISTRO_FEATURES', 'grlib-builtin', True, False, d)
    modules = bb.utils.contains('DISTRO_FEATURES', 'grlib-modules', True, False, d)
    if builtin and modules:
        bb.fatal("Both 'grlib-builtin' and 'grlib-modules' set in DISTRO_FEATURES;")
    elif builtin:
        d.appendVar('KERNEL_FEATURES', ' grlib-builtin.scc')
    elif modules:
        d.appendVar('KERNEL_FEATURES', ' grlib-module.scc')
}
