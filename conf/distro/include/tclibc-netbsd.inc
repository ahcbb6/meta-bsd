LIBCOVERRIDE = ":libc-netbsd"
TARGET_OS = "netbsd"

# Do not let cross-canadian metadata rewrite the target to a Linux tuple.
MODIFYTOS = "0"
BASECANADIANEXTRAOS = ""

# NetBSD uses /lib and /usr/lib even on x86-64.
BASE_LIB = "lib"
BASE_LIB:tune-x86-64 = "lib"
BASE_LIB:tune-x86-64-v3 = "lib"
BASE_LIB:tune-cortexa57 = "lib"

PREFERRED_PROVIDER_virtual/libc = "netbsd-libc"
PREFERRED_PROVIDER_virtual/libiconv = "netbsd-libc"
# NetBSD libc supplies iconv, but gettext is a separate library.
PREFERRED_PROVIDER_virtual/libintl = "gettext"
PREFERRED_RPROVIDER_base-files = "netbsd-base-files"
LIBC_DEPENDENCIES = "netbsd-libc"
IMAGE_LINGUAS = ""
