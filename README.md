# meta-gaisler

Frontgrade Gaisler layers for OpenEmbedded and Yocto.

## Description

These layers support Linux on Frontgrade Gaisler targets with NOEL-V
and LEON processors. Mainline Linux has drivers for many of the GRLIB IP
cores. Some cores have no driver there, such as the SpaceWire and
SpaceFibre cores. Others have drivers with patches that are not yet
submitted. These layers add those drivers.

The layers add drivers for these GRLIB IP cores.

- GRSPW, the SpaceWire link
- GRSPW router, the SpaceWire router
- GRSPFI, the SpaceFibre interface

The GRLIB driver package holds the drivers for these cores. Gaisler
releases it on gaisler.com, outside the Linux tree. The layers fetch it
and add its drivers to the kernel tree.

## Layers

meta-gaisler-core holds the GRLIB driver support and what the LEON and
NOEL-V layers share. meta-leon adds the LEON machines and meta-noel the
NOEL-V machines. Each layer has a README of its own.

A build that only needs a driver for a certain GRLIB IP core adds
meta-gaisler-core alone. Its README describes how another kernel uses
the drivers.

## Dependencies

The layers depend on bitbake and openembedded-core.

- https://github.com/openembedded/bitbake
- https://github.com/openembedded/openembedded-core

## Build host

Build on a host that Yocto supports. The Yocto manual lists the
[compatible distributions](https://docs.yoctoproject.org/singleindex.html#compatible-linux-distribution).

## Distributions

meta-gaisler-core defines the distribution `gaisler`. The distributions
`gaisler-leon` and `gaisler-noel` build on it for the LEON and NOEL-V
machines. Another distribution can include `conf/distro/gaisler.conf`
in the same way.

## Distribution features

The layers add these distribution features.

- `grlib-user` installs the GRLIB user tools in the image.
- `network-init` installs the networking init script.
- `network-config` sets up the network from `GAISLER_ETH_MODE` and
  starts it at boot. `GAISLER_ETH_MODE` is `dhcp` or `static`. A static
  setup takes `GAISLER_ETH_IP`, `GAISLER_ETH_NETMASK` and
  `GAISLER_ETH_GATEWAY`.
- `quiet-init` makes BusyBox init print less and log to syslog. The
  distribution `gaisler` enables it.

## Building with kas

The kas files are in `kas/`. `kas/leon.yml` and `kas/noel.yml` build the
base image with the initramfs bundled into the kernel.
`kas/dev-leon.yml` and `kas/dev-noel.yml` add the network setup, the
GRLIB drivers and tools, and debugging tools.

```
kas build kas/dev-leon.yml
```

The GR740 and GR765 machines name the drivers of the GRLIB driver package
their SoC needs, as modules. Export `GAISLER_GRLIB_DRIVERS` in the shell
to select others, for example on a generic LEON or NOEL-V machine.
`kas/features/grlib-drvpkg.yml` adds them to the drivers the machine
names, and an entry such as `spw=n` turns one off.

```
GAISLER_GRLIB_DRIVERS="grspfi" kas build kas/dev-leon.yml
```

### A PREEMPT_RT kernel

`kas/features/preempt-rt.yml` builds the kernel with PREEMPT_RT and high
resolution timers, for LEON and NOEL-V alike. On LEON it adds
`gptimer-timer` and `leon-clksrc` to `GRLIB_KERNEL_DRIVERS`. Outside kas,
`GAISLER_PREEMPT_RT = "1"` in `local.conf` does the same.

```
kas build kas/dev-leon.yml:kas/features/preempt-rt.yml
```

### Tracing

`kas/features/ftrace.yml` adds the function tracer and the latency
tracers (scheduler, hardware latency, osnoise, timerlat) that rtla and
trace-cmd use. Outside kas, `GAISLER_FTRACE = "1"` in `local.conf` does
the same.

```
kas build kas/dev-leon.yml:kas/features/preempt-rt.yml:kas/features/ftrace.yml
```

### Logging in

`kas/features/root-login.yml` adds a root login without a password.
`kas/dev-leon.yml`, `kas/dev-noel.yml` and `kas/features/testimage.yml`
include it. The base images have no login. Add it to log in on one.

```
kas build kas/leon.yml:kas/features/root-login.yml
```

Such an image is a development image. `meta-gaisler-core/README.md`
describes what it shows and how to set up a user with a password
instead.

## License

The layers are under the MIT license in `COPYING.MIT`. Each recipe
gives the license of the software it builds in `LICENSE`.

## Maintainers

- Kristoffer Modig <kristoffer.modig@gaisler.com>

## Patches

Send patches as pull requests to
https://github.com/gaisler-com/meta-gaisler.
