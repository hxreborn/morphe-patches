#!/usr/bin/env python3
import re
import subprocess
import sys
from fnmatch import fnmatchcase
from pathlib import Path

KOTLIN_TEMPLATE = "spotless/copyright-kotlin.txt"
BLOCK_TEMPLATE = "spotless/copyright-block.txt"
EXEMPT_LIST = "spotless/header-exempt.txt"
TARGETS = (
    (KOTLIN_TEMPLATE, ("patches/*.kt",)),
    (BLOCK_TEMPLATE, (
        "extensions/*.java",
        "patches/src/tools/*.java",
        "extensions/*.c",
        "extensions/*.h",
        "extensions/*.cpp",
        "extensions/*.js",
        "patches/src/*.js",
        "patches/src/*.cjs",
        ".github/scripts/*.js",
        ".github/scripts/*.mjs",
    )),
)
BUILD_OUTPUT = "*/build/*"


def header_pattern(template_path):
    template = Path(template_path).read_text()
    return re.compile(re.escape(template).replace(re.escape("$YEAR"), r"\d{4}(?:-\d{4})?"))


def template_for(path, exempt):
    if path in exempt or fnmatchcase(path, BUILD_OUTPUT):
        return None
    for template, patterns in TARGETS:
        if any(fnmatchcase(path, pattern) for pattern in patterns):
            return template
    return None


def git(*args):
    return subprocess.run(("git", *args), check=True, capture_output=True, text=True).stdout


def main():
    staged = "--staged" in sys.argv[1:]
    listing = git("diff", "--cached", "--name-only", "--diff-filter=ACMR") if staged else git("ls-files")
    paths = listing.splitlines()
    exempt = {line.strip() for line in Path(EXEMPT_LIST).read_text().splitlines() if line.strip()}
    patterns = {template: header_pattern(template) for template, _ in TARGETS}
    missing = []
    for path in paths:
        template = template_for(path, exempt)
        if template is None:
            continue
        text = git("show", f":{path}") if staged else Path(path).read_text()
        if not patterns[template].match(text):
            missing.append(path)
    if missing:
        print("Missing or outdated license header:", file=sys.stderr)
        for path in missing:
            print(f"  {path}", file=sys.stderr)
        print("Run ./gradlew spotlessApply and stage the result.", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
