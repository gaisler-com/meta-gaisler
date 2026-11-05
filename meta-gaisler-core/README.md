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

## Modules

The images have no device manager. Nothing loads a module at boot on
its own. Load a module with `modprobe`, or name it in
`KERNEL_MODULE_AUTOLOAD` to load it at every boot.

```
KERNEL_MODULE_AUTOLOAD:append = " greth"
```

This loads GRETH at every boot when the kernel builds it as a module. A
driver that a service needs during boot can also be built in.
