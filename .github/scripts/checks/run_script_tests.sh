#!/usr/bin/env bash
set -euo pipefail
python3 .github/scripts/checks/check_android_regex.py
python3 .github/scripts/checks/check_vendor_content.py
python3 .github/scripts/checks/check_headers.py
node --test .github/scripts/issue-triage/test-titles.js
for test in .github/scripts/test_*.py .github/scripts/*/test_*.py .github/actions/triage/test_*.py; do
    python3 "$test"
done
for test in extensions/*/src/test/js/*.test.js; do
    node "$test"
done
