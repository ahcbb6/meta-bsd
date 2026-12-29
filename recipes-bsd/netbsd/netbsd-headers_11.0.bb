SUMMARY = "NetBSD kernel-interface and core C library headers"
# Use the BSD alternatives for the dual BSD/GPL interface headers.
LICENSE = "BSD-2-Clause AND BSD-3-Clause AND BSD-4-Clause AND ISC AND MIT AND HPND AND SunPro AND LicenseRef-SunRPC AND LicenseRef-CMU-HFSC AND LicenseRef-DEC-ISC"
LIC_FILES_CHKSUM = " \
    file://sys/sys/param.h;beginline=4;endline=36;md5=5231e9bee332b78e112ac66d8710a50d \
    file://include/rpc/rpc.h;md5=59d1099a4884fcf931e479cae739f543 \
    file://include/math.h;beginline=3;endline=12;md5=c0b851d9327e4de5532425f38e17a282 \
    file://include/hesiod.h;md5=76f68e54cd6c4d3001cda881d25e4d62 \
    file://sys/arch/i386/include/multiboot2.h;md5=65ffbce61e496fd76eca7fd174807a46 \
    file://sys/netatalk/at.h;md5=d163602990d5066d6e8669005fa9ea99 \
    file://sys/altq/altq_hfsc.h;md5=04bb748f1eff5094a9b908a1e600c8ae \
    file://include/arpa/inet.h;md5=1a4de35f40a18e8cd4df75524ca726f4 \
"
NO_GENERIC_LICENSE[SunRPC] = "include/rpc/rpc.h"
NO_GENERIC_LICENSE[CMU-HFSC] = "sys/altq/altq_hfsc.h"
NO_GENERIC_LICENSE[DEC-ISC] = "include/arpa/inet.h"

require conf/distro/include/netbsd-${PV}.inc
require netbsd-src.inc

inherit netbsd-make

COMPATIBLE_HOST = "(x86_64|aarch64)-.*-netbsd"
COMPATIBLE_MACHINE = "^(qemux86-64|qemuarm64)$"
INHIBIT_DEFAULT_DEPS = True
DEPENDS = "netbsd-tools-native virtual/cross-cc virtual/cross-binutils"
DEV_PKG_DEPENDENCY = ""

do_configure[noexec] = True

do_compile[cleandirs] = "${B}"
do_compile() {
    # rpcgen needs one executable, not OE's compiler command with arguments.
    cat > ${B}/netbsd-cpp <<'EOF'
#!/bin/sh
exec ${CPP} -x c --sysroot=${NETBSD_DESTDIR} "$@"
EOF
    chmod 0755 ${B}/netbsd-cpp
    netbsd_make -C ${S}/etc/mtree obj
    netbsd_make -C ${S}/etc/mtree distrib-dirs
    for component in sys include lib/libc lib/libm lib/libpthread lib/libossaudio; do
        netbsd_make -C ${S}/$component "CC=${CC}" "CPP=${B}/netbsd-cpp" \
            "CXX=${CXX}" "AR=${AR}" "RANLIB=${RANLIB}" obj
        netbsd_make -C ${S}/$component "CC=${CC}" "CPP=${B}/netbsd-cpp" \
            "CXX=${CXX}" "AR=${AR}" "RANLIB=${RANLIB}" includes
    done
}

do_install() {
    install -d ${D}${includedir}
    cp -R ${NETBSD_DESTDIR}/usr/include/. ${D}${includedir}/
}

python netbsd_check_header_links() {
    from pathlib import Path

    root = Path(d.expand("${D}${includedir}")).resolve()
    for path in root.rglob("*"):
        if not path.is_symlink():
            continue
        try:
            target = path.resolve(strict=True)
        except FileNotFoundError:
            bb.fatal("Dangling NetBSD header symlink: " + str(path))
        if not target.is_relative_to(root):
            bb.fatal("NetBSD header symlink escapes the installed include tree: " + str(path))
}
do_install[postfuncs] += "netbsd_check_header_links"
