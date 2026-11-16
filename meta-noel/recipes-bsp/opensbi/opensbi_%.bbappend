FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# NOEL-V machines only.
require ${@'opensbi-noel.inc' if 'noel' in d.getVar('MACHINEOVERRIDES').split(':') else ''}
