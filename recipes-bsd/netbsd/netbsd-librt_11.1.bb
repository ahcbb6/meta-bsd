SUMMARY = "NetBSD POSIX realtime and shared-memory library"
LICENSE = "BSD-2-Clause AND BSD-3-Clause"
LIC_FILES_CHKSUM = "file://lib/librt/shm.c;beginline=3;endline=30;md5=45d489293574b98cd2f09e3b0e5b1850"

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
        netbsd_target_make -C ${S}/lib/librt SHLIBDIR=${libdir} $action
    done
}

do_install() {
    install -d ${D}${libdir}
    cp -P ${NETBSD_DESTDIR}/usr/lib/librt.* ${D}${libdir}/
}
