SUMMARY = "NetBSD full runtime with QEMU boot and console configuration"
LICENSE = "MIT"
inherit packagegroup

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
PACKAGE_ARCH = "${MACHINE_ARCH}"
RDEPENDS:${PN} = "packagegroup-netbsd-base netbsd-system"
