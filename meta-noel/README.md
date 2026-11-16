# meta-noel

meta-noel holds the NOEL-V machines `noel32`, `noel64` and
`noelv-gr765`. It also holds the images `gaisler-image-noel` and
`gaisler-image-noel-initramfs`, and an OpenSBI append for NOEL-V.

## Dependencies

This layer depends on openembedded-core and meta-gaisler-core.

## Maintainers

- Kristoffer Modig <kristoffer.modig@gaisler.com>

## Patches

Send patches as pull requests to
https://github.com/gaisler-com/meta-gaisler. Prefix the commit summary
with the layer and the recipe it changes:

```
meta-noel: opensbi: Update the NOEL-V patches
```
