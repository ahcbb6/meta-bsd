SUMMARY = "NetBSD C library, startup objects and ELF dynamic loader"
LICENSE = "BSD-2-Clause AND BSD-3-Clause AND BSD-4-Clause AND ISC AND MIT AND dtoa AND CMU-Mach AND LicenseRef-DEC-ISC AND LicenseRef-PD"
LIC_FILES_CHKSUM = " \
    file://lib/libc/stdio/printf.c;beginline=3;endline=33;md5=cd17448a2232bbaf3a59fd8e24982ddc \
    file://lib/csu/common/crt0-common.c;beginline=3;endline=36;md5=6568746af31688e359f8f579613450a1 \
    file://external/bsd/jemalloc/dist/COPYING;md5=ea061f8731d5e6a5761dfad951ef5f5f \
    file://sys/external/bsd/compiler_rt/dist/LICENSE.TXT;md5=27b14ab4ce08d04c3a9a5f0ed7997362 \
    file://lib/libc/gdtoa/dtoa.c;beginline=3;endline=29;md5=74b0387ede2b8a8e6708890460553b20 \
    file://lib/libc/resolv/res_comp.c;md5=35085270918a6cd5be1fa495af29bc29 \
    file://lib/libc/compat/gen/compat_modf_ieee754.c;md5=5eb4ad0c6060dccb013c7450388e7e0c \
    file://external/public-domain/tz/dist/LICENSE;md5=c679c9d6b02bc2757b3eaf8f53c43fba \
"
NO_GENERIC_LICENSE[DEC-ISC] = "lib/libc/resolv/res_comp.c"

require conf/distro/include/netbsd-${PV}.inc
require netbsd-src.inc

inherit netbsd-target

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
COMPATIBLE_MACHINE = "^(qemux86-64|qemuarm64)$"
INHIBIT_DEFAULT_DEPS = True
DEPENDS = "netbsd-tools-native netbsd-headers libgcc-initial virtual/cross-cc virtual/cross-binutils"
PROVIDES = "virtual/libc virtual/libiconv"

do_compile() {
    netbsd_target_prepare
    for component in lib/csu lib/libc; do
        netbsd_target_make -C ${S}/$component SHLIBDIR=${libdir} obj
        netbsd_target_make -C ${S}/$component SHLIBDIR=${libdir} dependall
        netbsd_target_make -C ${S}/$component SHLIBDIR=${libdir} install
    done
    netbsd_target_make -C ${S}/libexec/ld.elf_so SHLIBDIR=${base_libdir} obj
    netbsd_target_make -C ${S}/libexec/ld.elf_so SHLIBDIR=${base_libdir} dependall
    netbsd_target_make -C ${S}/libexec/ld.elf_so SHLIBDIR=${base_libdir} install
}

do_install() {
    install -d ${D}${base_libdir} ${D}${libdir} ${D}${libexecdir} ${D}/libexec
    cp -P ${NETBSD_DESTDIR}/lib/libc.so* ${D}${base_libdir}/
    cp -P ${NETBSD_DESTDIR}/usr/lib/libc.* ${D}${libdir}/
    cp -P ${NETBSD_DESTDIR}/usr/lib/*.o ${D}${libdir}/
    cp -P ${NETBSD_DESTDIR}/usr/libexec/ld.elf_so ${D}${libexecdir}/
    install -m 0755 ${NETBSD_DESTDIR}/libexec/ld.elf_so ${D}/libexec/
}

SYSROOT_DIRS += "/libexec ${libexecdir}"
FILES:${PN} += "/libexec/ld.elf_so ${libexecdir}/ld.elf_so"
RDEPENDS:${PN}-dev += "netbsd-headers-dev"
