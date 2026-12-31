NETBSD_VERSION ?= "11.1"
require conf/distro/include/netbsd-${NETBSD_VERSION}.inc

REQUIRED_VERSION_netbsd-tools-native = "${NETBSD_VERSION}"
REQUIRED_VERSION_netbsd-headers = "${NETBSD_VERSION}"
REQUIRED_VERSION_netbsd-libc = "${NETBSD_VERSION}"
REQUIRED_VERSION_netbsd-libraries = "${NETBSD_VERSION}"
REQUIRED_VERSION_netbsd-libutil = "${NETBSD_VERSION}"
REQUIRED_VERSION_netbsd-librt = "${NETBSD_VERSION}"
REQUIRED_VERSION_netbsd-system = "${NETBSD_VERSION}"
REQUIRED_VERSION_netbsd-kernel = "${NETBSD_VERSION}"
REQUIRED_VERSION_netbsd-bootloader = "${NETBSD_VERSION}"
