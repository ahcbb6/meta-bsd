LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302"

require conf/distro/include/netbsd-source.inc
inherit bsd-image image_types_netbsd

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
COMPATIBLE_MACHINE = "^(qemux86-64|qemuarm64)$"
IMAGE_FSTYPES = "tar.zst wic"
# Native init runs MAKEDEV and mounts /dev when the console node is absent.
IMAGE_DEVICE_TABLES = ""
USE_DEVFS = "0"
NETBSD_IMAGE_LABEL = "NETBSD"
WKS_FILE:qemux86-64 = "netbsd-x86-64.wks.in"
WKS_FILE:qemuarm64 = "netbsd-aarch64.wks.in"
WKS_FILE_DEPENDS:append:qemuarm64 = " dosfstools-native mtools-native"
IMAGE_BOOT_FILES:qemuarm64 = "${STAGING_LIBDIR}/netbsd-boot/bootaa64.efi;EFI/BOOT/BOOTAA64.EFI"
do_image[depends] += "${@'netbsd-qemu-firmware:do_deploy' if d.getVar('MACHINE') == 'qemuarm64' else ''}"

QB_DEFAULT_FSTYPE = "wic"
QB_DEFAULT_KERNEL = "none"
QB_KERNEL_CMDLINE_APPEND = ""
QB_KERNEL_CMDLINE_APPEND:remove = "swiotlb=0"
QB_DEFAULT_BIOS:qemuarm64 = "${DEPLOY_DIR_IMAGE}/edk2-aarch64-code.fd"
QB_DRIVE_TYPE:qemux86-64 = "/dev/hd"
QB_DRIVE_TYPE:qemuarm64 = "/dev/vd"
QB_RNG = ""
QB_OPT_APPEND:append = " -no-reboot"

python () {
    if d.getVar("MACHINE") != "qemux86-64":
        return
    linux_boot_dependencies = {
        "syslinux:do_populate_sysroot",
        "syslinux-native:do_populate_sysroot",
        "mtools-native:do_populate_sysroot",
        "dosfstools-native:do_populate_sysroot",
    }
    dependencies = (d.getVarFlag("do_image_wic", "depends") or "").split()
    d.setVarFlag("do_image_wic", "depends", " ".join(
        dependency for dependency in dependencies
        if dependency not in linux_boot_dependencies
    ))
}
