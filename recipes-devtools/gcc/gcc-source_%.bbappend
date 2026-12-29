FILESEXTRAPATHS:prepend := "${THISDIR}/files:"
SRC_URI:append:libc-netbsd:aarch64 = " file://0001-libgcc-build-netbsd-aarch64-outline-atomics.patch"
