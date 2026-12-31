NETBSD_TOOLDIR = "${STAGING_DIR_NATIVE}${libexecdir_native}/netbsd"
NETBSD_MAKE = "${NETBSD_TOOLDIR}/bin/nbmake"
NETBSD_DESTDIR = "${B}/dest"
NETBSD_NATIVE_TOOL_ARGS = "INSTALL=${NETBSD_TOOLDIR}/bin/nbinstall DBSYM=${NETBSD_TOOLDIR}/bin/nbdbsym"
NETBSD_NATIVE_TOOL_ARGS:class-native = ""

# host-mkdep only accepts -isystem with a separate argument.
BUILD_CPPFLAGS = "-isystem ${STAGING_INCDIR_NATIVE}"

netbsd_make() {
    unset MAKEFLAGS MFLAGS MAKELEVEL MAKEOBJDIR
    export MAKEOBJDIRPREFIX="${B}/obj"
    export MAKECONF=/dev/null
    export LC_ALL=C
    # Configure probes invoke nbmake without the top-level -m argument.
    export MAKESYSPATH="${S}/share/mk"
    export HOST_CC="${BUILD_CC}"
    export HOST_CXX="${BUILD_CXX}"
    export HOST_CFLAGS="${BUILD_CFLAGS}"
    export HOST_CPPFLAGS="${BUILD_CPPFLAGS}"
    export HOST_LDFLAGS="${BUILD_LDFLAGS}"
    install -d "${MAKEOBJDIRPREFIX}" "${NETBSD_DESTDIR}"

    "${NETBSD_MAKE}" -m "${S}/share/mk" ${PARALLEL_MAKE} \
        "MAKE=${NETBSD_MAKE}" \
        "NETBSDSRCDIR=${S}" \
        "MACHINE=${NETBSD_MACHINE}" \
        "MACHINE_ARCH=${NETBSD_MACHINE_ARCH}" \
        "MACHINE_GNU_PLATFORM=${NETBSD_MACHINE_ARCH}--netbsd" \
        "TOOLDIR=${NETBSD_TOOLDIR}" \
        "DESTDIR=${NETBSD_DESTDIR}" \
        "METALOG=${B}/METALOG" \
        ${NETBSD_NATIVE_TOOL_ARGS} \
        USETOOLS=yes TOOLCHAIN_MISSING=yes MKUNPRIVED=yes \
        MKGCC=no MKGDB=no MKLLVM=no MKLLVMRT=no \
        MKMAN=no MKDOC=no MKHTML=no MKLINT=no \
        MKDTRACE=no MKCTF=no MKKMOD=no MKDTB=no \
        MKCOMPAT=no MKATF=no MKX11=no \
        "$@" || bbfatal "NetBSD make failed: $*"
}
