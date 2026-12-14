# meta-bsd
BSD distribution layer compatible with the Yocto Project/OpenEmbedded.

The initial supported distribution is FreeBSD, with its native kernel, userspace
and rc init system. Following upstream FreeBSD's use of Clang/LLVM, the FreeBSD
kernel and userspace are built using the Clang/LLVM toolchain provided by
BitBake.

Currently supported BSPs:
- qemux86-64
- qemuarm64

## CI status

| Branch | GitHub Actions |
| --- | --- |
| `main` | [![FreeBSD images - main](https://github.com/ahcbb6/meta-bsd/actions/workflows/freebsd.yml/badge.svg?branch=main)](https://github.com/ahcbb6/meta-bsd/actions/workflows/freebsd.yml?query=branch%3Amain) |

Each badge shows the combined workflow status for `qemux86-64` and `qemuarm64`.

## Dependencies

This layer depends on:

     URI: https://git.openembedded.org/bitbake
     branch: master

     URI: https://git.openembedded.org/openembedded-core
     branch: master

Keep both dependencies up to date together. The layer uses BitBake's typed
boolean syntax (for example, `INHIBIT_DEFAULT_DEPS = True`), which requires
a recent `master` checkout.

## License

This layer has an MIT license (see [LICENSE](LICENSE)). FreeBSD and the other
components fetched during the build retain their own licenses, as declared in
their recipes.

## FreeBSD build setup

1. Clone the required repositories into the same directory:

```bash
git clone https://git.openembedded.org/bitbake
git clone https://git.openembedded.org/openembedded-core
git clone https://github.com/ahcbb6/meta-bsd.git
```

2. Initialize the build environment and add meta-bsd to your layer configuration:

```bash
source openembedded-core/oe-init-build-env builds/freebsd
bitbake-layers add-layer ../../meta-bsd
```

3. Set the distribution and machine in `conf/local.conf`, replacing any existing
   assignments for these variables:

```bitbake
DISTRO = "freebsd"
MACHINE = "qemux86-64"
```

For ARM64, use `MACHINE = "qemuarm64"` instead.

## Build and run FreeBSD

4. Build the image:

```bash
bitbake freebsd-image-full
```
or
```bash
bitbake freebsd-image-minimal
```

The image includes the FreeBSD base system, kernel, bootloader and network
configuration. Bootable Wic disk images and root filesystem archives are
generated under `tmp/deploy/images/<machine>/`.

The ARM64 image boots through UEFI using FreeBSD's `loader.efi`. The build
deploys QEMU's packaged `edk2-aarch64-code.fd` firmware alongside the image for
`runqemu`.

5. Boot the image in QEMU:

```bash
runqemu nographic slirp
```

Log in as `root` without a password. Networking is configured automatically.

This is a development image with passwordless root access, not a hardened
production image.

## FreeBSD images and additional packages

- freebsd-image-full: Default image built from FreeBSD sources
- freebsd-image-base: Smaller image based on upstream definition of the pkgbase minimal set
- freebsd-image-minimal: Native console/login, writable UFS and wired DHCP/DNS,
  with device-event and syslog tools, selected independently of the upstream set

```bash
bitbake freebsd-image-minimal
runqemu freebsd-image-minimal nographic slirp
```

The minimal image uses the same world and GENERIC kernel build as base/full,
but installs fewer packages. It retains C.UTF-8 and native shell/PAM support,
and omits the recovery suite, extra locales, Wi-Fi firmware/tools, cloud
initialization, SSH, the editor, CA certificates and scheduled maintenance.
Some libraries, including ZFS libraries, remain dependencies of the selected
utilities; this is a package-selection profile, not a feature-stripped build.
It retains the shared passwordless-root development configuration and service
defaults; syslogd is installed but disabled by default, as in base/full.
Newsyslog is retained to create the default log files during startup.

Additional base components can be selected without installing the full aggregate:

```bitbake
IMAGE_INSTALL:append = " freebsd-ssh"
```

## Optional command-line tools

You may want to install packages built from other OpenEmbedded layers, some have
been tested to work such as BusyBox, Bash, Vim, curl, Python3, these can easily
be installed on the image just like its done for custom Linux builds:

```bitbake
IMAGE_INSTALL:append = " vim busybox git curl less bash python3 perl grep"
```

FreeBSD's native `/bin/sh` remains the system shell, even when Bash or BusyBox
are installed. Bash is available as `bash`, and BusyBox provides `ash` and a
portable subset of its utilities (default OE config is overriden to avoid
Linux specific tools). Some FreeBSD native tools are kept to allow startup
compatibility even after installing an alternative.