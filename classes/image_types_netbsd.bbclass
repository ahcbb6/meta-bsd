inherit netbsd-make image_types_bsd

IMAGE_TYPES += "iso"
DEPENDS += "netbsd-tools-native netbsd-bootloader"
BSD_MAKEFS = "${NETBSD_TOOLDIR}/bin/nbmakefs"
BSD_MBR_BOOT = "${STAGING_LIBDIR}/netbsd-boot/mbr"

IMAGE_CMD:ffs:append:qemux86-64() {
    ${NETBSD_TOOLDIR}/bin/nbinstallboot -m amd64 -o console=com0,speed=115200 \
        ${IMGDEPLOYDIR}/${IMAGE_NAME}.ffs ${STAGING_LIBDIR}/netbsd-boot/bootxx_ffsv1
}

IMAGE_CMD:iso() {
    if [ "${TARGET_ARCH}" != x86_64 ]; then
        bbfatal "NetBSD ISO images currently support x86_64 only; use Wic for AArch64"
    fi
    ${NETBSD_TOOLDIR}/bin/nbmakefs -t cd9660 -T ${SOURCE_DATE_EPOCH} \
        -o 'rockridge,label=${NETBSD_IMAGE_LABEL},allow-multidot,bootimage=i386;${STAGING_LIBDIR}/netbsd-boot/bootxx_cd9660,no-emul-boot' \
        ${IMGDEPLOYDIR}/${IMAGE_NAME}.iso ${IMAGE_ROOTFS}
}

python netbsd_disk_boot() {
    from pathlib import Path
    import struct
    import subprocess

    image = Path(d.expand("${IMGDEPLOYDIR}/${IMAGE_NAME}.wic"))
    with image.open("r+b") as stream:
        mbr = stream.read(512)
        if mbr[510:] != b"\x55\xaa" or mbr[446] != 0x80 or mbr[450] != 0xa9:
            bb.fatal("Wic did not create an active NetBSD MBR partition")
        if any(mbr[462:510]):
            bb.fatal("The NetBSD disk layout currently requires one root partition")
        start, size = struct.unpack_from("<II", mbr, 454)
        total = image.stat().st_size // 512
        if not start or not size or start + size > total:
            bb.fatal("Invalid NetBSD root partition bounds")

    label = Path(d.expand("${WORKDIR}/disklabel"))
    label.write_text(
        "type: ESDI\ndisk: image\nlabel: netbsd\nflags:\n"
        "bytes/sector: 512\nsectors/track: 32\ntracks/cylinder: 64\n"
        "sectors/cylinder: 2048\ncylinders: %d\ntotal sectors: %d\n"
        "rpm: 3600\ninterleave: 1\n8 partitions:\n"
        "a: %d %d 4.2BSD 2048 16384 0\n"
        "c: %d %d unused 0 0\n"
        "d: %d 0 unused 0 0\n" %
        ((total + 2047) // 2048, total, size, start, size, start, total))
    subprocess.run([d.expand("${NETBSD_TOOLDIR}/bin/nbdisklabel"),
                    "-M", "amd64", "-R", "-F", str(image), str(label)], check=True)
}
do_image_wic[postfuncs] += "${@'netbsd_disk_boot' if d.getVar('TARGET_ARCH') == 'x86_64' else ''}"
