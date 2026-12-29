SUMMARY = "NetBSD bootloaders built with the OE cross compiler"
LICENSE = "BSD-2-Clause AND BSD-3-Clause AND BSD-4-Clause AND MIT AND Zlib"
LIC_FILES_CHKSUM = " \
    file://sys/arch/i386/stand/boot/boot2.c;beginline=3;endline=78;md5=301bc988f010777e5e828269e4442f23 \
    file://common/dist/zlib/zlib.h;beginline=3;endline=31;md5=ffa59294cd567536812c31af234f882c \
    file://sys/external/bsd/compiler_rt/dist/LICENSE.TXT;md5=27b14ab4ce08d04c3a9a5f0ed7997362 \
"

require conf/distro/include/netbsd-${PV}.inc
require netbsd-src.inc
SRC_URI += "file://0005-cdboot-disable-build-id-for-raw-boot-sector.patch \
            file://0006-diskboot-disable-build-id-for-raw-boot-sectors.patch"
inherit netbsd-freestanding

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
COMPATIBLE_MACHINE = "^(qemux86-64|qemuarm64)$"
PACKAGE_ARCH = "${MACHINE_ARCH}"
SYSROOT_DIRS += "${libdir}/netbsd-boot"
PACKAGES =+ "${PN}-bootblocks"
FILES:${PN}-bootblocks = "${libdir}/netbsd-boot"
FILES:${PN} = "/boot"
PACKAGES:remove:aarch64 = "${PN}-bootblocks"
FILES:${PN}:append:aarch64 = " ${libdir}/netbsd-boot"

do_configure[noexec] = True
do_compile[cleandirs] = "${B}"
do_compile:qemux86-64() {
    netbsd_freestanding_prepare
    install -d ${NETBSD_DESTDIR}/usr/mdec
    for component in cdboot boot/biosboot bootxx/bootxx_ffsv1 mbr/mbr; do
        netbsd_freestanding_make -C ${S}/sys/arch/i386/stand/$component obj
        netbsd_freestanding_make -C ${S}/sys/arch/i386/stand/$component \
            "VERSIONFLAGS=-D ${SOURCE_DATE_EPOCH}" dependall
        netbsd_freestanding_make -C ${S}/sys/arch/i386/stand/$component install
    done
}

do_install:qemux86-64() {
    install -D -m 0644 ${NETBSD_DESTDIR}/usr/mdec/boot ${D}/boot
    test "$(wc -c < ${NETBSD_DESTDIR}/usr/mdec/bootxx_cd9660)" -eq 2048 ||
        bbfatal "The raw CD primary bootloader must be exactly 2048 bytes"
    install -d ${D}${libdir}/netbsd-boot
    test "$(wc -c < ${NETBSD_DESTDIR}/usr/mdec/mbr)" -eq 512 ||
        bbfatal "The raw MBR bootloader must be exactly 512 bytes"
    test "$(wc -c < ${NETBSD_DESTDIR}/usr/mdec/bootxx_ffsv1)" -le 7680 ||
        bbfatal "The FFS primary bootloader exceeds its reserved boot area"
    for file in boot bootxx_cd9660 bootxx_ffsv1 mbr; do
        test -s ${NETBSD_DESTDIR}/usr/mdec/$file ||
            bbfatal "Missing BIOS boot component: $file"
        install -m 0644 ${NETBSD_DESTDIR}/usr/mdec/$file ${D}${libdir}/netbsd-boot/
    done
}

do_compile:qemuarm64() {
    netbsd_freestanding_prepare
    install -d ${NETBSD_DESTDIR}/usr/mdec
    for action in obj dependall install; do
        netbsd_freestanding_make -C ${S}/sys/stand/efiboot/bootaa64 \
            "VERSIONFLAGS=-D ${SOURCE_DATE_EPOCH}" "LD=${LD} --build-id=none" $action
    done
}

do_install:qemuarm64() {
    install -Dm0644 ${NETBSD_DESTDIR}/usr/mdec/bootaa64.efi \
        ${D}${libdir}/netbsd-boot/bootaa64.efi
}
