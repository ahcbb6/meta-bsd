# SPDX-License-Identifier: MIT

from pathlib import Path
import subprocess
import tempfile
import unittest

import artifacts


class ImageArtifactsTests(unittest.TestCase):
    def fixture(self, build, distro, machine):
        deploy = build / "tmp/deploy/images" / machine
        deploy.mkdir(parents=True)
        for profile in ("full", "base", "minimal"):
            for suffix in (".wic", ".tar.zst", ".qemuboot.conf", ".manifest"):
                (deploy / f"{distro}-image-{profile}-{machine}.rootfs{suffix}").write_text("fixture")
        if machine == "qemuarm64":
            (deploy / "edk2-aarch64-code.fd").write_text("firmware")
        metadata = "netbsd-syspkg.json" if distro == "netbsd" else "freebsd-pkgbase.json"
        (deploy / metadata).write_text("{}")
        return deploy, metadata

    def test_archives_for_both_distributions_and_machines(self):
        for distro in ("freebsd", "netbsd"):
            for machine in ("qemux86-64", "qemuarm64"):
                with self.subTest(distro=distro, machine=machine), tempfile.TemporaryDirectory() as directory:
                    build = Path(directory) / "build"
                    output = Path(directory) / "artifacts"
                    _, metadata = self.fixture(build, distro, machine)
                    command = [str(Path(__file__).with_name("artifacts.py")), "images",
                               str(build), str(output), machine]
                    if distro == "netbsd":
                        command += ["--distro", distro]
                    subprocess.run(["python3", *command], check=True)
                    archive = output / f"{distro}-image-{machine}.tar.zst"
                    entries = subprocess.check_output(
                        ["tar", "--zstd", "-tf", str(archive)], text=True).splitlines()
                    self.assertIn(metadata, entries)
                    for profile in ("full", "base", "minimal"):
                        self.assertIn(f"{distro}-image-{profile}-{machine}.rootfs.wic", entries)
                    if machine == "qemuarm64":
                        self.assertIn("edk2-aarch64-code.fd", entries)

    def test_missing_netbsd_image_or_firmware_fails(self):
        for missing in ("netbsd-image-minimal-qemuarm64.rootfs.wic", "edk2-aarch64-code.fd"):
            with self.subTest(missing=missing), tempfile.TemporaryDirectory() as directory:
                build = Path(directory) / "build"
                output = Path(directory) / "artifacts"
                deploy, _ = self.fixture(build, "netbsd", "qemuarm64")
                (deploy / missing).unlink()
                with self.assertRaisesRegex(RuntimeError, "Missing"):
                    artifacts.images(build, output, "qemuarm64", "netbsd")
                self.assertFalse(output.exists())


if __name__ == "__main__":
    unittest.main()
