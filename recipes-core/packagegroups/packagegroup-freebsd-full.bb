SUMMARY = "FreeBSD full image packages with QEMU boot and console configuration"
LICENSE = "MIT"
inherit packagegroup

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-freebsd.*"
PACKAGE_ARCH = "${MACHINE_ARCH}"
RDEPENDS:${PN} = "packagegroup-freebsd-base freebsd-system"
