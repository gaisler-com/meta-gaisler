do_install:append() {
  if ${@bb.utils.contains('DISTRO_FEATURES', 'network-config', 'true', 'false', d)};
  then
    cat >> ${D}${sysconfdir}/inittab <<'INITTAB_EOF'
::sysinit:/etc/init.d/networking start
INITTAB_EOF
  fi
}
