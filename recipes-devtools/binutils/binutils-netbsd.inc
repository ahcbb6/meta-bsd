FILESEXTRAPATHS:prepend := "${THISDIR}/files:"
SRC_URI:append:netbsd:aarch64 = " file://0001-ld-add-aarch64-netbsd-emulations.patch"
