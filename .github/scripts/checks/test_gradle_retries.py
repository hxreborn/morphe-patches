import os
import subprocess
import tempfile
from pathlib import Path


SCRIPT = Path(__file__).with_name("run_gradle_tests.sh").resolve()


def run(error, *args):
    with tempfile.TemporaryDirectory() as directory:
        root = Path(directory)
        for name, body in (("gradlew", 'echo "$ERROR"; exit 7'), ("sleep", 'echo "$1" >> delays')):
            executable = root / name
            executable.write_text("#!/bin/sh\n" + body + "\n")
            executable.chmod(0o755)
        env = dict(os.environ, PATH=f"{root}:{os.environ['PATH']}", RUNNER_TEMP=directory, ERROR=error)
        result = subprocess.run(["bash", SCRIPT, *args], cwd=root, env=env, capture_output=True, text=True)
        assert result.returncode == 7, result
        delays = root / "delays"
        return list(map(int, delays.read_text().split())) if delays.exists() else []


for limited in ("Received status code 429 from server: Too Many Requests", "429 Too Many Requests"):
    first, second = run(limited)
    assert 30 <= first <= 40 and 60 <= second <= 70
    assert not run(limited, "--offline")
assert run("Could not GET artifact") == [30, 30]
assert not run("Unit test failed")
