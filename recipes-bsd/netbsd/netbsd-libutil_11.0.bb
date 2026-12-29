SUMMARY = "NetBSD utility library including pseudo-terminal support"
LICENSE = "BSD-2-Clause AND BSD-3-Clause AND BSD-4-Clause AND ISC"
LIC_FILES_CHKSUM = "file://lib/libutil/pty.c;beginline=3;endline=31;md5=4383d1c63c50eec79cd60d79938e690d"

require conf/distro/include/netbsd-${PV}.inc
require netbsd-src.inc
inherit netbsd-target

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
COMPATIBLE_MACHINE = "^(qemux86-64|qemuarm64)$"
INHIBIT_DEFAULT_DEPS = True
DEPENDS = "netbsd-tools-native netbsd-headers netbsd-libraries virtual/libc libgcc virtual/cross-cc virtual/cross-binutils"

do_compile() {
    netbsd_target_prepare
    cp -R ${STAGING_LIBDIR}/. ${NETBSD_DESTDIR}/usr/lib/
    cp -R ${STAGING_BASELIBDIR}/. ${NETBSD_DESTDIR}/lib/
    for action in obj dependall install; do
        netbsd_target_make -C ${S}/lib/libutil SHLIBDIR=${libdir} $action
    done
}

do_install() {
    install -d ${D}${base_libdir} ${D}${libdir}
    cp -P ${NETBSD_DESTDIR}/lib/libutil.so* ${D}${base_libdir}/
    cp -P ${NETBSD_DESTDIR}/usr/lib/libutil.* ${D}${libdir}/
}
