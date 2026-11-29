import os
from pathlib import Path
import subprocess
import tempfile
import unittest


SCRIPT = Path(__file__).with_name("fetch_assets.sh")


class FetchAssetsTests(unittest.TestCase):
    def run_fetch(self, mode):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            git = root / "git"
            git.write_text('''#!/bin/sh
n=$(cat "$CALLS" 2>/dev/null || echo 0)
n=$((n+1))
echo "$n" > "$CALLS"
if [ "$MODE" = missing ]; then echo 'fatal: remote ref not found' >&2; exit 128; fi
if [ "$MODE" = success ] && [ "$n" -eq 2 ]; then exit 0; fi
echo 'HTTP 503 Service Unavailable' >&2
exit 128
''')
            git.chmod(0o755)
            sleep = root / "sleep"
            sleep.write_text('#!/bin/sh\nprintf "%s\\n" "$*" >> "$DELAYS"\n')
            sleep.chmod(0o755)
            env = dict(os.environ, PATH=tmp + os.pathsep + os.environ["PATH"],
                       CALLS=str(root / "calls"), DELAYS=str(root / "delays"), MODE=mode)
            result = subprocess.run(["bash", str(SCRIPT)], env=env, capture_output=True, text=True)
            delays = (root / "delays").read_text().splitlines() if (root / "delays").exists() else []
            return result.returncode, int((root / "calls").read_text()), delays

    def test_recovers_transient_failure(self):
        self.assertEqual(self.run_fetch("success"), (0, 2, ["2"]))

    def test_exhausts_three_attempts_without_final_sleep(self):
        self.assertEqual(self.run_fetch("unavailable"), (128, 3, ["2", "4"]))

    def test_stops_on_permanent_failure(self):
        self.assertEqual(self.run_fetch("missing"), (128, 1, []))


if __name__ == "__main__":
    unittest.main()
