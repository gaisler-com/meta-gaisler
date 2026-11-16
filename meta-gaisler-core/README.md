# meta-gaisler-core

meta-gaisler-core holds what meta-leon and meta-noel share. It holds the
distribution `gaisler`, the base image `gaisler-image-base` and the
kernel recipe `linux-gaisler`. It also fetches the GRLIB driver package
and builds its kernel drivers and its user tools. The class
`gaisler-testimage` runs testimage on a board through GRMON.

## Dependencies

This layer depends on openembedded-core. The GRMON test controller
needs `python3-pexpect-native` from meta-python. meta-python is part of
meta-openembedded.

## Development images

An image in which root has no password is a development image. The
image feature `empty-root-password` makes one. Such an image says so in
the kernel log and above the console's login prompt.

Do not use a development image in production.

### A user with a password

The notice goes away when root has a password. Leave out the image
feature `empty-root-password`. Set the passwords with the `extrausers`
class instead, for example in `local.conf`.

```
# kas/features/root-login.yml adds it, as in kas/dev-leon.yml
IMAGE_FEATURES:remove = "empty-root-password"
IMAGE_CLASSES += "extrausers"
# openssl passwd -6 gives the hashes. Write each $ as \$.
EXTRA_USERS_PARAMS = "\
    usermod -p '\$6\$...' root; \
    useradd -p '\$6\$...' gaisler; \
"
```

Root then logs in with its password on the console. Dropbear refuses
root over SSH. Log in as `gaisler` there and run `su`.

Every image built this way has the same passwords. A product needs its
own password on each device. Set it when the device is provisioned or
on its first boot.

## GRLIB kernel drivers

`GRLIB_KERNEL_DRIVERS` names the kernel drivers for the GRLIB IP cores a
system has. Each entry is `<driver>[=y|m|n]`. `y` builds the driver in,
`m` builds it as a module and `n` turns it off. An entry without a mode
is built in. When a driver appears more than once, the last entry wins.

```
GRLIB_KERNEL_DRIVERS = "grgpio grcan=m i2cmst"
```

A machine can set a default with `?=`. A build then replaces it with
`=` or changes it with `:append`.

```
GRLIB_KERNEL_DRIVERS:append = " greth=m grcan=n"
```

`n` turns off a driver the kernel's defconfig builds in, such as GRETH
or APBUART. A driver built as a module does not load on its own. The
section Modules says how to load it.

The build stops after configure when the kernel lacks a driver's
dependencies or the driver cannot take the mode. It names the lines
that did not reach the kernel's `.config`.

### Drivers

| Driver | GRLIB core | Kconfig symbols | Module |
|---|---|---|---|
| apbuart | APBUART | SERIAL_GRLIB_GAISLER_APBUART, SERIAL_GRLIB_GAISLER_APBUART_CONSOLE | no |
| greth | GRETH, GRETH_GBIT | GRETH | yes |
| grmdio | GRMDIO | MDIO_GRMDIO | yes |
| grgpio | GRGPIO | GPIO_GRGPIO | yes |
| grcan | GRCAN, GRCANFD, GRHCAN | CAN_GRCAN | yes |
| i2cmst | I2CMST | I2C_OCORES | yes |
| spictrl | SPICTRL | SPI_FSL_SPI | yes |
| spimctrl | SPIMCTRL | SPI_SPIMCTRL | yes |
| nandfctrl2 | NANDFCTRL2 | MTD_NAND_GAISLER_NANDFCTRL2 | yes |
| grdmac2 | GRDMAC2 | GAISLER_GRDMAC2, GAISLER_GRDMAC2_DMA | yes |
| grdmac2-crypto | GRDMAC2 crypto engine | CRYPTO_DEV_GRDMAC2 | yes |
| grwatchdog | GRWATCHDOG | GRWATCHDOG_WDT | no |
| gptimer-wdt | GPTIMER watchdog | GPTIMER_WATCHDOG | no |
| l4stat | L4STAT (LEON only) | L4STAT_PMU | no |
| gptimer-timer | GPTIMER as clocksource and clock event devices (LEON only) | GAISLER_GPTIMER_TIMER | no |
| irqamp5-timer | IRQAMP5 timestamp timer (LEON only) | GAISLER_IRQAMP5_TIMER | no |
| leon-clksrc | LEON up-counter as clocksource (LEON only) | CLKSRC_LEON | no |
| grcg | GRCG clock gating | CLK_GRCG | no |
| grpci2 | GRPCI2 PCI host bridge (LEON only) | SPARC_GRPCI2 | no |

The GRLIB driver package has these drivers. They build for LEON and
NOEL-V only.

| Driver | GRLIB core | Kconfig symbols |
|---|---|---|
| spw | GRSPW2 | GRLIB_GRSPW, GRLIB_GRSPWU |
| spwrouter | GRSPWROUTER | GRLIB_GRSPWROUTER |
| grspfi | GRSPFI | GRLIB_GRSPFI, GRLIB_GRSPFI_CHARDEV |

The package is fetched and added to the kernel tree only when one of
these is selected. Each driver also turns on the subsystem it needs.
Its fragment is
`recipes-kernel/linux/grlib-kernel-drivers/gaisler-grlib/<driver>.cfg`.

### Machine defaults

The machines set no default. The cores of the generic LEON and NOEL-V
machines depend on the design.

### Another kernel

The class `grlib-kernel-drivers` does all of this for linux-gaisler.
Another kernel built with kernel-yocto inherits it in a bbappend.

```
# linux-<name>_%.bbappend
inherit grlib-kernel-drivers
```

It then takes `GRLIB_KERNEL_DRIVERS` like linux-gaisler, drivers of the
GRLIB driver package included. A system with GRSPFI only sets it as
below.

```
# local.conf, distro or machine
GRLIB_KERNEL_DRIVERS = "grspfi"
```

The class then fetches the driver package and adds it to the kernel
tree. It builds the GRSPFI drivers with the MAPLIB library they use and
none of the SpaceWire drivers.

Only meta-gaisler-core is needed in the build. Its appends to BusyBox
and init-ifupdown act only with the distribution features of the
`gaisler` distribution. They leave another distribution as it is.

The kernel recipe must inherit kernel-yocto, and the build needs Yocto
5.1 or later. A driver must also be available for the kernel's
architecture in its tree. Mainline Linux builds GRETH for SPARC only,
and the GRLIB driver package builds for LEON and NOEL-V only.

## Modules

The images have no device manager. Nothing loads a module at boot on
its own. Load a module with `modprobe`, or name it in
`KERNEL_MODULE_AUTOLOAD` to load it at every boot.

```
KERNEL_MODULE_AUTOLOAD:append = " greth"
```

This loads GRETH at every boot when the kernel builds it as a module. A
driver that a service needs during boot can also be built in.

## Maintainers

- Kristoffer Modig <kristoffer.modig@gaisler.com>

## Patches

Send patches as pull requests to
https://github.com/gaisler-com/meta-gaisler. Prefix the commit summary
with the layer and the recipe it changes:

```
meta-gaisler-core: busybox: Enable the watchdog applet
```
