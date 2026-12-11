# Translate FreeBSD package metadata into something OE can understand

FREEBSD_PKGBASE_DIR = "${LAYERDIR_bsd}/lib/freebsd_pkgbase"

PACKAGES_DYNAMIC = "^freebsd-(?!base-files(?:-|$)|image(?:-|$)|tools-native(?:-|$)).*"
PACKAGE_NO_LOCALE = "1"
# Preserve dynamically assigned module exemptions for the separate QA task.
PKGDATA_VARS += "INSANE_SKIP"

python freebsd_prepare_pkgbase() {
    import freebsd_pkgbase
    freebsd_pkgbase.prepare(d)
}
do_install[postfuncs] += "freebsd_prepare_pkgbase"
freebsd_prepare_pkgbase[vardeps] += "S D WORKDIR PV FREEBSD_BOOTSTRAP_TOOLS"
do_install[file-checksums] += "${FREEBSD_PKGBASE_DIR}/__init__.py:True ${FREEBSD_PKGBASE_DIR}/pkgbase-json.lua:True"

python freebsd_populate_pkgbase() {
    import freebsd_pkgbase
    freebsd_pkgbase.populate(d)
}
PACKAGE_PREPROCESS_FUNCS:prepend = "freebsd_populate_pkgbase "
freebsd_populate_pkgbase[vardeps] += "WORKDIR PN FREEBSD_ALTERNATIVE_PATHS"
python freebsd_escape_pkgbase_files() {
    import freebsd_pkgbase
    freebsd_pkgbase.escape_files(d)
}
PACKAGE_PREPROCESS_FUNCS:append = " freebsd_escape_pkgbase_files"
freebsd_escape_pkgbase_files[vardeps] += "WORKDIR"
do_package[file-checksums] += "${FREEBSD_PKGBASE_DIR}/__init__.py:True"
