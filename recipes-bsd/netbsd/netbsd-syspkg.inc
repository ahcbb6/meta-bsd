NETBSD_SYSPKG_DIR = "${LAYERDIR_bsd}/lib/netbsd_syspkg"
PACKAGES_DYNAMIC = "^netbsd-(?!base-files(?:-|$)|libc(?:-|$)|libraries(?:-|$)|librt(?:-|$)|libutil(?:-|$))(base-|comp-|etc-|games-|man-|misc-|text-|lib|pam-|runtime$|network$|rc$).*"
PACKAGE_NO_LOCALE = "1"
PKGDATA_VARS += "INSANE_SKIP"

python netbsd_exclude_bootstrap_files() {
    import json
    from pathlib import Path
    import oe.packagedata

    root = Path(d.getVar("D"))
    owners = {}
    for recipe in d.getVar("NETBSD_BOOTSTRAP_RECIPES").split():
        data = oe.packagedata.read_pkgdata(recipe, d)
        if not data.get("PACKAGES"):
            bb.fatal("Missing bootstrap package metadata for " + recipe)
        for package in data["PACKAGES"].split():
            data = oe.packagedata.read_subpkgdata(package, d)
            if not data:
                bb.fatal("Missing bootstrap subpackage metadata for " + package)
            for path in json.loads(data.get("FILES_INFO:" + package, "{}")):
                if not path.startswith("/") or ".." in Path(path).parts:
                    bb.fatal("Invalid bootstrap package path: " + path)
                if path in owners and owners[path] != package:
                    bb.fatal("Overlapping bootstrap ownership: " + path)
                owners[path] = package
    # FILES_INFO omits directory symlinks, including this headers-dev alias.
    alias = "/usr/include/machine"
    if not (root / alias.lstrip("/")).is_symlink():
        bb.fatal("Missing NetBSD machine-header alias")
    if owners.setdefault(alias, "netbsd-headers-dev") != "netbsd-headers-dev":
        bb.fatal("Unexpected package owner for the machine-header alias")
    for path in owners:
        target = root / path.lstrip("/")
        if target.is_symlink() or target.is_file():
            target.unlink()
    directories = {parent for path in owners for parent in Path(path).parents
                   if parent != Path("/")}
    for directory in sorted(directories, key=lambda path: len(path.parts), reverse=True):
        target = root / str(directory).lstrip("/")
        if target.is_dir() and not target.is_symlink() and not any(target.iterdir()):
            target.rmdir()
    (Path(d.getVar("WORKDIR")) / "netbsd-bootstrap-owners.json").write_text(
        json.dumps(owners, indent=2, sort_keys=True) + "\n"
    )
}
do_install[postfuncs] += "netbsd_exclude_bootstrap_files netbsd_prepare_syspkg"

python netbsd_prepare_syspkg() {
    import netbsd_syspkg
    netbsd_syspkg.prepare(d)
}
netbsd_prepare_syspkg[vardeps] += "D NETBSD_DESTDIR WORKDIR PN"
do_install[file-checksums] += "${NETBSD_SYSPKG_DIR}/__init__.py:True"

python netbsd_populate_syspkg() {
    import netbsd_syspkg
    netbsd_syspkg.populate(d)
}
PACKAGE_PREPROCESS_FUNCS:prepend = "netbsd_populate_syspkg "
netbsd_populate_syspkg[vardeps] += "WORKDIR PN"
do_package[file-checksums] += "${NETBSD_SYSPKG_DIR}/__init__.py:True"

python netbsd_normalize_debug_sources() {
    from pathlib import Path
    import shlex

    mappings = []
    for flag in shlex.split(d.getVar("DEBUG_PREFIX_MAP")):
        if flag.startswith("-ffile-prefix-map="):
            source, target = flag.split("=", 2)[1:]
            mappings.append((source.encode(), target.encode()))
    if not mappings:
        bb.fatal("Missing compiler prefix maps for NetBSD debug sources")
    mappings.sort(key=lambda mapping: len(mapping[0]), reverse=True)
    root = Path(d.getVar("PKGD") + d.getVar("TARGET_DBGSRC_DIR"))
    # Compiler prefix maps do not rewrite yacc #line directives or generator comments.
    for path in root.rglob("*"):
        if path.suffix not in (".c", ".h") or not path.is_file() or path.is_symlink():
            continue
        original = path.read_bytes()
        normalized = original
        for source, target in mappings:
            normalized = normalized.replace(source, target)
        if normalized != original:
            path.write_bytes(normalized)
}
PACKAGESPLITFUNCS:prepend = "netbsd_normalize_debug_sources "
