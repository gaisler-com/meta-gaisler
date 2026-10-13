# glibc has defaulted to PIE since 2.35, which is broken on SPARC:
#   https://sourceware.org/bugzilla/show_bug.cgi?id=29575
#
# oe-core leaves GLIBCPIE empty, so it defaults to glibc setting, override
# for sparc here:
GLIBCPIE:sparc = "--disable-default-pie"
