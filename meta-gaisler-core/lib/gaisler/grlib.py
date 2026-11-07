#
# SPDX-License-Identifier: MIT
#

import bb

def kernel_drivers(d):
    """GRLIB_KERNEL_DRIVERS as {driver: mode}. An entry without a mode is
    y, and the last entry for a driver wins."""
    drivers = {}
    for entry in (d.getVar('GRLIB_KERNEL_DRIVERS') or '').split():
        name, _, mode = entry.partition('=')
        mode = mode or 'y'
        if mode not in ('y', 'm', 'n'):
            bb.fatal(f"GRLIB_KERNEL_DRIVERS: {entry}: the mode must be y, m or n")
        drivers[name] = mode
    return drivers
