FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

SRC_URI:append:sparc = " \
    file://0001-libtraceevent-Read-2-and-4-byte-numbers-unaligned-in.patch \
    file://0002-libtraceevent-kbuffer-Read-and-write-the-sub-buffer-.patch \
    file://0003-libtraceevent-Read-__print_array-elements-unaligned.patch \
"
