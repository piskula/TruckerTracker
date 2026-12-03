import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import textwrap
import unittest


class ArchiveIosAppTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.bash = shutil.which("bash")
        if cls.bash is None:
            raise RuntimeError("Bash is required")
        action = Path(__file__).resolve().parents[1] / "actions" / "archive-ios-app" / "action.yml"
        cls.action = action.read_text()

    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        self.addCleanup(self.directory.cleanup)
        self.root = Path(self.directory.name)
        self.symbol = self.root / "archives/iosApp-staging.xcarchive/dSYMs/iosApp.app.dSYM/Contents/Resources/DWARF/iosApp"
        uploader = self.root / "archives/SourcePackages/checkouts/firebase-ios-sdk/Crashlytics/upload-symbols"
        uploader.parent.mkdir(parents=True)
        uploader.write_text("printf '%s\\n' \"$@\" > uploaded\nexit \"${UPLOAD_EXIT:-0}\"\n")
        uploader.chmod(0o755)

    def run_step(self, name, prefix="", **env):
        step = self.action.split(f"        -   name: {name}", 1)[1]
        step = step.split("\n        -   name:", 1)[0]
        script = textwrap.dedent(step.split("            run: |\n", 1)[1])
        return subprocess.run(
            [self.bash, "-e", "-o", "pipefail"],
            input=prefix + script,
            text=True,
            cwd=self.root,
            env=dict(os.environ, APP_ENVIRONMENT="staging", RUNNER_TEMP="archives", **env),
            capture_output=True,
        )

    def test_debug_and_release_archives_generate_dsyms(self):
        for configuration in ("Debug", "Release"):
            with self.subTest(configuration=configuration):
                result = self.run_step(
                    "Archive iOS app",
                    prefix="xcodebuild() { printf '%s\\n' \"$@\" > archive-arguments; }\n",
                    CONFIGURATION=configuration,
                )
                self.assertEqual(result.returncode, 0, result.stderr)
                arguments = (self.root / "archive-arguments").read_text().splitlines()
                self.assertIn("DEBUG_INFORMATION_FORMAT=dwarf-with-dsym", arguments)
                self.assertEqual(arguments[arguments.index("-configuration") + 1], configuration)

    def test_uploads_archive_symbols(self):
        self.symbol.parent.mkdir(parents=True)
        self.symbol.write_bytes(b"symbols")
        result = self.run_step("Upload debug symbols to Crashlytics")
        self.assertEqual(result.returncode, 0, result.stderr)
        self.assertIn("archives/iosApp-staging.xcarchive/dSYMs", (self.root / "uploaded").read_text())

    def test_rejects_missing_or_empty_app_symbols(self):
        for empty in (False, True):
            with self.subTest(empty=empty):
                if empty:
                    self.symbol.parent.mkdir(parents=True)
                    self.symbol.touch()
                result = self.run_step("Upload debug symbols to Crashlytics")
                self.assertNotEqual(result.returncode, 0)
                self.assertIn("::error::", result.stdout)
                self.assertFalse((self.root / "uploaded").exists())

    def test_propagates_upload_failure(self):
        self.symbol.parent.mkdir(parents=True)
        self.symbol.write_bytes(b"symbols")
        result = self.run_step("Upload debug symbols to Crashlytics", UPLOAD_EXIT="1")
        self.assertNotEqual(result.returncode, 0)
        self.assertTrue((self.root / "uploaded").exists())


if __name__ == "__main__":
    unittest.main()
