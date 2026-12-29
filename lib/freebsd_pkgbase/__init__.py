#!/usr/bin/env python3
# SPDX-License-Identifier: MIT

"""Translate FreeBSD pkgbase metadata into OpenEmbedded package definitions.

    FreeBSD installation + upstream package metadata
                            |
                            v
                     freebsd_pkgbase
                            |
                            v
           OE package definitions and dependencies
                            |
                            v
            Standard OE packaging and rootfs creation

FreeBSD installs world and kernel into one tree, recording component ownership
in METALOG and dependencies/set membership in UCL. OE does not consume those
formats directly, so this adapter uses upstream's manifest generators to derive
PACKAGES, FILES, CONFFILES and RDEPENDS instead of maintaining duplicate file
lists. It also accounts for generated databases, OE naming/development-package
conventions, command alternatives and script/PAM dependencies. Standard OE
packaging still detects shared-library dependencies and creates the packages.
"""

import glob
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile


REPLACED_PATHS = {
    "/etc/rc.conf", "/etc/fstab", "/etc/ttys", "/boot/loader.conf",
    "/boot.config", "/root/.shrc",
}


def decode_path(value):
    return re.sub(r"\\([0-7]{3})", lambda match: chr(int(match[1], 8)), value)


def package_name(name, path):
    name = name.replace("_", "-")
    if path.startswith("/boot/kernel/"):
        return "freebsd-kernel"
    if path.startswith("/usr/lib/freebsd-boot/"):
        return "freebsd-system-bootblocks"
    if name.endswith("-dev") and path.endswith(".a"):
        return "freebsd-" + name[:-4] + "-staticdev"
    return "freebsd-" + name


def runtime_dependencies(root, owners):
    dependencies = {}

    def require(package, path):
        if path not in owners:
            raise ValueError(f"{package}: unavailable runtime dependency: {path}")
        if owners[path] != package:
            dependencies.setdefault(package, set()).add(owners[path])

    for path, package in owners.items():
        target = root / path.lstrip("/")
        # Documentation/build-system examples may name optional host tools.
        if path.startswith("/usr/share/") or target.is_symlink() or not target.is_file():
            continue
        if not target.stat().st_mode & 0o111:
            continue
        with target.open("rb") as stream:
            line = stream.readline(256)
        if line.startswith(b"#!"):
            interpreter = line[2:].strip().split()[0].decode("ascii")
            require(package, interpreter)

    # libpam loads its policy and modules rather than linking against them.
    pam = "/usr/lib/libpam.so.6"
    if pam in owners:
        require(owners[pam], "/etc/pam.d/system")
        for config in sorted((root / "etc/pam.d").iterdir()):
            package = owners["/" + str(config.relative_to(root))]
            for line in config.read_text().splitlines():
                fields = line.split("#", 1)[0].split()
                if len(fields) < 3:
                    continue
                if fields[1] == "include":
                    require(package, "/etc/pam.d/" + fields[2])
                elif fields[2].endswith(".so"):
                    module = fields[2]
                    require(package, module if module.startswith("/") else "/usr/lib/" + module)
    return dependencies


def prepare(d):
    source = Path(d.getVar("S"))
    root = Path(d.getVar("D"))
    work = Path(d.getVar("WORKDIR"))
    flua = str(Path(d.getVar("FREEBSD_BOOTSTRAP_TOOLS")) / "usr/libexec/flua")
    packages = {}
    owners = {}
    configs = {}
    upstream_names = {}
    directories = {}
    with tempfile.TemporaryDirectory(prefix="pkgbase-", dir=work) as temporary:
        temporary = Path(temporary)
        metalog = (work / "freebsd.METALOG").read_text()
        # Upstream creates kernel plists separately with kernel=1.
        lines = sorted(metalog.splitlines())
        skeleton = {decode_path(line.split()[0].removeprefix("."))
                    for line in lines if "type=dir" in line.split()}
        directories["/usr/local"] = ("freebsd-runtime", "runtime")
        kernel = {line for line in lines if line.split() and line.split()[0].startswith("./boot/kernel/")}
        world = [line for line in lines if line not in kernel]
        for records, options in ((world, []), (sorted(kernel), ["-v", "kernel=1"])):
            subprocess.run(
                ["awk", *options, "-f", str(source / "release/scripts/mtree-to-plist.awk")],
                input="\n".join(records) + "\n",
                text=True, cwd=temporary, check=True,
            )
        for plist in sorted(temporary.glob("*.plist")):
            upstream = plist.stem
            for line in plist.read_text().splitlines():
                match = re.fullmatch(r"@(\w*)\([^)]*\) (/.+)", line)
                if not match:
                    raise ValueError(f"Unrecognised pkgbase plist entry: {line}")
                kind, path = match.groups()
                path = decode_path(path)
                target = root / path.lstrip("/")
                if path in REPLACED_PATHS:
                    continue
                if any(character.isspace() for character in path):
                    raise ValueError(f"Package path contains whitespace: {path}")
                package = package_name(upstream, path)
                if kind == "dir":
                    directories[path] = (package, upstream)
                    continue
                if not os.path.lexists(target):
                    raise ValueError(f"Missing pkgbase install target: {path}")
                if path in owners and owners[path] != package:
                    raise ValueError(f"Conflicting package owners for {path}: {owners[path]}, {package}")
                owners[path] = package
                packages.setdefault(package, set()).add(path)
                upstream_names[package] = upstream
                if package.endswith("-staticdev"):
                    development = package[:-10] + "-dev"
                    packages.setdefault(development, set())
                    upstream_names[development] = upstream
                if kind == "config":
                    configs.setdefault(package, set()).add(path)

        # Linker-script aliases (notably libxnet.so -> libc.so) are development
        # files even where upstream's link-install rule omits the dev tag.
        for path, package in list(owners.items()):
            target = root / path.lstrip("/")
            if not path.endswith(".so") or not target.is_symlink():
                continue
            linked = os.path.normpath(os.path.join(os.path.dirname(path), os.readlink(target)))
            development = owners.get(linked, "")
            if development.endswith("-dev") and development != package:
                packages[package].remove(path)
                packages[development].add(path)
                owners[path] = development

        # pkgbase normally generates these in target-side package scripts.
        # installworld generates them for our initial, cross-built filesystem.
        generated = {
            "/etc/master.passwd": ("/etc/passwd", "/etc/pwd.db", "/etc/spwd.db"),
            "/etc/login.conf": ("/etc/login.conf.db",),
            "/etc/services": ("/var/db/services.db",),
        }
        for original, paths in generated.items():
            package = owners[original]
            for path in paths:
                if not os.path.lexists(root / path.lstrip("/")):
                    raise ValueError(f"Missing generated database: {path}")
                owners[path] = package
                packages[package].add(path)
                if path.startswith("/etc/"):
                    configs.setdefault(package, set()).add(path)
        certificates = [root / "etc/ssl/cert.pem"]
        for directory in ("etc/ssl/certs", "etc/ssl/untrusted"):
            certificates.extend((root / directory).glob("*"))
        for target in certificates:
            if not target.is_file() and not target.is_symlink():
                raise ValueError(f"Invalid generated certificate: {target}")
            path = "/" + str(target.relative_to(root))
            owners[path] = "freebsd-caroot"
            packages["freebsd-caroot"].add(path)

        # These copies are layer-owned boot inputs, not FreeBSD install targets.
        for path in (root / "usr/lib/freebsd-boot").glob("*"):
            relative = "/" + str(path.relative_to(root))
            owners[relative] = "freebsd-system-bootblocks"
            packages.setdefault("freebsd-system-bootblocks", set()).add(relative)

        # FILES directory entries recurse. Only assign empty directories; parents
        # of files are copied automatically. Drop skeletons for disabled features.
        for directory, dirs, files in os.walk(root, topdown=False):
            target = Path(directory)
            if target == root or any(target.iterdir()):
                continue
            path = "/" + str(target.relative_to(root))
            if path not in directories:
                if path not in skeleton:
                    raise ValueError(f"Empty directory without mtree metadata: {path}")
                # Untagged mtree-only skeletons have no pkgbase payload.
                target.rmdir()
                continue
            package, upstream = directories[path]
            if package in packages:
                packages[package].add(path)
                owners[path] = package
            else:
                target.rmdir()

        unowned = []
        for directory, dirs, files in os.walk(root):
            for name in files + [name for name in dirs if (Path(directory) / name).is_symlink()]:
                path = "/" + str((Path(directory) / name).relative_to(root))
                if path not in owners:
                    unowned.append(path)
        if unowned:
            raise ValueError("Files without pkgbase ownership:\n" + "\n".join(sorted(unowned)))

        metadata = {}
        for package in sorted(packages):
            upstream = upstream_names.get(package)
            if upstream is None:
                metadata[package] = {"deps": {}, "annotations": {"set": ""}}
                continue
            generic = re.sub(r"-(dev|dbg|man)(-lib32)?$|-lib32$|-lib$", "", upstream)
            output = temporary / (upstream + ".ucl")
            subprocess.run([
                flua, str(source / "release/packages/generate-ucl.lua"),
                "PKGNAME", upstream, "PKGGENNAME", generic,
                "VERSION", d.getVar("PV"), "PKG_NAME_PREFIX", "freebsd",
                "PKG_MAINTAINER", "FreeBSD", "PKG_WWW", "https://www.freebsd.org/",
                "CAP_MKDB_ENDIAN", "-l",
                "KERNEL_NAME", "GENERIC", "KERNEL_FLAVOR", "",
                "UCLFILES", str(source / "release/packages/ucl"),
                str(source / "release/packages/template.ucl"), str(output),
            ], check=True)
            result = subprocess.run([
                flua, str(Path(__file__).with_name("pkgbase-json.lua")), str(output),
            ], check=True, capture_output=True, text=True)
            metadata[package] = json.loads(result.stdout)

    runtime = runtime_dependencies(root, owners)
    report = {}
    for package, paths in sorted(packages.items()):
        info = metadata[package]
        dependencies = {name.replace("_", "-") for name in info.get("deps", {})} - {package}
        upstream_dependencies = sorted(dependencies)
        dependencies.update(runtime.get(package, set()))
        if package.endswith("-staticdev"):
            dependencies.add(package[:-10] + "-dev")
        missing = dependencies - packages.keys()
        if missing:
            raise ValueError(f"{package}: unavailable upstream dependencies: {sorted(missing)}")
        report[package] = {
            "upstream": upstream_names.get(package),
            "files": sorted(paths),
            "conffiles": sorted(configs.get(package, set())),
            "depends": sorted(dependencies),
            "upstream_depends": upstream_dependencies,
            "sets": info.get("annotations", {}).get("set", "").split(","),
            "summary": info.get("comment", package),
            "installed_bytes": sum((root / path.lstrip("/")).lstat().st_size for path in paths),
        }
    (work / "freebsd-pkgbase.json").write_text(json.dumps(report, indent=2, sort_keys=True) + "\n")


def populate(d):
    report = json.loads((Path(d.getVar("WORKDIR")) / "freebsd-pkgbase.json").read_text())
    pn = d.getVar("PN")
    groups = [pn, "freebsd-set-minimal"]
    packages = sorted(report)
    # Keep OE's generated debug/source packages separate from upstream runtime files.
    d.setVar("PACKAGES", " ".join([pn + "-src", pn + "-dbg"] + packages + groups))
    for package in packages + groups:
        d.setVar("FILES:" + package, "")
        d.setVar("RDEPENDS:" + package, "")
        d.setVar("RRECOMMENDS:" + package, "")
        d.setVar("DEBIAN_NOAUTONAME:" + package, "1")
    for package, info in report.items():
        # Alternatives rewrites literal paths before FILES glob expansion.
        d.setVar("FILES:" + package, " ".join(info["files"]))
        if not info["files"]:
            d.setVar("ALLOW_EMPTY:" + package, "1")
        d.setVar("CONFFILES:" + package, " ".join(info["conffiles"]))
        d.setVar("SUMMARY:" + package, info["summary"])
        d.setVar("RDEPENDS:" + package, " ".join(info["depends"]))
        # pkgbase assigns loadable module entry points, including their .so
        # symlinks, to runtime packages rather than development packages.
        modules = [path for path in info["files"] if path.endswith(".so")]
        if modules and not package.endswith("-dev"):
            d.appendVar("INSANE_SKIP:" + package, " dev-so")
    runtime = [package for package in packages if not package.endswith(("-dev", "-staticdev", "-dbg", "-man"))
               and package not in ("freebsd-kernel", "freebsd-bootloader", "freebsd-system-bootblocks")]
    minimal = [package for package in packages if "minimal" in report[package]["sets"]]
    for package, members in ((pn, runtime), ("freebsd-set-minimal", minimal)):
        d.setVar("ALLOW_EMPTY:" + package, "1")
        d.setVar("RDEPENDS:" + package, " ".join(members))
    owners = {path: package for package, info in report.items() for path in info["files"]}
    for path in d.getVar("FREEBSD_ALTERNATIVE_PATHS").split():
        if path not in owners:
            raise ValueError(f"Missing native alternative: {path}")
        package = owners[path]
        name = "lbracket" if os.path.basename(path) == "[" else os.path.basename(path)
        d.appendVar("ALTERNATIVE:" + package, " " + name)
        d.setVarFlag("ALTERNATIVE_LINK_NAME", name, path)


def escape_files(d):
    report = json.loads((Path(d.getVar("WORKDIR")) / "freebsd-pkgbase.json").read_text())
    for package in report:
        d.setVar("FILES:" + package, " ".join(
            glob.escape(path) for path in d.getVar("FILES:" + package).split()))
