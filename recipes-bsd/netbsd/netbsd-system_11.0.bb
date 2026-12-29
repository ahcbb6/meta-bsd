SUMMARY = "NetBSD userspace built with the OE GCC toolchain"

require conf/distro/include/netbsd-${PV}.inc
require netbsd-src.inc
require netbsd-system-license.inc
inherit netbsd-target deploy
require netbsd-syspkg.inc

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
INHIBIT_DEFAULT_DEPS = True
NETBSD_BOOTSTRAP_RECIPES = "netbsd-headers netbsd-libc netbsd-libraries netbsd-libutil netbsd-librt gcc-runtime libgcc"
DEPENDS = "netbsd-tools-native ${NETBSD_BOOTSTRAP_RECIPES} virtual/cross-cc virtual/cross-binutils"
do_install[depends] += "${@' '.join(recipe + ':do_packagedata' for recipe in d.getVar('NETBSD_BOOTSTRAP_RECIPES').split())}"
do_install[file-checksums] += "${LAYERDIR_bsd}/recipes-bsd/freebsd/files/apply-metadata.py:True"
PSEUDO_PASSWD = "${WORKDIR}/pseudo-passwd:${STAGING_DIR_TARGET}:${PSEUDO_SYSROOT}"

SRC_URI += " \
    file://0005-cdboot-disable-build-id-for-raw-boot-sector.patch \
    file://0006-diskboot-disable-build-id-for-raw-boot-sectors.patch \
    file://0008-libkern-honor-NOGCCERROR.patch \
    file://0009-zfs-include-ioctl-declaration.patch \
    file://0010-libzfs-clear-integer-address-fields-with-zero.patch \
    file://0011-solaris-disable-dependent-format-security-warning.patch \
    file://0012-standalone-disable-external-stack-protection.patch \
    file://0013-use-literal-formats-for-diagnostic-text.patch \
    file://0014-refer-use-CPPFLAGS-for-generated-parser-includes.patch \
    file://0015-mk-add-PIE-flags-to-external-CXXFLAGS.patch \
    file://0016-efiboot-isolate-standalone-linker-flags.patch \
    file://0017-efiboot-remove-unused-PHDR-segment.patch \
    file://0018-crunchgen-use-the-OE-toolchain-symbol-renamer.patch \
    file://0019-mk-allow-external-reproducibility-flags.patch \
    file://0020-groff-use-NetBSD-sed-path.patch \
    file://0021-stand-disable-build-ids-in-raw-PXE-DOS-and-FAT-boot.patch \
    file://0022-mdsetimage-enable-ELF64-for-aarch64.patch \
    file://0023-sets-reset-architecture-list-prefix.patch \
"

# Rump component libraries register themselves without direct symbol references.
ASNEEDED = ""

do_compile() {
    netbsd_target_prepare
    cp -Rf ${STAGING_LIBDIR}/. ${NETBSD_DESTDIR}/usr/lib/
    cp -Rf ${STAGING_BASELIBDIR}/. ${NETBSD_DESTDIR}/lib/
    netbsd_target_make -C ${S} MKTOOLS=no MKTESTS=no BUILD_regress=no \
        MKREPRO=yes REPROFLAGS= MKARZERO=yes MKOBJDIRS=yes \
        BUILDER=builder@localhost.NetBSD.org \
        "MKREPRO_TIMESTAMP=${SOURCE_DATE_EPOCH}" build
    netbsd_target_make -C ${S}/etc MKTOOLS=no MKTESTS=no \
        MKREPRO=yes REPROFLAGS= MKARZERO=yes \
        BUILDER=builder@localhost.NetBSD.org \
        "MKREPRO_TIMESTAMP=${SOURCE_DATE_EPOCH}" distribution INSTALL_DONE=1
    netbsd_target_make -B -C ${S}/distrib/sets MKTOOLS=no MKTESTS=no \
        list_set_files_base > ${WORKDIR}/netbsd-set-files
}

do_install() {
    cp -a ${NETBSD_DESTDIR}/. ${D}/
    sed -i 's|${S}/|/usr/src/|g' ${D}/var/db/libc.tags
    # Preserve rescue's hardlinks, but let OE extract its debug information.
    rescue_flags="$(netbsd_make -B -C ${S}/rescue \
        -f ${B}/obj${S}/rescue/rescue.mk -V '${OBJCOPY_REMOVE_FLAGS}')"
    ${OBJCOPY} $rescue_flags ${B}/obj${S}/rescue/rescue.unstripped \
        ${WORKDIR}/rescue.package
    ${NETBSD_TOOLDIR}/bin/nbpaxctl -0 ${WORKDIR}/rescue.package
    chmod u+w ${D}/rescue/sh
    cat ${WORKDIR}/rescue.package > ${D}/rescue/sh
    rm ${WORKDIR}/rescue.package
    install -d ${WORKDIR}/pseudo-passwd/etc
    install -m 0644 ${D}/etc/passwd ${D}/etc/group ${WORKDIR}/pseudo-passwd/etc/
    printf 'root:*:0:\n' >> ${WORKDIR}/pseudo-passwd/etc/group
    # NetBSD records symlinks without ownership; distribution defaults are root:wheel.
    { printf '/set uname=root gname=wheel\n'; cat ${B}/METALOG; } > ${WORKDIR}/world.mtree
    ${NETBSD_TOOLDIR}/bin/nbmtree -C -M -N ${D}/etc \
        -k type,uid,gid,mode -f ${WORKDIR}/world.mtree > ${WORKDIR}/install.mtree
    # Upstream excludes generated manifests from METALOG.
    for manifest in ${D}/etc/mtree/set.*; do
        printf './etc/mtree/%s type=file uid=0 gid=0 mode=0444\n' \
            "$(basename "$manifest")" >> ${WORKDIR}/install.mtree
    done
    ${PYTHON} ${LAYERDIR_bsd}/recipes-bsd/freebsd/files/apply-metadata.py \
        ${D} ${WORKDIR}/install.mtree
    rm -f ${D}${infodir}/dir
    rm -f ${D}/etc/rc.conf ${D}/etc/fstab ${D}/etc/ttys ${D}/boot.cfg ${D}/root/.shrc
}

QA_EMPTY_DIRS:remove = "${localstatedir}/run"

do_deploy() {
    install -Dm0644 ${WORKDIR}/netbsd-syspkg.json ${DEPLOYDIR}/netbsd-syspkg.json
}
addtask deploy after do_install before do_build
