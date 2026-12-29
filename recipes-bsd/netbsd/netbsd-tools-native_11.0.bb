SUMMARY = "Native NetBSD make and distribution build tools"
LICENSE = "0BSD AND BSD-2-Clause AND BSD-3-Clause AND BSD-4-Clause AND ISC AND HPND AND LicenseRef-PD AND LicenseRef-SunRPC AND GPL-2.0-or-later AND GPL-3.0-only"
LIC_FILES_CHKSUM = " \
    file://usr.bin/make/main.c;beginline=3;endline=69;md5=8f08ef729215344643584539b987e567 \
    file://usr.bin/rpcgen/rpc_main.c;beginline=3;endline=31;md5=f21006b6d36772302f90dd933c03e85f \
    file://common/lib/libc/string/strlcpy.c;beginline=4;endline=18;md5=0842004924db787e8550a43e205891a7 \
    file://external/historical/nawk/dist/main.c;beginline=1;endline=23;md5=2297f1fc5d91aa55090c2fe11c064a84 \
    file://external/bsd/byacc/dist/README;md5=2a6c54ead8f1ddc65a6a8fd550b7b5e3 \
    file://external/gpl3/binutils/dist/COPYING3;md5=d32239bcb673463ab874e80d47fae504 \
    file://external/gpl2/texinfo/dist/COPYING;md5=94d55d512a9ba36caa9b7df079bae19f \
    file://external/public-domain/xz/dist/COPYING.0BSD;md5=0672c210ce80c83444339b9aa31fee2f \
"
NO_GENERIC_LICENSE[SunRPC] = "usr.bin/rpcgen/rpc_main.c"

require conf/distro/include/netbsd-${PV}.inc
require netbsd-src.inc

SRC_URI += " \
    file://0001-make-allow-overriding-the-bootstrap-system-mk-path.patch \
    file://0002-host-mkdep-accept-joined-isystem-options.patch \
    file://0003-rpcgen-propagate-preprocessor-failures.patch \
    file://0007-dbsym-allow-installed-bfd-libraries.patch \
    file://0018-crunchgen-use-the-OE-toolchain-symbol-renamer.patch \
"

inherit netbsd-make native
DEPENDS += "binutils-native zlib-native"

NETBSD_TOOLDIR = "${B}/tools"
NETBSD_MAKE = "${B}/make/nbmake"

do_configure[cleandirs] = "${B}"
do_configure() {
    install -d ${B}/make
    cd ${B}/make
    BSHELL=/bin/sh ${S}/tools/make/configure --build=${BUILD_SYS} --host=${BUILD_SYS}
}

do_compile() {
    cd ${B}/make
    NETBSD_MAKE_SYSPATH=/nonexistent sh buildmake.sh
    cd ${B}

    netbsd_make -C ${S}/tools obj
    netbsd_make -C ${S}/tools build_install
    # Native tools are shared, so include this even when built for amd64.
    for action in obj dependall install; do
        netbsd_make -C ${S}/tools/mkubootimage $action
    done
    install -m 0755 ${NETBSD_MAKE} ${NETBSD_TOOLDIR}/bin/nbmake
    for action in obj dependall install; do
        netbsd_make -C ${S}/tools/dbsym MKBINUTILS=yes \
            "BFDDIR=${STAGING_INCDIR_NATIVE}" \
            "BFD_LIBDIR=${STAGING_LIBDIR_NATIVE}" \
            "SFRAME_LIBDIR=${STAGING_LIBDIR_NATIVE}" \
            "IBERTYDIR=${STAGING_LIBDIR_NATIVE}" $action
    done
}

do_verify[cleandirs] = "${B}/verify"
do_verify() {
    test "$(${NETBSD_MAKE} -r -f /dev/null -V .SHELL)" = /bin/sh ||
        bbfatal "Native make must not embed a build-directory shell path"
    if RPCGEN_CPP=/bin/false ${NETBSD_TOOLDIR}/bin/nbrpcgen \
        -h ${S}/include/rpc/rpcb_prot.x -o ${B}/verify/failure.h; then
        bbfatal "rpcgen accepted a failed preprocessor"
    fi
    test ! -e ${B}/verify/failure.h ||
        bbfatal "rpcgen retained output from a failed preprocessor"
}
addtask verify after do_compile before do_install

do_install() {
    install -d ${D}${libexecdir}/netbsd
    cp -R ${NETBSD_TOOLDIR}/. ${D}${libexecdir}/netbsd/
    # Native tools are shared by all target machines.
    for tool in install dbsym; do
        ln -s ${NETBSD_MACHINE_ARCH}--netbsd-$tool \
            ${D}${libexecdir}/netbsd/bin/nb$tool
    done
    # Put generated script paths under OE's relocatable native prefix.
    for tool in nblorder nbgenassym; do
        sed -i -e 's|${NETBSD_TOOLDIR}|${libexecdir}/netbsd|g' \
            ${D}${libexecdir}/netbsd/bin/$tool
    done
    # nbfile links libmagic statically; consumers do not link this host library.
    rm ${D}${libexecdir}/netbsd/lib/libmagic.la \
        ${D}${libexecdir}/netbsd/lib/pkgconfig/libmagic.pc
}
