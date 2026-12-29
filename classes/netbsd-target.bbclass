inherit netbsd-make

DEBUG_PREFIX_MAP:append = " -ffile-prefix-map=${B}/obj${S}=${TARGET_DBGSRC_DIR}"

do_configure[noexec] = True
do_compile[cleandirs] = "${B}"

netbsd_target_make() {
    # Environment flags allow the upstream makefiles to append internal flags.
    export CFLAGS="${CFLAGS}"
    export CPPFLAGS="${CPPFLAGS}"
    export LDFLAGS="${LDFLAGS} -L${NETBSD_LIBGCCDIR}"
    export M4="${NETBSD_TOOLDIR}/bin/nbm4"
    export LFLAGS="-L"
    export YFLAGS="-l"
    netbsd_make "TOOL_CC.gcc=${B}/netbsd-gcc" \
        "TOOL_CPP.gcc=${B}/netbsd-cpp" "TOOL_CXX.gcc=${B}/netbsd-g++" \
        "HAVE_GCC=${NETBSD_GCC_VERSION}" \
        "AR=${AR}" "AS=${AS}" "LD=${LD}" \
        "NM=${NM}" "OBJCOPY=${OBJCOPY}" "OBJDUMP=${OBJDUMP}" \
        "RANLIB=${RANLIB}" "READELF=${READELF}" "STRIP=${STRIP}" \
        MKPROFILE=no MKDEBUG=no MKDEBUGLIB=no MKPICINSTALL=no \
        MKUPDATE=yes NOGCCERROR=yes "$@"
}

netbsd_target_prepare() {
    # mkdep and rpcgen require executable paths, not multiword OE commands.
    cat > ${B}/netbsd-gcc <<'EOF'
#!/bin/sh
exec ${CC} -B${NETBSD_DESTDIR}/usr/lib/ "$@"
EOF
    cat > ${B}/netbsd-cpp <<'EOF'
#!/bin/sh
exec ${TARGET_PREFIX}cpp ${TARGET_CC_ARCH} --sysroot=${RECIPE_SYSROOT} -x c "$@"
EOF
    cat > ${B}/netbsd-g++ <<'EOF'
#!/bin/sh
exec ${CXX} -B${NETBSD_DESTDIR}/usr/lib/ "$@"
EOF
    chmod 0755 ${B}/netbsd-gcc ${B}/netbsd-cpp ${B}/netbsd-g++
    NETBSD_GCC_VERSION="$(${CC} -dumpversion)"
    NETBSD_GCC_VERSION="${NETBSD_GCC_VERSION%%.*}"
    NETBSD_LIBGCCDIR="$(dirname "$(${CC} -print-libgcc-file-name)")"
    test -f "${NETBSD_LIBGCCDIR}/libgcc.a" || bbfatal "GCC runtime archive is missing"
    netbsd_make -C ${S}/etc/mtree obj
    netbsd_make -C ${S}/etc/mtree distrib-dirs
    cp -R ${STAGING_INCDIR}/. ${NETBSD_DESTDIR}/usr/include/
}
