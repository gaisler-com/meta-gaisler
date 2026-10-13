# libatomic-ops assumes SPARC V9 atomics unless told otherwise.
EXTRA_OECONF:append:sparc = " CFLAGS='-DAO_NO_SPARC_V9'"
