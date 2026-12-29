SUMMARY = "NetBSD essential console, filesystem and wired networking packages"
LICENSE = "MIT"
inherit packagegroup

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
PACKAGE_ARCH = "${MACHINE_ARCH}"
RDEPENDS:${PN} = "netbsd-runtime netbsd-rc netbsd-network netbsd-kernel \
                 netbsd-bootloader netbsd-base-files bsd-network"
