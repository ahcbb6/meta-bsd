SUMMARY = "FreeBSD console, UFS and wired networking without the upstream minimal set"
LICENSE = "MIT"
inherit packagegroup

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-freebsd.*"
PACKAGE_ARCH = "${MACHINE_ARCH}"
RDEPENDS:${PN} = "freebsd-kernel freebsd-bootloader freebsd-base-files bsd-network \
                 freebsd-ufs freebsd-devd freebsd-syslogd freebsd-newsyslog"
