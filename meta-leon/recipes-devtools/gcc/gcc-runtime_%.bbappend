# Without an explicit --with-cpu, gcc-runtime configures for SPARC V9.
EXTRA_OECONF:append:leon = " --with-cpu=${@bb.utils.contains('TUNE_FEATURES', 'leon5', 'leon5', 'leon3', d)}"

# libitm requires SPARC V9 support.
RUNTIMELIBITM:sparc = ""
