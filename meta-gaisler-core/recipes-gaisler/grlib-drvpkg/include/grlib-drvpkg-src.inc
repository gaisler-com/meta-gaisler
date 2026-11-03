# The GRLIB driver package, for its kernel drivers and its user tools.
GRLIB_DRV_PV = "1.4.0"
GRLIB_DRVPKG_URI = "https://download.gaisler.com/anonftp/linux/linux-2.6/kernel/grlib-linux-drvpkg-${GRLIB_DRV_PV}.tar.bz2;name=grlib"
SRC_URI[grlib.sha256sum] = "44b0e3b1d7887117c2c3a5802c1875a712cbf8a0745d7afd222d746997885ee6"

# Release 1.4.0 sets EXTRA_CFLAGS, which Linux 6.15 dropped for ccflags-y.
grlib_drvpkg_kernel_fixup() {
    ktree="$1"

    VERSION=$(grep -E "^VERSION =" "$ktree/Makefile" | head -n 1 | awk '{print $3}')
    PATCHLEVEL=$(grep -E "^PATCHLEVEL =" "$ktree/Makefile" | head -n 1 | awk '{print $3}')

    if [ "$VERSION" -gt 6 ] || { [ "$VERSION" -eq 6 ] && [ "$PATCHLEVEL" -ge 15 ]; }; then
        find ${ktree}/drivers/grlib -type f -exec sed -i 's/\bEXTRA_CFLAGS\b/ccflags-y/g' {} +
    fi
}
