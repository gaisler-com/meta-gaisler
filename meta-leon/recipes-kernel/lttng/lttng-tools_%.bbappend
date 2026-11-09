FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

# Remove lttng-modules due to missing support on SPARC v8
PACKAGECONFIG:remove:sparc = "kmod"
RDEPENDS:${PN}-ptest:remove:sparc = "kmod ${LTTNGMODULES}"
RRECOMMENDS:${PN}:remove:sparc = "kmod ${LTTNGMODULES}"

SRC_URI:append:sparc = " file://0001-Fix-run-as-Align-the-command-structs-for-their-fd-pointers.patch"
