FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

# SPARC defines TCGETA and friends in terms of struct termio, which no header
# available to termios.c declares any more.
SRC_URI:append:sparc = " file://0001-termios-Drop-TCGETA-TCSETA-TCSETAW-TCSETAF-on-SPARC.patch"
