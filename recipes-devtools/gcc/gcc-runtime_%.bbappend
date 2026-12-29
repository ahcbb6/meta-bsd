DEPENDS:append:libc-netbsd = " netbsd-libraries netbsd-headers"

# Retain the IFUNC workaround until loader/RELRO runtime compatibility is verified.
EXTRA_OECONF:append:libc-netbsd = " libat_cv_have_ifunc=no"

do_configure:prepend:libc-netbsd () {
    sed -i -e 's#INHIBIT_LIBC_CFLAGS =.*#INHIBIT_LIBC_CFLAGS =#' ${B}/gcc/libgcc.mvars
    sed -i -e 's#inhibit_libc = true#inhibit_libc = false#' ${B}/gcc/Makefile
}

do_install:append:libc-netbsd () {
    # OE's generic non-glibc hook creates a Linux C++ include alias.
    rm ${D}${includedir}/c++/${BINV}/${TARGET_ARCH}${TARGET_VENDOR}-linux
}
