SRC_URI = "git://github.com/NetBSD/src.git;protocol=https;branch=${NETBSD_BRANCH};destsuffix=netbsd"
SRCREV = "${NETBSD_SRCREV}"
BB_GIT_SHALLOW = "1"
BB_GIT_SHALLOW_DEPTH = "1"

S = "${UNPACKDIR}/netbsd"
B = "${WORKDIR}/build"

# Git gives every file the time it was checked out. If a checkout crosses a
# second, shipped generated files can look out of date and be rebuilt.
netbsd_uniform_mtimes() {
    find ${S} -exec touch -h -r ${S} {} +
}
do_unpack[postfuncs] += "netbsd_uniform_mtimes"
