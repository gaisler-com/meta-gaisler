FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

# SPARC's asm/termbits.h and glibc's bits/termios.h disagree on tcflag_t.
SRC_URI:append:sparc = " file://0001-gdb-Also-rename-tcflag_t-around-the-asm-termbits.h-in.patch"
