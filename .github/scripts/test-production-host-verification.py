import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest


class ProductionHostVerificationTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.bash = shutil.which("bash")
        if cls.bash is None:
            raise RuntimeError("Bash is required")
        workflow = Path(__file__).resolve().parents[1] / "workflows" / "build-server.yml"
        job = workflow.read_text().split("    deploy-production:", 1)[1]
        job = job.split("    dependency-submission:", 1)[0]
        script = job.split("                run: |\n", 1)[1]
        cls.script = "\n".join(
            line[20:] if line.startswith(" " * 20) else line
            for line in script.splitlines()
        )
        subprocess.run([cls.bash, "-n"], input=cls.script, text=True, check=True)

    def setUp(self):
        self.directory = tempfile.TemporaryDirectory()
        self.addCleanup(self.directory.cleanup)
        self.root = Path(self.directory.name)
        result = self.run_bash(
            "ssh-keygen -q -t ed25519 -N '' -f key-one && "
            "ssh-keygen -q -t ed25519 -N '' -f key-two"
        )
        self.assertEqual(result.returncode, 0, "Test key generation failed")
        self.first = "example.invalid " + (self.root / "key-one.pub").read_text()
        self.second = "example.invalid " + (self.root / "key-two.pub").read_text()
        result = self.run_bash("ssh-keygen -lf key-one.pub -E sha256")
        self.assertEqual(result.returncode, 0, "Test fingerprint generation failed")
        self.fingerprint = result.stdout.split()[1]
        (self.root / "artifact").mkdir()
        (self.root / "artifact" / "module-server-test.jar").write_bytes(b"test artifact")
        (self.root / "expected-host").write_text(self.first)

    def run_bash(self, script, env=None):
        return subprocess.run(
            [self.bash],
            input=script,
            text=True,
            cwd=self.root,
            env=env,
            capture_output=True,
        )

    def deploy(self, scanned, scan_exit=0, fingerprint=None):
        (self.root / "scanned-fixture").write_text(scanned)
        env = dict(
            os.environ,
            DEPLOY_HOST="example.invalid",
            DEPLOY_USER="test-user",
            DEPLOY_SSH_KEY="test-private-key",
            DEPLOY_SSH_FINGERPRINT=self.fingerprint if fingerprint is None else fingerprint,
            SERVER_VERSION="1.2.3",
            GITHUB_RUN_ID="123",
            GITHUB_RUN_ATTEMPT="1",
            SCAN_EXIT=str(scan_exit),
        )
        mocks = """
ssh-keyscan() { cat scanned-fixture; return "$SCAN_EXIT"; }
verify_connection() {
    printf 'connection\\n' >> connections
    local known_hosts='' strict='' global_hosts='' update_keys=''
    for argument in "$@"; do
        case "$argument" in
            UserKnownHostsFile=*) known_hosts="${argument#UserKnownHostsFile=}" ;;
            StrictHostKeyChecking=yes) strict=yes ;;
            GlobalKnownHostsFile=/dev/null) global_hosts=disabled ;;
            UpdateHostKeys=no) update_keys=disabled ;;
        esac
    done
    [[ "$strict" == yes && -n "$known_hosts" &&
        "$global_hosts" == disabled && "$update_keys" == disabled ]] &&
        cmp -s "$known_hosts" expected-host
}
ssh() { verify_connection "$@"; }
scp() { verify_connection "$@"; }
"""
        return self.run_bash(mocks + self.script, env)

    def assert_blocked(self, result, message):
        self.assertNotEqual(result.returncode, 0)
        self.assertIn(message, result.stdout)
        self.assertFalse((self.root / "connections").exists())
        self.assertNotIn(self.fingerprint, result.stdout + result.stderr)

    def test_only_matching_host_key_is_trusted(self):
        result = self.deploy("# discovered keys\n" + self.second + self.first)
        self.assertEqual(result.returncode, 0, "Verified mocked deployment failed")
        self.assertEqual((self.root / "connections").read_text().splitlines(), ["connection"] * 3)

    def test_mismatched_key_blocks_authentication(self):
        self.assert_blocked(
            self.deploy(self.second),
            "Production SSH host fingerprint does not match",
        )

    def test_failed_scan_blocks_authentication_even_with_matching_output(self):
        self.assert_blocked(
            self.deploy(self.first, scan_exit=1),
            "Production SSH host-key discovery failed",
        )

    def test_empty_scan_blocks_authentication(self):
        self.assert_blocked(
            self.deploy(""),
            "Production SSH host fingerprint does not match",
        )

    def test_invalid_host_key_blocks_authentication(self):
        self.assert_blocked(
            self.deploy("example.invalid ssh-ed25519 invalid-key\n"),
            "Production SSH host-key verification failed",
        )

    def test_missing_fingerprint_blocks_authentication(self):
        self.assert_blocked(
            self.deploy(self.first, fingerprint=""),
            "Missing required production secret: DEPLOY_SSH_FINGERPRINT",
        )


if __name__ == "__main__":
    unittest.main()
