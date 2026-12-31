SUMMARY = "NetBSD kernel for QEMU"
LICENSE = "BSD-2-Clause AND BSD-3-Clause AND BSD-4-Clause AND ISC AND MIT"
LIC_FILES_CHKSUM = "file://sys/kern/init_main.c;beginline=3;endline=63;md5=aa58ed8a39a63c8e63b0dc56f70fab88"

require conf/distro/include/netbsd-${PV}.inc
require netbsd-src.inc
SRC_URI += "file://BITBAKE_QEMU"

inherit netbsd-freestanding deploy

PROVIDES = "virtual/kernel"
COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
COMPATIBLE_MACHINE = "^(qemux86-64|qemuarm64)$"
PACKAGE_ARCH = "${MACHINE_ARCH}"
FILES:${PN} = "/netbsd"

do_configure[cleandirs] = "${B}"
do_configure() {
    install -d ${B}/kernel
    cd ${UNPACKDIR}
    ${NETBSD_TOOLDIR}/bin/nbconfig -s ${S}/sys -b ${B}/kernel \
        BITBAKE_QEMU
}

do_compile() {
    netbsd_freestanding_prepare
    netbsd_freestanding_make -C ${B}/kernel \
        "NVFLAGS=-r ${SOURCE_DATE_EPOCH} -i BITBAKE_QEMU -m ${NETBSD_MACHINE}" dependall
    ${READELF} -h -l -n ${B}/kernel/netbsd > ${B}/kernel-elf.txt
}

python do_verify() {
    import struct
    import subprocess
    import shlex

    kernel = d.expand("${B}/kernel/netbsd")
    with open(kernel, "rb") as stream:
        header = stream.read(64)
    if header[:7] != b"\x7fELF\x02\x01\x01":
        bb.fatal("Kernel is not a little-endian ELF64 image")
    kind, machine = struct.unpack_from("<HH", header, 16)
    entry, = struct.unpack_from("<Q", header, 24)
    expected = {"x86_64": (62, 0xffffffff80000000),
                "aarch64": (183, 0xffff000000000000)}[d.getVar("TARGET_ARCH")]
    if (kind, machine) != (2, expected[0]) or entry < expected[1]:
        bb.fatal("Kernel is not a high-half executable for " + d.getVar("TARGET_ARCH"))
    output = subprocess.check_output(shlex.split(d.getVar("READELF")) +
                                     ["-l", kernel], text=True)
    if "INTERP" in output or "DYNAMIC" in output or "LOAD" not in output:
        bb.fatal("Kernel must be independently loadable without userspace libraries")
    undefined = subprocess.check_output(shlex.split(d.getVar("NM")) +
                                        ["-u", kernel], text=True)
    if any(line.split()[0] == "U" for line in undefined.splitlines() if line.split()):
        bb.fatal("Kernel contains undefined strong symbols")
}
addtask verify after do_compile before do_install

do_install() {
    install -D -m 0644 ${B}/kernel/netbsd ${D}/netbsd
}

do_deploy() {
    install -m 0644 ${B}/kernel/netbsd ${DEPLOYDIR}/netbsd-kernel
    install -m 0644 ${B}/kernel-elf.txt ${DEPLOYDIR}/netbsd-kernel-elf.txt
    install -m 0644 ${UNPACKDIR}/BITBAKE_QEMU ${DEPLOYDIR}/netbsd-kernel.conf
}
addtask deploy after do_install before do_build
