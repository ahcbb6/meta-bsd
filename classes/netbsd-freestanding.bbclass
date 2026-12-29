inherit netbsd-make

INHIBIT_DEFAULT_DEPS = True
DEPENDS = "netbsd-tools-native virtual/cross-cc virtual/cross-binutils"
SECURITY_CFLAGS = ""
SECURITY_LDFLAGS = ""

netbsd_freestanding_prepare() {
    # mkdep needs one executable, not OE's multiword compiler command.
    cat > ${B}/netbsd-gcc <<'EOF'
#!/bin/sh
exec ${CC} "$@"
EOF
    cat > ${B}/netbsd-cpp <<'EOF'
#!/bin/sh
exec ${CPP} -x c "$@"
EOF
    chmod 0755 ${B}/netbsd-gcc ${B}/netbsd-cpp
    NETBSD_GCC_VERSION="$(${CC} -dumpversion)"
    NETBSD_GCC_VERSION="${NETBSD_GCC_VERSION%%.*}"
}

netbsd_freestanding_make() {
    # Kernel/standalone makefiles supply their own ABI and optimization flags.
    export CFLAGS="${DEBUG_PREFIX_MAP}"
    export CPPFLAGS=""
    export LDFLAGS=""
    export M4="${NETBSD_TOOLDIR}/bin/nbm4"
    netbsd_make "TOOL_CC.gcc=${B}/netbsd-gcc" \
        "TOOL_CPP.gcc=${B}/netbsd-cpp" "HAVE_GCC=${NETBSD_GCC_VERSION}" \
        "AR=${AR}" "AS=${AS}" "LD=${LD}" "NM=${NM}" \
        "OBJCOPY=${OBJCOPY}" "OBJDUMP=${OBJDUMP}" \
        "RANLIB=${RANLIB}" "READELF=${READELF}" "STRIP=${STRIP}" \
        "SIZE=${TARGET_PREFIX}size" \
        MKPROFILE=no MKDEBUG=no MKDEBUGLIB=no NOGCCERROR=yes "$@"
}
