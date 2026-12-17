#!/usr/bin/env bash
set -euo pipefail

version=$1
bundle=patches/build/libs/patches-$version.mpp
test -f "$bundle"
jq -e --arg version "$version" '.version == $version' patches-list.json >/dev/null
sed -i -E "s/^version[[:space:]]*=.*/version = $version/" gradle.properties
grep -Fxq "version = $version" gradle.properties
python3 .github/scripts/changelog_app_lines.py CHANGELOG.md patches-list.json "$bundle" ||
    echo "::warning::Changelog app lines not added, Morphe Manager may skip repatch offers"
if [[ -n ${MORPHE_SIGNING_KEY:-} || -f morphe-signing.pub ]]; then
    java -cp 'patches/build/bundleSigner/*' .github/scripts/SignReleaseBundle.java "$bundle" morphe-signing.pub
fi
python3 .github/scripts/generate_patches_readme.py "$GITHUB_REPOSITORY" "$GITHUB_REF_NAME" patches-list.json README.md PATCHES.md
python3 .github/scripts/generate_issue_forms.py patches-list.json
