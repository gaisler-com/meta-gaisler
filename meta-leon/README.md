# meta-leon

meta-leon holds the LEON machines `leon3`, `leon5`, `leon-gr740` and
`leon-gr765`. It also holds the distribution `gaisler-leon` and the
images `gaisler-image-leon` and `gaisler-image-leon-initramfs`.

A LEON kernel boots from a RAM image. The image type `ramimage` wraps
the kernel in the loader of mklinuximg. GRMON and TSIM load that image
directly. The other recipes are appends that make packages build and
work on LEON.

## Dependencies

This layer depends on openembedded-core and meta-gaisler-core.
