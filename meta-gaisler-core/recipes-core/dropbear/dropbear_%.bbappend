# Dropbear's host key is made before the first connection can be served,
# after waiting for the kernel's random number generator: by the init
# script at boot, or by dropbearkey.service, which systemd starts with the
# first connection. With the root filesystem in RAM this happens at every
# boot and takes seconds. Start dropbear with -R instead, which makes the
# host key the first connection needs.
do_install:append:gaisler() {
	sed -i -e '/^\tgen_keys$/d' ${D}${sysconfdir}/init.d/dropbear
	sed -i -e 's/^DROPBEAR_EXTRA_ARGS="\(.*\)"$/DROPBEAR_EXTRA_ARGS="\1 -R"/' ${D}${sysconfdir}/default/dropbear
	! grep -q '^[[:space:]]*gen_keys$' ${D}${sysconfdir}/init.d/dropbear ||
		bbfatal "the dropbear init script still makes the host key"
	grep -q '^DROPBEAR_EXTRA_ARGS=".* -R"$' ${D}${sysconfdir}/default/dropbear ||
		bbfatal "the dropbear defaults have no DROPBEAR_EXTRA_ARGS to add -R to"
	if ${@bb.utils.contains('DISTRO_FEATURES', 'systemd', 'true', 'false', d)}; then
		unit=${D}${systemd_system_unitdir}/dropbear@.service
		sed -i -e '/^Wants=dropbearkey\.service$/d' -e 's/ dropbearkey\.service//' $unit
		! grep -q 'dropbearkey' $unit ||
			bbfatal "dropbear@.service still waits for dropbearkey.service"
	fi
}
