# Only the NetBSD bootstrap compiler is headerless. Linux builds are unchanged.
EXTRA_OECONF:append:libc-netbsd = " --without-headers"
# Like the NetBSD compiler, do not add build IDs. The notes end up in the raw
# boot images and pad them to about 128 MiB.
EXTRA_OECONF:remove:libc-netbsd = "--enable-linker-build-id"
GCCPIE:libc-netbsd = "--disable-default-pie"
LANGUAGES:libc-netbsd = "c,c++"

do_install:append:libc-netbsd() {
    # NetBSD's headers own these types and use different guards from GCC.
    rm ${D}${libdir}/gcc/${TARGET_SYS}/${BINV}/include/stddef.h \
        ${D}${libdir}/gcc/${TARGET_SYS}/${BINV}/include/stdarg.h
}
