# SPDX-License-Identifier: MIT
"""Adapt NetBSD's filtered syspkg manifests to OE packages and runtime dependencies."""

import glob
import json
import os
from pathlib import Path
import re


REPLACED_PATHS = {"/etc/rc.conf", "/etc/fstab", "/etc/ttys", "/boot.cfg", "/root/.shrc"}
OMITTED_PATHS = {"/usr/include/unwind.h", "/usr/share/info/dir"}
RUNTIME_PATHS = set("""
/bin/[ /bin/cat /bin/chgrp /bin/chmod /bin/cp /bin/date /bin/dd /bin/df /bin/echo /bin/expr
/bin/hostname /bin/kill /bin/ln /bin/ls /bin/mkdir /bin/mv /bin/pax /bin/ps
/bin/pwd /bin/rm /bin/rmdir /bin/sh /bin/sleep /bin/stty /bin/sync /bin/test
/sbin/chown /sbin/dmesg /sbin/fsck /sbin/fsck_ffs /sbin/halt /sbin/init
/sbin/mknod /sbin/mount /sbin/mount_ffs /sbin/mount_mfs /sbin/mount_tmpfs
/sbin/newfs /sbin/nologin /sbin/poweroff /sbin/rcorder /sbin/reboot /sbin/rndctl
/sbin/shutdown /sbin/swapctl /sbin/sysctl /sbin/ttyflags /sbin/umount
/usr/bin/awk /usr/bin/basename /usr/bin/cmp /usr/bin/cut /usr/bin/dirname
/usr/bin/find /usr/bin/grep /usr/bin/head /usr/bin/id /usr/bin/install /usr/bin/logger
/usr/bin/login /usr/bin/mktemp /usr/bin/printf /usr/bin/readlink /usr/bin/sed
/usr/bin/sort /usr/bin/tail /usr/bin/touch /usr/bin/tr /usr/bin/tty
/usr/bin/uname /usr/bin/uniq /usr/bin/wc /usr/bin/xargs
/usr/libexec/getty /usr/sbin/pwd_mkdb /usr/sbin/dev_mkdb /usr/sbin/services_mkdb
/usr/sbin/netgroup_mkdb
/dev/MAKEDEV /dev/MAKEDEV.local /dev/log
/etc/group /etc/master.passwd /etc/passwd /etc/pwd.db /etc/spwd.db
/etc/gettytab /etc/login.conf /etc/profile /etc/shrc /etc/shells /etc/hosts
/etc/host.conf /etc/nsswitch.conf /etc/protocols /etc/services /etc/ttys
/etc/security.conf /etc/ftpusers /etc/login.access /etc/localtime
/root/.profile /var/run/utmp /var/run/utmpx /var/log/lastlog /var/log/lastlogx
/usr/share/zoneinfo/UTC /usr/share/zoneinfo/Etc/UTC
/tmp /var/tmp /var/run /var/db /root /dev /proc /usr/local
""".split())
NETWORK_PATHS = {"/sbin/ifconfig", "/sbin/route", "/sbin/ping", "/sbin/ping6",
                 "/sbin/dhcpcd"}
RC_PATHS = {"/etc/rc", "/etc/rc.subr", "/etc/rc.shutdown", "/etc/rc.local",
            "/etc/rc.shutdown.local", "/etc/defaults/rc.conf"}


def package_name(group, path, pn):
    if path in RUNTIME_PATHS:
        return "netbsd-runtime"
    if path in NETWORK_PATHS or group in ("base-dhcpcd-root", "etc-dhcpcd-etc"):
        return "netbsd-network"
    if path in RC_PATHS or path.startswith("/etc/rc.d/"):
        return "netbsd-rc"
    if path == "/etc/pam.d/README":
        return "netbsd-pam-doc"
    if path.startswith("/etc/pam.d/"):
        return "netbsd-pam-policy-" + Path(path).name.lower().replace("_", "-")
    if path.startswith("/usr/lib/security/pam_"):
        return "netbsd-" + Path(path).name.split(".so", 1)[0].replace("_", "-")
    if path.endswith(".a"):
        return pn + "-staticdev"
    if path.startswith("/usr/include/") or re.fullmatch(r"/usr/lib/lib[^/]+\.so", path):
        return pn + "-dev"
    library = re.fullmatch(r"/(?:usr/)?lib/(lib[^/]+)\.so\..+", path)
    if library:
        return "netbsd-" + library.group(1).lower().replace("_", "-")
    name = "netbsd-" + group.lower().replace("_", "-").replace("@", "-")
    if (path.startswith(("/usr/share/man/", "/usr/share/info/", "/usr/share/doc/",
                         "/usr/share/examples/"))
            or group.endswith(("-examples", "-doc", "-htmldoc"))):
        name += "-doc"
    return name


def runtime_dependencies(root, owners, local):
    dependencies = {}

    def require(package, path):
        if path not in owners:
            raise ValueError(f"{package}: unavailable runtime dependency: {path}")
        if owners[path] != package:
            dependencies.setdefault(package, set()).add(owners[path])

    policies = {Path(path).name: path for path in local
                if path.startswith("/etc/pam.d/") and not owners[path].endswith("-doc")}
    for path in local:
        package = owners[path]
        target = root / path.lstrip("/")
        if target.is_symlink():
            linked = os.path.normpath(os.path.join(os.path.dirname(path), os.readlink(target)))
            # syslogd creates this socket only when the service is enabled.
            if (path, linked) == ("/dev/log", "/var/run/log"):
                continue
            if not (root / linked.lstrip("/")).is_dir():
                require(package, linked)
            continue
        if not target.is_file() or package.endswith(("-dev", "-staticdev", "-doc")):
            continue
        if target.stat().st_mode & 0o111:
            with target.open("rb") as stream:
                line = stream.readline(256)
            if line.startswith(b"#!"):
                fields = line[2:].split()
                if not fields:
                    raise ValueError(f"Empty interpreter in {path}")
                require(package, fields[0].decode("ascii"))
            if line.startswith(b"\x7fELF") and target.name in policies:
                require(package, policies[target.name])
        if re.fullmatch(r"libpam\.so\..+", target.name):
            require(package, "/etc/pam.d/other")

    for path in policies.values():
        package = owners[path]
        for line in (root / path.lstrip("/")).read_text().splitlines():
            fields = line.split("#", 1)[0].split()
            if len(fields) < 3:
                continue
            if fields[1] == "include":
                require(package, "/etc/pam.d/" + fields[2])
            else:
                module = fields[2]
                module = module if module.startswith("/") else "/usr/lib/security/" + module
                # NetBSD installs versioned modules and appends the PAM ABI suffix at load time.
                candidates = [module] if module in owners else [
                    name for name in local if re.fullmatch(re.escape(module) + r"\.\d+", name)
                ]
                if len(candidates) != 1:
                    raise ValueError(f"{path}: unavailable or ambiguous PAM module: {module}")
                require(package, candidates[0])

    if "/sbin/npfctl" in local:
        for path in local:
            if path.startswith("/lib/npf/"):
                require(owners["/sbin/npfctl"], path)
    return dependencies


def prepare(d):
    root = Path(d.getVar("D"))
    original = Path(d.getVar("NETBSD_DESTDIR"))
    work = Path(d.getVar("WORKDIR"))
    pn = d.getVar("PN")
    bootstrap = json.loads((work / "netbsd-bootstrap-owners.json").read_text())
    records = {}
    for line in (work / "netbsd-set-files").read_text().splitlines():
        fields = line.split()
        if not fields or fields[0] == ".":
            continue
        if len(fields) < 2 or not fields[0].startswith("./"):
            raise ValueError(f"Invalid syspkg record: {line}")
        path, group = fields[0][1:], fields[1]
        if ".." in Path(path).parts or any(char.isspace() for char in path):
            raise ValueError(f"Invalid syspkg path: {path}")
        if (path in records and records[path] != group
                and not (original / path.lstrip("/")).is_dir()):
            raise ValueError(f"Conflicting syspkg groups for {path}")
        records[path] = group
    # The non-BFD implementation is built even with MKBINUTILS=no.
    records["/usr/sbin/mdsetimage"] = "base-sysutil-bin"
    owners = dict(bootstrap)
    packages = {}
    local = set()
    for path, group in sorted(records.items()):
        if path in bootstrap or path in REPLACED_PATHS or path in OMITTED_PATHS:
            continue
        target = root / path.lstrip("/")
        if not os.path.lexists(target):
            if (original / path.lstrip("/")).is_dir():
                continue
            raise ValueError(f"Missing syspkg install target: {path}")
        # Parents are copied implicitly; FILES directory entries otherwise recurse.
        if target.is_dir() and not target.is_symlink() and any(target.iterdir()):
            continue
        package = package_name(group, path, pn)
        if not re.fullmatch(r"[a-z0-9.+-]+", package):
            raise ValueError(f"Invalid package name for {path}: {package}")
        owners[path] = package
        local.add(path)
        info = packages.setdefault(package, {"files": [], "upstream": set()})
        info["files"].append(path)
        info["upstream"].add(group)

    installed = set()
    for directory, dirs, files in os.walk(root):
        for name in files + [name for name in dirs if (Path(directory) / name).is_symlink()]:
            installed.add("/" + str((Path(directory) / name).relative_to(root)))
    if installed - local:
        raise ValueError("Files without syspkg ownership:\n" + "\n".join(sorted(installed - local)))
    dependencies = runtime_dependencies(root, owners, local)
    for package, info in packages.items():
        info["upstream"] = sorted(info["upstream"])
        info["depends"] = sorted(dependencies.get(package, set()))
        if package.endswith("-staticdev"):
            info["depends"].append(pn + "-dev")
        info["conffiles"] = [
            path for path in info["files"]
            if path.startswith("/etc/") and path not in RC_PATHS
            and not path.startswith(("/etc/rc.d/", "/etc/mtree/"))
            and (root / path.lstrip("/")).is_file()
            and not (root / path.lstrip("/")).is_symlink()
        ]
        sizes = {}
        for path in info["files"]:
            stat = (root / path.lstrip("/")).lstat()
            sizes[(stat.st_dev, stat.st_ino)] = stat.st_size
        info["installed_bytes"] = sum(sizes.values())
    (work / "netbsd-syspkg.json").write_text(json.dumps(packages, indent=2, sort_keys=True) + "\n")


def populate(d):
    report = json.loads((Path(d.getVar("WORKDIR")) / "netbsd-syspkg.json").read_text())
    pn = d.getVar("PN")
    packages = sorted(report)
    d.setVar("PACKAGES", " ".join([pn + "-src", pn + "-dbg"] + packages + [pn]))
    for package in packages + [pn]:
        d.setVar("FILES:" + package, "")
        d.setVar("RDEPENDS:" + package, "")
        d.setVar("RRECOMMENDS:" + package, "")
        d.setVar("DEBIAN_NOAUTONAME:" + package, "1")
    for package, info in report.items():
        d.setVar("FILES:" + package, " ".join(glob.escape(path) for path in info["files"]))
        d.setVar("CONFFILES:" + package, " ".join(info["conffiles"]))
        d.setVar("RDEPENDS:" + package, " ".join(info["depends"]))
        if not package.endswith("-dev") and any(path.endswith(".so") for path in info["files"]):
            d.appendVar("INSANE_SKIP:" + package, " dev-so")
    runtime = [package for package in packages
               if not package.endswith(("-dev", "-staticdev", "-doc"))]
    d.setVar("ALLOW_EMPTY:" + pn, "1")
    d.setVar("RDEPENDS:" + pn, " ".join(runtime))
