SUMMARY = "Shared QEMU UEFI firmware for NetBSD ARM64 images"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

inherit deploy

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
COMPATIBLE_MACHINE = "^qemuarm64$"
INHIBIT_DEFAULT_DEPS = True
DEPENDS = "qemu-system-native"
PACKAGES = ""

do_configure[noexec] = True
do_compile[noexec] = True
do_install[noexec] = True

do_deploy() {
    install -m 0644 ${STAGING_DATADIR_NATIVE}/qemu/edk2-aarch64-code.fd ${DEPLOYDIR}/
}
addtask deploy after do_prepare_recipe_sysroot before do_build
