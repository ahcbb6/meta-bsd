# GCC's NetBSD stddef.h includes machine/ansi.h even with inhibit_libc.
DEPENDS:append:libc-netbsd = " netbsd-headers"
