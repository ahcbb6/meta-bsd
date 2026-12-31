SUMMARY = "NetBSD math and POSIX threads libraries"
LICENSE = "BSD-2-Clause AND BSD-3-Clause AND BSD-4-Clause AND SunPro AND MIT"
LIC_FILES_CHKSUM = " \
    file://lib/libm/Makefile;beginline=5;endline=12;md5=09b599ea014ce21395871572240f24e8 \
    file://lib/libm/src/s_fma.c;beginline=3;endline=27;md5=fe0db59594a92c12560a32617c83dd1f \
    file://lib/libpthread/pthread.c;beginline=3;endline=31;md5=6c52f907963b6fa7d76ddff333ea0b1e \
    file://sys/external/bsd/compiler_rt/dist/LICENSE.TXT;md5=27b14ab4ce08d04c3a9a5f0ed7997362 \
"

require conf/distro/include/netbsd-${PV}.inc
require netbsd-src.inc

inherit netbsd-target

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
COMPATIBLE_MACHINE = "^(qemux86-64|qemuarm64)$"
INHIBIT_DEFAULT_DEPS = True
DEPENDS = "netbsd-tools-native netbsd-headers virtual/libc libgcc virtual/cross-cc virtual/cross-binutils"

do_compile() {
    netbsd_target_prepare
    cp -R ${STAGING_LIBDIR}/. ${NETBSD_DESTDIR}/usr/lib/
    cp -R ${STAGING_BASELIBDIR}/. ${NETBSD_DESTDIR}/lib/
    for component in libm libpthread; do
        netbsd_target_make -C ${S}/lib/$component SHLIBDIR=${libdir} obj
        netbsd_target_make -C ${S}/lib/$component SHLIBDIR=${libdir} dependall
        netbsd_target_make -C ${S}/lib/$component SHLIBDIR=${libdir} install
    done
}

do_install() {
    install -d ${D}${base_libdir} ${D}${libdir}
    for library in libm libpthread; do
        cp -P ${NETBSD_DESTDIR}/lib/$library.so* ${D}${base_libdir}/
        cp -P ${NETBSD_DESTDIR}/usr/lib/$library.* ${D}${libdir}/
    done
}

PACKAGES = " \
    ${PN}-dbg ${PN}-src \
    netbsd-libm netbsd-libm-dev netbsd-libm-staticdev \
    netbsd-libpthread netbsd-libpthread-dev netbsd-libpthread-staticdev \
"
FILES:netbsd-libm = "${base_libdir}/libm.so.*"
FILES:netbsd-libpthread = "${base_libdir}/libpthread.so.*"
# Versioned compatibility links in /usr/lib belong with the real library.
FILES:netbsd-libm += "${libdir}/libm.so.*"
FILES:netbsd-libpthread += "${libdir}/libpthread.so.*"
FILES:netbsd-libm-dev = "${base_libdir}/libm.so ${libdir}/libm.so"
FILES:netbsd-libm-staticdev = "${libdir}/libm.a"
FILES:netbsd-libpthread-dev = "${base_libdir}/libpthread.so ${libdir}/libpthread.so"
FILES:netbsd-libpthread-staticdev = "${libdir}/libpthread.a"
RDEPENDS:netbsd-libm-dev = "netbsd-libm (= ${EXTENDPKGV}) netbsd-libc-dev"
RDEPENDS:netbsd-libm-staticdev = "netbsd-libm-dev (= ${EXTENDPKGV})"
RDEPENDS:netbsd-libpthread-dev = "netbsd-libpthread (= ${EXTENDPKGV}) netbsd-libc-dev"
RDEPENDS:netbsd-libpthread-staticdev = "netbsd-libpthread-dev (= ${EXTENDPKGV})"
