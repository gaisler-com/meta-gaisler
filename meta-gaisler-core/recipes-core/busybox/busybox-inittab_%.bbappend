# devtmpfs has no /dev/shm, and no init script of this distro makes one.
do_install:append:gaisler() {
	sed -i '\|^::sysinit:/bin/mount -t devpts devpts /dev/pts$|a\
::sysinit:/bin/mkdir -p /dev/shm\
::sysinit:/bin/mount -t tmpfs -o mode=1777,nosuid,nodev tmpfs /dev/shm' ${D}${sysconfdir}/inittab
	grep -q ' tmpfs /dev/shm$' ${D}${sysconfdir}/inittab ||
		bbfatal "the inittab has no devpts mount to add /dev/shm after"
}
