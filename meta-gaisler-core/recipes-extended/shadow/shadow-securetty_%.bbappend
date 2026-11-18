# OE's securetty has no ttyGR names, which the APBUART driver uses with
# SERIAL_GRLIB_GAISLER_APBUART_TTYGR.
gaisler_securetty() {
	for n in $(seq 0 31); do
		grep -qx ttyGR$n ${D}${sysconfdir}/securetty ||
			echo ttyGR$n >> ${D}${sysconfdir}/securetty
	done
}

do_install:append:leon() {
	gaisler_securetty
}

do_install:append:noel() {
	gaisler_securetty
}
