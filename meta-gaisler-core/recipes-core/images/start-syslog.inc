# BusyBox init runs no rc.d links here. Start syslogd from inittab.
ROOTFS_POSTPROCESS_COMMAND += "start_syslog_if_present;"
start_syslog_if_present() {
    if [ -f ${IMAGE_ROOTFS}${sysconfdir}/init.d/syslog ] && \
       ! grep -q '/etc/init.d/syslog start' ${IMAGE_ROOTFS}${sysconfdir}/inittab; then
        sed -i 's|^::sysinit:/etc/init.d/rcS$|::sysinit:/bin/mkdir -p /var/volatile/log\n::sysinit:/etc/init.d/syslog start\n&|' \
            ${IMAGE_ROOTFS}${sysconfdir}/inittab
    fi
}
