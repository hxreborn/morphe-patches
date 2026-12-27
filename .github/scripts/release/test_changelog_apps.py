#!/usr/bin/env python3
"""python3 .github/scripts/release/test_changelog_apps.py"""

import json
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest import mock

import changelog_apps

SCRIPTS = Path(__file__).resolve().parent
ROOT = SCRIPTS.parents[2]
COMMIT = "0123456789abcdef0123456789abcdef01234567"
LINK = f" ([0123456](https://github.com/example/patches/commit/{COMMIT})), closes [#1](https://github.com/example/patches/issues/1)"
PASS = ["Proton Pass", "Proton Pass (F-Droid)"]
VPN = ["Proton VPN", "Proton VPN (F-Droid)"]
PEPPER = ["Chollometro", "Pepper", "Pepper NL"]
PATCHES = [
    ("Add boosters", ["Candy Crush Saga", "Candy Crush Soda Saga"]),
    ("Chat wallpaper", ["DeepSeek", "DSeek"]),
    ("Fix login", ["RedReader", "RedReader Alpha"]),
    ("Floating navigation bar", PASS),
    ("Floating navigation bar", VPN),
    ("Floating navigation bar", PEPPER),
    ("GmsCore support", ["Jujo", "Storywise"]),
    ("Hide ads", ["imo", "imo HD"]),
    ("Hide sidebar entries", ["Proton Mail"]),
    ("Keep chats", ["DeepSeek"]),
    ("Unlock premium", ["Cxxdroid", "Pydroid 3"]),
    ("Unlock premium", ["USA VPN", "VPN India"]),
    ("Unlock premium", ["MovieBox"]),
    ("Unlock premium", ["MovieBox TV"]),
    ("Unlock premium", ["Spike Stats - Valorant Tracker"]),
    ("Unlock premium", ["ExifTool for photos"]),
    ("Unlock premium", ["Castle for TV"]),
    ("Material 3 switches", ["Proton Mail"]),
    ("Material 3 switches", ["Proton Lumo"]),
]
GROUPS = {"DEEPSEEK": ["DeepSeek", "DSeek"], "IIEC": ["Cxxdroid", "Pydroid 3"], "PEPPER": PEPPER,
          "PROTON": ["Proton Mail", *PASS, *VPN]}


def constant(name):
    return "".join(character if character.isalnum() else "_" for character in name).upper()


def compatibilities(target="1.0", retargeted=(), removed=()):
    names = sorted({name for _, names in PATCHES for name in names}.union(removed))
    apps = [f'    val {constant(name)} = Compatibility(\n        name = "{name}",\n'
            f'        targets = listOf(AppTarget(version = "{target if name in retargeted else "1.0"}")),\n    )\n'
            for name in names]
    groups = [f"    val {group}_APPS = arrayOf({', '.join(map(constant, members))})\n" for group, members in GROUPS.items()]
    return "object AppCompatibilities {\n" + "\n".join(apps + groups) + "}\n"


def named(entry, retargeted=(), removed=()):
    patches_list = {"patches": [{"name": name, "compatiblePackages": [{"name": app} for app in names]}
                                for name, names in PATCHES] + [{"name": "Change package name", "compatiblePackages": None}]}
    revisions = {f"{COMMIT}^:{changelog_apps.COMPATIBILITIES}": compatibilities(removed=removed),
                 f"{COMMIT}:{changelog_apps.COMPATIBILITIES}": compatibilities("2.0", retargeted)}
    apps = changelog_apps.Apps(patches_list, compatibilities())
    with mock.patch.object(changelog_apps, "git", lambda command, revision: revisions[revision]):
        notes, unnamed = changelog_apps.notes_with_apps(f"### Bug Fixes\n\n* {entry}{LINK}\n", apps)
    heading, _, line, end = notes.split("\n")
    assert (heading, end) == ("### Bug Fixes", "")
    return line.removeprefix("* ").removesuffix(LINK), unnamed


class ChangelogAppsTest(unittest.TestCase):

    def assert_named(self, entry, expected, retargeted=()):
        with self.subTest(entry=entry):
            self.assertEqual(named(entry, retargeted), (expected, []))

    def test_group_that_is_no_app_names_the_apps_with_the_patch(self):
        self.assert_named("**Proton - Floating navigation bar:** use pure black",
                          "**Proton Pass, Proton Pass (F-Droid), Proton VPN, Proton VPN (F-Droid):** "
                          "Floating navigation bar: use pure black")

    def test_group_names_an_app_of_its_name_only_for_a_patch_it_has(self):
        self.assert_named("**Proton - Material 3 switches:** dim", "**Proton Lumo, Proton Mail:** Material 3 switches: dim")
        self.assert_named("**Proton - Patches menu:** scroll",
                          "**Proton Mail, Proton Pass, Proton Pass (F-Droid), Proton VPN, Proton VPN (F-Droid):** "
                          "Patches menu: scroll")

    def test_app_with_several_builds_names_each_build(self):
        self.assert_named("**imo - Hide ads:** skip", "**imo, imo HD:** Hide ads: skip")
        self.assert_named("**DeepSeek - Chat wallpaper:** dim", "**DeepSeek, DSeek:** Chat wallpaper: dim")
        self.assert_named("**RedReader:** sign in", "**RedReader, RedReader Alpha:** sign in")
        self.assert_named("**Pepper - Patches menu:** scroll", "**Chollometro, Pepper, Pepper NL:** Patches menu: scroll")
        self.assert_named("**Proton VPN - Floating navigation bar:** blur",
                          "**Proton VPN, Proton VPN (F-Droid):** Floating navigation bar: blur")

    def test_only_the_changed_builds_are_named(self):
        self.assert_named("**imo:** add support for `2.0`", "**imo:** add support for `2.0`", ["imo"])
        self.assert_named("**imo:** add support for imo HD", "**imo HD:** add support for imo HD", ["imo HD"])
        self.assert_named("**imo - Hide ads:** hide in imo HD", "**imo HD:** Hide ads: hide in imo HD", ["imo HD"])
        self.assert_named("**DeepSeek:** add support for `2.0`", "**DeepSeek, DSeek:** add support for `2.0`",
                          ["DeepSeek", "DSeek"])
        self.assert_named("**DeepSeek:** add Keep chats patch", "**DeepSeek:** add Keep chats patch")
        self.assert_named("**DeepSeek - Keep chats:** retry", "**DeepSeek - Keep chats:** retry")

    def test_entry_about_one_app_stays_as_written(self):
        for scope in ("Candy Crush Soda Saga - Add boosters", "Candy Crush Saga", "Pydroid 3 - Unlock premium", "USA VPN",
                      "Jujo - GmsCore support", "MovieBox", "imo HD - Hide ads", "Pepper NL", "DSeek - Chat wallpaper",
                      "Proton Mail - Hide sidebar entries"):
            self.assert_named(f"**{scope}:** fix it", f"**{scope}:** fix it")

    def test_short_app_name_becomes_the_full_one(self):
        self.assert_named("**ExifTool - Unlock premium:** skip", "**ExifTool for photos:** Unlock premium: skip")
        self.assert_named("**ExifTool:** add support for `2.0`", "**ExifTool for photos:** add support for `2.0`")
        for scope in ("Spike Stats - Unlock premium", "Spike Stats - Valorant Tracker - Unlock premium"):
            self.assert_named(f"**{scope}:** skip", "**Spike Stats - Valorant Tracker:** Unlock premium: skip")

    def test_removed_app_is_not_taken_for_a_longer_name(self):
        entry = "**Castle:** remove patches"
        self.assertEqual(named(entry, removed=("Castle",)), (entry, [f"* {entry}"]))

    def test_entry_about_a_shared_patch_stays_as_written(self):
        for scope in ("Shared - Patches menu", "Shared - GmsCore support", "GmsCore support"):
            self.assert_named(f"**{scope}:** fix it", f"**{scope}:** fix it")

    def test_entry_without_a_known_app_or_patch_is_reported(self):
        for entry in ("**imo - Hide ad:** skip", "**Proton - Hide ads:** skip", "**Filmish:** skip", "**Shared:** skip",
                      "**Candy Crash Saga - Add boosters:** skip", "receive push notifications in six apps"):
            with self.subTest(entry=entry):
                self.assertEqual(named(entry), (entry, [f"* {entry}"]))

    def test_commit_check_accepts_apps_and_patches_newer_than_the_list(self):
        def git(*arguments):
            return subprocess.run(["git", "-c", "user.name=test", "-c", "user.email=test@example.com", *arguments],
                                  cwd=checkout, check=True, capture_output=True, text=True).stdout

        with tempfile.TemporaryDirectory() as folder:
            checkout = Path(folder)
            git("init", "--quiet")
            source = checkout / changelog_apps.COMPATIBILITIES
            source.parent.mkdir(parents=True)
            source.write_text(f'{compatibilities()}    val NEW = Compatibility(\n        name = "New app",\n        targets = null,\n    )\n',
                              encoding="utf-8")
            (source.parent / "Patches.kt").write_text('patch(name = "New patch")', encoding="utf-8")
            (checkout / "patches-list.json").write_text(json.dumps({"patches": [
                {"name": name, "compatiblePackages": [{"name": app} for app in names]} for name, names in PATCHES]}))
            git("add", ".")
            for subject in ("chore: start", "feat(imo - New patch): skip", "fix(imo - Hide ad): skip",
                            "feat(New app - Hide ads): skip",
                            "feat(ExifTool - New patch): skip", "ci: tidy"):
                git("commit", "--quiet", "--allow-empty", "--no-verify", "--no-gpg-sign", "-m", subject)
            check = subprocess.run(["python3", SCRIPTS / "changelog_apps.py", "HEAD~5..HEAD"], cwd=checkout,
                                   capture_output=True, text=True)
        self.assertEqual(check.returncode, 1, check.stderr)
        self.assertRegex(check.stdout, r"\AUNNAMED \w{7} fix\(imo - Hide ad\): skip\n\Z")

    def test_every_app_group_is_read_from_the_repository(self):
        source = (ROOT / changelog_apps.COMPATIBILITIES).read_text(encoding="utf-8")
        apps = changelog_apps.Apps(json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8")), source)
        self.assertEqual(len(apps.groups), source.count("_APPS = arrayOf("))
        self.assertLessEqual({"DeepSeek", "DSeek"}, apps.groups["DEEPSEEK"])


if __name__ == "__main__":
    unittest.main()
