# libseccomp does not support SPARC, and it is pulled in when `https` is
# enabled: libmicrohttpd -> gnutls -> libseccomp
PACKAGECONFIG:sparc = "curl"
EXTRA_OECONF:remove:sparc = "--with-gnutls=${STAGING_LIBDIR}/../"
