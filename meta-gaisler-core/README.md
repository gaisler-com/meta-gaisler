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
