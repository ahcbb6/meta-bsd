SUMMARY = "NetBSD base utilities and recovery environment"
LICENSE = "MIT"
inherit packagegroup

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
PACKAGE_ARCH = "${MACHINE_ARCH}"
RDEPENDS:${PN} = "packagegroup-netbsd-minimal \
                 netbsd-base-util-bin netbsd-base-util-root \
                 netbsd-base-sysutil-bin netbsd-base-sysutil-root \
                 netbsd-base-netutil-bin netbsd-base-netutil-root \
                 netbsd-base-rescue-root netbsd-base-terminfo-share"
