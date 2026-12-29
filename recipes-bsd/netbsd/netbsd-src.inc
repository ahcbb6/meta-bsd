SRC_URI = "git://github.com/NetBSD/src.git;protocol=https;branch=${NETBSD_BRANCH};destsuffix=netbsd"
SRCREV = "${NETBSD_SRCREV}"
BB_GIT_SHALLOW = "1"
BB_GIT_SHALLOW_DEPTH = "1"

S = "${UNPACKDIR}/netbsd"
B = "${WORKDIR}/build"
