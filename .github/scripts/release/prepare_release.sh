#!/usr/bin/env bash
set -euo pipefail

version=$1
bundle=patches/build/libs/patches-$version.mpp
test -f "$bundle"
jq -e --arg version "$version" '.version == $version' patches-list.json >/dev/null
sed -i -E "s/^version[[:space:]]*=.*/version = $version/" gradle.properties
grep -Fxq "version = $version" gradle.properties
if [[ -n ${MORPHE_SIGNING_KEY:-} || -f morphe-signing.pub ]]; then
    java -cp 'patches/build/bundleSigner/*' .github/scripts/release/SignReleaseBundle.java "$bundle" morphe-signing.pub
fi
python3 .github/scripts/readme/generate_patches_readme.py "$GITHUB_REPOSITORY" "$GITHUB_REF_NAME" patches-list.json README.md PATCHES.md
python3 .github/scripts/release/generate_issue_forms.py patches-list.json
