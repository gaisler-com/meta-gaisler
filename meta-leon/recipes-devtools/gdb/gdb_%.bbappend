# Ship the GDB DejaGnu testsuite as a ptest, with board files for running it on
# LEON either natively or through gdbserver.
#
# Needs "ptest" in DISTRO_FEATURES; gaisler.conf strips it by default, so see
# gr-yocto-manifest features/gdb-ptest.yml.

FILESEXTRAPATHS:prepend := "${THISDIR}/${PN}:"

inherit ptest

# SPARC's asm/termbits.h and glibc's bits/termios.h disagree on tcflag_t.
SRC_URI:append:sparc = " file://0001-gdb-Also-rename-tcflag_t-around-the-asm-termbits.h-in.patch"

# run-ptest is picked up from UNPACKDIR by do_install_ptest_base itself.
SRC_URI += " \
    file://run-ptest \
    file://gdb-execute-suite.sh \
    file://gdb-execute-test.sh \
    file://gdb-suites.txt \
    file://leon.exp \
    file://leon-remote.exp \
"

RDEPENDS:${PN}-ptest += "dejagnu expect tcl bash coreutils gdbserver gmp mpfr"

# ptest.bbclass errors with "missing-ptest" when an oe-core recipe grows a
# ptest package that is not in one of oe-core's ptest lists. The gdb testsuite
# takes a long time, so declare it slow.
PTESTS_SLOW:append = " gdb"

# The testsuite is driven from the source tree, so the whole of it is shipped.
# Precautionary: the tree carries binary test fixtures and generated files that
# the checks expecting built output may object to. Trim once a build shows what
# actually fires.
INSANE_SKIP:${PN}-ptest += "buildpaths arch"

GDB_PTEST_DIR = "${PTEST_PATH}/gdb-${PV}/gdb/testsuite"

do_install_ptest() {
    install -d ${D}${PTEST_PATH}
    cp -r ${S} ${D}${PTEST_PATH}/gdb-${PV}

    # Siblings of gdb/ that only exist to build gdb itself; DejaGnu never reads
    # them, and they are ~125M of the ~245M package. They are not ancestors of
    # gdb/testsuite, so the on-target "configure && make site.exp" below cannot
    # walk into them. The only references are LD_LIBRARY_PATH entries in
    # testsuite/Makefile.in pointing at build output we do not ship anyway.
    # The remaining tree is kept until a run on hardware shows what site.exp
    # actually needs.
    # Note: bitbake runs shell tasks under /bin/sh, so no brace expansion.
    for d in sim opcodes bfd zlib readline libiberty; do
        rm -rf ${D}${PTEST_PATH}/gdb-${PV}/$d
    done

    install -m 0755 ${UNPACKDIR}/gdb-execute-suite.sh ${D}${GDB_PTEST_DIR}/gdb-execute-suite.sh
    install -m 0755 ${UNPACKDIR}/gdb-execute-test.sh  ${D}${GDB_PTEST_DIR}/gdb-execute-test.sh
    install -m 0644 ${UNPACKDIR}/gdb-suites.txt       ${D}${GDB_PTEST_DIR}/gdb-suites.txt

    install -d ${D}${GDB_PTEST_DIR}/boards
    install -m 0644 ${UNPACKDIR}/leon.exp        ${D}${GDB_PTEST_DIR}/boards/leon.exp
    install -m 0644 ${UNPACKDIR}/leon-remote.exp ${D}${GDB_PTEST_DIR}/boards/leon-remote.exp

    # Tests that hang or exhaust memory on LEON.
    find ${D}${PTEST_PATH}/gdb-${PV}/gdb/testsuite/ \
        \( -name "huge.exp" -o -name "checkpoint.exp" -o -name "checkpoint-ns.exp" \) \
        -delete

    # The copied source tree carries documentation and maintainer scripts that
    # the testsuite never runs (texi2pod.pl, mep-relocs.pl, gitlog-to-changelog
    # and friends). Their perl shebangs would otherwise make the ptest package
    # require perl, which file-rdeps QA rejects and which is far too large to
    # pull into the image for scripts nothing invokes.
    grep -rlI -m1 '^#!.*perl' ${D}${PTEST_PATH}/gdb-${PV} 2>/dev/null \
        | xargs -r rm -f || true
}
