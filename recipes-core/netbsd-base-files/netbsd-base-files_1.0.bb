SUMMARY = "NetBSD native startup and serial development console configuration"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

SRC_URI = "file://rc.conf file://shrc file://boot.cfg file://ttys file://fstab"
S = "${UNPACKDIR}"
COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
PACKAGE_ARCH = "${MACHINE_ARCH}"
INHIBIT_DEFAULT_DEPS = True

do_install() {
    install -d ${D}/etc ${D}/root
    install -m 0644 ${S}/rc.conf ${S}/ttys ${S}/fstab ${D}/etc/
    install -m 0644 ${S}/shrc ${D}/root/.shrc
    chmod 0700 ${D}/root
    install -m 0644 ${S}/boot.cfg ${D}/boot.cfg
}

RDEPENDS:${PN} = "netbsd-runtime netbsd-rc netbsd-bootloader"
RPROVIDES:${PN}:libc-netbsd = "base-files"
FILES:${PN} = "/etc /boot.cfg /root"
