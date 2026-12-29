SUMMARY = "FreeBSD base image packages: upstream minimal set with QEMU boot and console configuration"
LICENSE = "MIT"
inherit packagegroup

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-freebsd.*"
PACKAGE_ARCH = "${MACHINE_ARCH}"
RDEPENDS:${PN} = "freebsd-set-minimal freebsd-kernel freebsd-bootloader freebsd-base-files bsd-network"
