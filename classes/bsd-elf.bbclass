PACKAGEQA_EXTRA_MACHDEFFUNCS:append = " bsd_elf_machine"

def bsd_elf_machine(machdata, d):
    machdata["netbsd"] = {
        "x86_64": (62, 0, 0, True, 64),
        "aarch64": (183, 0, 0, True, 64),
    }
    freebsd_os = d.getVar("FREEBSD_TARGET_OS")
    if freebsd_os:
        machdata[freebsd_os] = {
            "x86_64": (62, 9, 0, True, 64),
            "aarch64": (183, 9, 0, True, 64),
        }
    return machdata

def netbsd_qa_check_useless_rpaths(file, name, d, elf):
    import os
    import re
    import oe.qa

    if not elf:
        return
    # NetBSD's rtld searches /usr/lib by default, but not /lib.
    for line in elf.run_objdump("-p", d).splitlines():
        match = re.match(r"\s+(?:RPATH|RUNPATH)\s+(.*)", line)
        if match and os.path.normpath(match.group(1)) == "/usr/lib":
            oe.qa.handle_error(
                "useless-rpaths",
                "%s: %s contains probably-redundant RPATH %s" %
                (name, package_qa_clean_path(file, d, name), match.group(1)),
                d,
            )

python () {
    if d.getVar("TARGET_OS") == "netbsd":
        d.setVarFlag("QAPATHTEST", "useless-rpaths", "netbsd_qa_check_useless_rpaths")
}
