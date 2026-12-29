DEPENDS:append:libc-netbsd = " netbsd-headers"

# The stashed cross-compiler configuration was built without libc.
do_configure:prepend:libc-netbsd () {
    sed -i -e 's#INHIBIT_LIBC_CFLAGS =.*#INHIBIT_LIBC_CFLAGS =#' ${B}/gcc/libgcc.mvars
    sed -i -e 's#inhibit_libc = true#inhibit_libc = false#' ${B}/gcc/Makefile
}

do_install:append:libc-netbsd () {
    # OE's generic non-glibc install hook creates a Linux tuple alias.
    rm ${D}${libdir}/${TARGET_ARCH}${TARGET_VENDOR}-linux
}
