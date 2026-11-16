# meta-leon

meta-leon holds the LEON machines `leon3`, `leon5`, `leon-gr740` and
`leon-gr765`. It also holds the images `gaisler-image-leon` and
`gaisler-image-leon-initramfs`.

A LEON kernel boots from a RAM image. The recipe `linux-ramimage` wraps
the kernel in the loader of mklinuximg and deploys
`vmlinux-<machine>.ram`. With `INITRAMFS_IMAGE_BUNDLE` it is named after
the bundled image instead, for example
`gaisler-image-leon-initramfs-<machine>.ram`. GRMON and TSIM load that
image directly. The LEON images build it. The other recipes are appends
that make packages build and work on LEON.

## Dependencies

This layer depends on openembedded-core and meta-gaisler-core.

## Maintainers

- Kristoffer Modig <kristoffer.modig@gaisler.com>

## Patches

Send patches as pull requests to
https://github.com/gaisler-com/meta-gaisler. Prefix the commit summary
with the layer and the recipe it changes:

```
meta-leon: mklinuximg-native: Upgrade to 2.0.23
```
