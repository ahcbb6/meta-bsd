SUMMARY = "FreeBSD userspace and kernel built with the OE LLVM toolchain"
LICENSE = "BSD-2-Clause AND BSD-3-Clause AND BSD-4-Clause AND ISC AND MIT"
LIC_FILES_CHKSUM = "file://COPYRIGHT;md5=05a8a3274bdffd66f88f061859a648c1"

require conf/distro/include/freebsd-${PV}.inc
require freebsd-src.inc
require freebsd-alternatives.inc
inherit freebsd-make deploy update-alternatives
require freebsd-pkgbase.inc

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-freebsd.*"
INHIBIT_DEFAULT_DEPS = True
DEPENDS += "virtual/cross-cc virtual/cross-binutils"
# Build the alternatives provider after staging libc, not before compiling it.
DEPENDS:remove = "virtual/${MLPREFIX}update-alternatives"
do_package_qa[depends] += "virtual/${MLPREFIX}update-alternatives:do_packagedata"
PROVIDES = "virtual/libc virtual/libiconv virtual/kernel virtual/compilerlibs compiler-rt libcxx \
            openssl zlib ncurses bzip2 xz virtual/crypt"
PSEUDO_PASSWD = "${WORKDIR}/pseudo-passwd:${STAGING_DIR_TARGET}:${PSEUDO_SYSROOT}"
SRC_URI += "file://src.conf file://apply-metadata.py \
            file://0001-ncurses-declare-build-tool-header-prerequisites.patch \
            file://0002-newvers-support-GNU-date-for-reproducible-builds.patch"

do_configure[noexec] = True
FREEBSD_BOOT_FILES = "pmbr gptboot"
FREEBSD_BOOT_FILES:aarch64 = "loader.efi"
do_compile() {
    install -d ${B}/obj
    freebsd_make buildworld
    freebsd_make WERROR= buildkernel
}

do_install() {
    export LOCALBASE=/usr/local
    freebsd_make DESTDIR=${D} NO_ROOT=yes STRIP= installworld distribution
    # No modules are built, so kldxref cannot create the advertised linker.hints.
    freebsd_make DESTDIR=${D} NO_ROOT=yes NO_XREF=yes STRIP= reinstallkernel
    ${FREEBSD_BOOTSTRAP_TOOLS}/usr/sbin/mtree -C -M -N ${D}/etc \
        -k type,uid,gid,mode -f ${D}/METALOG > ${WORKDIR}/install.mtree
    ${PYTHON} ${UNPACKDIR}/apply-metadata.py ${D} ${WORKDIR}/install.mtree
    # Native header generators record their source filenames in comments.
    grep -rlZ -F "${S}/" ${D}${includedir} > ${WORKDIR}/generated-headers.list || \
        test $? -eq 1
    xargs -0 -r sed -i 's|${S}/|/usr/src/|g' < ${WORKDIR}/generated-headers.list
    install -m 0644 ${D}/METALOG ${WORKDIR}/freebsd.METALOG
    rm ${D}/METALOG
    rm -f ${D}/etc/rc.conf ${D}/etc/fstab ${D}/etc/ttys \
        ${D}/boot/loader.conf ${D}/boot.config ${D}/root/.shrc
    install -d ${D}${libdir}/freebsd-boot
    for file in ${FREEBSD_BOOT_FILES}; do
        install -m 0644 ${D}/boot/$file ${D}${libdir}/freebsd-boot/
    done
    freebsd_install_accounts ${WORKDIR}/pseudo-passwd
}

PACKAGES = "${PN}-src ${PN}-dbg ${PN} freebsd-set-minimal freebsd-kernel freebsd-bootloader ${PN}-bootblocks \
            freebsd-clibs freebsd-openssl freebsd-bzip2 freebsd-xz"
FILES:${PN} = ""
ALLOW_EMPTY:${PN} = "1"
ALTERNATIVE_PRIORITY = "10"
RPROVIDES:freebsd-clibs = "freebsd-rtld"
RPROVIDES:freebsd-openssl = "openssl openssl-bin"
RPROVIDES:freebsd-bzip2 = "bzip2"
RPROVIDES:freebsd-xz = "xz"

# The native kernel relocation model and ELF interpreter path are ABI choices.
INSANE_SKIP:freebsd-kernel = "textrel"
INSANE_SKIP:freebsd-clibs = "libdir"
INSANE_SKIP:${PN}-dbg = "libdir"
QA_EMPTY_DIRS:remove = "${localstatedir}/run"
SYSROOT_DIRS += "${libdir}/freebsd-boot"
SYSROOT_PREPROCESS_FUNCS += "freebsd_stage_accounts"

freebsd_install_accounts() {
    install -d "$1${sysconfdir}"
    install -m 0644 ${D}${sysconfdir}/passwd ${D}${sysconfdir}/group \
        "$1${sysconfdir}/"
    # OE permission fixups name group 0 "root"; FreeBSD names it "wheel".
    printf 'root:*:0:\n' >> "$1${sysconfdir}/group"
}

freebsd_stage_accounts() {
    freebsd_install_accounts ${SYSROOT_DESTDIR}
}

do_deploy() {
    install -Dm0644 ${D}/boot/kernel/kernel ${DEPLOYDIR}/freebsd-kernel
    install -m0644 ${WORKDIR}/freebsd-pkgbase.json ${DEPLOYDIR}/freebsd-pkgbase.json
}
addtask deploy after do_install before do_build
