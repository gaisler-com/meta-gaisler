FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI:append:sparc = " \
    file://0001-RFE-Add-SPARC-support.patch \
    file://0002-syscalls-Update-the-syscall-table-for-Linux-v6.17-rc.patch \
    file://0003-tests-Expect-SIGSYS-12-from-the-live-tests-on-SPARC.patch \
"
