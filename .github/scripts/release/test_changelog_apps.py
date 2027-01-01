#!/usr/bin/env python3
"""python3 .github/scripts/release/test_changelog_apps.py"""

import json
import os
import re
import subprocess
import tempfile
import unittest
from pathlib import Path

import changelog_apps

SCRIPTS = Path(__file__).resolve().parent
ROOT = SCRIPTS.parents[2]
SEVERAL, TARGETS, UNNAMED = "SEVERAL", "TARGETS", "UNNAMED"
SHARED = changelog_apps.SHARED

DEEPSEEK = "DeepSeek, DSeek"
IIEC = "Cxxdroid, Pydroid 3"
IMO = "imo, imo HD"
PASS = "Proton Pass, Proton Pass (F-Droid)"
PEPPER = "Chollometro, Pepper, Pepper NL, Preisjäger"
READERS = "RedReader, RedReader Alpha"
VPN = "Proton VPN, Proton VPN (F-Droid)"
PROTON = f"Proton Authenticator, Proton Mail, {PASS}, {VPN}"
GROUPS = {"DEEPSEEK": DEEPSEEK, "IIEC": IIEC, "PEPPER": PEPPER, "PROTON": PROTON, "REDREADER": READERS}
PATCHES = (
    ("AMOLED dark theme", "BitTorrent"), ("AMOLED dark theme", "µTorrent"),
    ("Add boosters", "Candy Crush Saga, Candy Crush Soda Saga"),
    ("Backup and restore", "Showly OSS"),
    ("Chat wallpaper", DEEPSEEK),
    ("Clone app", "Viber"),
    ("Custom accent color", "Proton Mail"), ("Custom accent color", PASS), ("Custom accent color", VPN),
    ("Fix login", READERS),
    ("Floating navigation bar", PASS), ("Floating navigation bar", VPN), ("Floating navigation bar", PEPPER),
    ("GmsCore support", "Jujo, Storywise"), ("GmsCore support", "VPN Super Unlimited Proxy"),
    ("Hide ads", IMO), ("Hide ads", "Joyn, Joyn Austria"), ("Hide ads", "QR & Barcode Scanner"),
    ("Hide sidebar entries", "Proton Mail"),
    ("Keep chats", "DeepSeek"),
    ("Lock app", "Proton Authenticator"),
    ("Material 3 switches", "Proton Mail"), ("Material 3 switches", "Proton Lumo"),
    ("Quiet mode", "Chollometro, Pepper NL"),
    ("Share over hotspot, no Wi-Fi needed", "LocalSend"),
    ("Summarize messages (BYOK)", "Outlook"),
    ("Unlock premium", IIEC), ("Unlock premium", "USA VPN, VPN India"),
    *(("Unlock premium", app) for app in (
        "APK Extractor & XAPK Installer", "Albo", "Apk Extractor", "Bluetooth Keyboard & Mouse", "Castle for TV",
        "ExifTool for photos", "Film(ish)", "Klassik Radio+", "Moon+ Reader", "MovieBox", "MovieBox TV",
        "Prayer Times and Qibla", "Reader and Notes", "Showly", "Siro: Data Usage Monitor",
        "Spike Stats - Valorant Tracker", "Walpy - Wallpapers", "Write It! - Learn Languages", "Yuka",
        "zFont 3 - Emoji & Font Changer")),
    ("Change package name", ""),
)
NEW_PATCH = """patch(name = "New patch (beta)") {
    compatibleWith(AppCompatibilities.IMO, AppCompatibilities.EXIFTOOL_FOR_PHOTOS)
}
"""

SCOPES = {
    "one app": (
        ("Viber", "Viber"), ("Viber - Clone app", "Viber"), ("Viber - Patches menu", "Viber"),
        ("Proton Mail - Hide sidebar entries", "Proton Mail"), ("Pydroid 3 - Unlock premium", "Pydroid 3"),
        ("BitTorrent - AMOLED dark theme", "BitTorrent"), ("USA VPN", "USA VPN"),
        ("Jujo - GmsCore support", "Jujo"), ("New app - Hide ads", "New app"),
    ),
    "app whose name starts like another": (
        ("MovieBox", "MovieBox"), ("MovieBox - Unlock premium", "MovieBox"), ("MovieBox TV", "MovieBox TV"),
        ("Showly - Unlock premium", "Showly"), ("Showly OSS - Backup and restore", "Showly OSS"),
        ("Castle for TV", "Castle for TV"), ("Candy Crush Saga", "Candy Crush Saga"),
        ("Candy Crush Soda Saga - Add boosters", "Candy Crush Soda Saga"), ("Apk Extractor", "Apk Extractor"),
    ),
    "signs in the name": (
        ("APK Extractor & XAPK Installer", "APK Extractor & XAPK Installer"),
        ("Bluetooth Keyboard & Mouse", "Bluetooth Keyboard & Mouse"),
        ("QR & Barcode Scanner - Hide ads", "QR & Barcode Scanner"), ("Klassik Radio+", "Klassik Radio+"),
        ("Moon+ Reader - Unlock premium", "Moon+ Reader"), ("Film(ish)", "Film(ish)"),
        ("Siro: Data Usage Monitor - Unlock premium", "Siro: Data Usage Monitor"),
        ("Write It! - Learn Languages", "Write It! - Learn Languages"),
        ("Walpy - Wallpapers - Unlock premium", "Walpy - Wallpapers"),
        ("zFont 3 - Emoji & Font Changer - Unlock premium", "zFont 3 - Emoji & Font Changer"),
        ("Prayer Times and Qibla", "Prayer Times and Qibla"), ("Reader and Notes - Unlock premium", "Reader and Notes"),
        ("Preisjäger", "Preisjäger"), ("µTorrent - AMOLED dark theme", "µTorrent"),
        ("LocalSend - Share over hotspot, no Wi-Fi needed", "LocalSend"),
    ),
    "short name or name without its parentheses": (
        ("ExifTool", "ExifTool for photos"), ("ExifTool - Unlock premium", "ExifTool for photos"),
        ("Spike Stats - Unlock premium", "Spike Stats - Valorant Tracker"),
        ("VPN Super - GmsCore support", "VPN Super Unlimited Proxy"), ("Filmish", "Film(ish)"),
        ("Outlook - Summarize messages BYOK", "Outlook"), ("Proton Pass F-Droid", "Proton Pass (F-Droid)"),
        ("Proton VPN F-Droid - Custom accent color", "Proton VPN (F-Droid)"),
        ("Proton Pass F-Droid and Mail - Custom accent color", "Proton Mail, Proton Pass (F-Droid)"),
        ("Proton Pass F-Droid and VPN F-Droid - Patches menu", "Proton Pass (F-Droid), Proton VPN (F-Droid)"),
    ),
    "app with several builds": (
        ("Proton Pass", PASS), ("Proton VPN - Floating navigation bar", VPN), ("Proton Pass - Patches menu", PASS),
        ("DeepSeek - Chat wallpaper", DEEPSEEK), ("DeepSeek - Patches menu", DEEPSEEK), ("RedReader", READERS),
        ("RedReader - Fix login", READERS), ("imo - Hide ads", IMO), ("Joyn - Hide ads", "Joyn, Joyn Austria"),
        ("DeepSeek - Keep chats", "DeepSeek"),
    ),
    "one build": (
        ("Proton VPN (F-Droid)", "Proton VPN (F-Droid)"), ("DSeek - Chat wallpaper", "DSeek"),
        ("RedReader Alpha", "RedReader Alpha"), ("imo HD - Hide ads", "imo HD"), ("Joyn Austria", "Joyn Austria"),
        ("Pepper NL", "Pepper NL"),
    ),
    "whole family": (
        ("Pepper", PEPPER), ("Pepper - Floating navigation bar", PEPPER), ("Pepper - Patches menu", PEPPER),
        ("Pepper apps - Floating navigation bar", PEPPER), ("Pepper - Quiet mode", "Chollometro, Pepper NL"),
        ("Proton apps", f"Proton Lumo, {PROTON}"), ("Proton apps - Patches menu", PROTON),
        ("Proton apps - Floating navigation bar", f"{PASS}, {VPN}"),
        ("Proton apps - Material 3 switches", "Proton Lumo, Proton Mail"),
        ("Proton - Hide sidebar entries", "Proton Mail"),
    ),
    "listed apps": (
        ("Proton Pass and VPN", f"{PASS}, {VPN}"), ("Proton Pass and VPN - Floating navigation bar", f"{PASS}, {VPN}"),
        ("Proton Mail and Authenticator", "Proton Authenticator, Proton Mail"),
        ("Proton Mail and VPN - Custom accent color", f"Proton Mail, {VPN}"),
        ("Proton Mail and Pass and VPN - Custom accent color", f"Proton Mail, {PASS}, {VPN}"),
        ("Proton Mail and Proton Lumo - Material 3 switches", "Proton Lumo, Proton Mail"),
        ("Pepper NL and Chollometro", "Chollometro, Pepper NL"), ("Yuka and Albo", "Albo, Yuka"),
        ("imo HD and MovieBox", "imo HD, MovieBox"), ("Viber and Yuka - Patches menu", "Viber, Yuka"),
        ("Candy Crush Saga and Candy Crush Soda Saga", "Candy Crush Saga, Candy Crush Soda Saga"),
        ("MovieBox and MovieBox TV", "MovieBox, MovieBox TV"), ("DeepSeek and Viber", f"{DEEPSEEK}, Viber"),
        ("Viber and Viber", "Viber"),
    ),
    "every app with the patch": (
        ("Shared - Patches menu", SHARED), ("Shared - GmsCore support", SHARED), ("GmsCore support", SHARED),
        ("Shared - Unlock premium", SHARED), ("Change package name", SHARED), ("Patches menu", SHARED),
    ),
    "patch of one app or family without its name": (
        ("Clone app", UNNAMED), ("Shared - Clone app", UNNAMED), ("Chat wallpaper", UNNAMED), ("Quiet mode", UNNAMED),
        ("Shared - GmsCore support and Unlock premium", UNNAMED),
    ),
    "letter case, spaces and dashes": (
        ("viber - Clone app", UNNAMED), ("VIBER", UNNAMED), ("Viber - clone app", UNNAMED), ("proton vpn", UNNAMED),
        ("Viber  - Clone app", UNNAMED), ("Viber - Clone  app", UNNAMED), ("Proton  Pass and VPN", UNNAMED),
        ("Viber ", UNNAMED), ("Viber- Clone app", UNNAMED), ("Viber – Clone app", UNNAMED), ("pepper - Quiet mode", SEVERAL),
    ),
    "family that does not say which apps": (
        ("Proton", SEVERAL), ("Proton - Custom accent color", SEVERAL), ("Proton - Material 3 switches", SEVERAL),
        ("Proton - Patches menu", SEVERAL), ("Proton - Old name", SEVERAL), ("IIEC - Unlock premium", SEVERAL),
    ),
    "listed app without the patch": (
        ("Proton Pass and Mail - Floating navigation bar", UNNAMED), ("Viber and Yuka - Clone app", UNNAMED),
        ("Proton Mail - Floating navigation bar", UNNAMED), ("Proton VPN F-Droid - Quiet mode", UNNAMED),
        ("MovieBox - New patch beta", UNNAMED),
    ),
    "unknown app or patch": (
        ("Vibre - Clone app", UNNAMED), ("Viber - Clone aap", UNNAMED), ("Pepper - Old name", UNNAMED),
        ("Youtube", UNNAMED), ("Candy Crush", UNNAMED), ("Candy Crush - Add boosters", UNNAMED), ("King", UNNAMED),
        ("Proton Pass and VNP", UNNAMED), ("Pepper apps and Viber", UNNAMED), ("Proton and Viber", UNNAMED),
        ("MovieBox and Proton - Unlock premium", UNNAMED), ("Shared", UNNAMED),
        ("Torrent menus - Patches menu", UNNAMED), ("Viber [beta] - Clone app", UNNAMED),
        ("[GLOBAL] Viber - Clone app", UNNAMED),
    ),
    "commas between apps": (
        ("BitTorrent, µTorrent, Viber", UNNAMED), ("Proton VPN, Proton Pass", UNNAMED),
        ("Proton Mail, Pass and VPN - Custom accent color", UNNAMED),
    ),
}
CHANGES = {
    "targets of some builds": (
        ("bump(Viber): add support for `2.0`", "Viber", "Viber"),
        ("bump(Viber): add support for `2.1` and `2.2`", "Viber", "Viber"),
        ("bump(Viber): add experimental support for `2.3`", "Viber", "Viber"),
        ("bump(ExifTool): add support for `2.0`", "ExifTool for photos", "ExifTool for photos"),
        ("bump(Proton VPN): add support for `2.0`", "Proton VPN", "Proton VPN"),
        ("bump(Proton VPN): add support for `2.1`", VPN, VPN),
        ("bump(Proton Pass): add support for the F-Droid build of `2.0`", "Proton Pass (F-Droid)", "Proton Pass (F-Droid)"),
        ("bump(Proton Pass and VPN): add support for `3.0`", f"Proton Pass, {VPN}", f"Proton Pass, {VPN}"),
        ("fix(Proton Pass): remove `1.0` app target", "Proton Pass", "Proton Pass"),
        ("bump(Pepper): add support for `2.0`", "Pepper", "Pepper"),
        ("bump(Pepper): add support for `2.0`", "Pepper NL", "Pepper NL"),
        ("bump(DeepSeek): add support for `2.0`", DEEPSEEK, DEEPSEEK),
        ("bump(DeepSeek): add support for `2.1`", "DSeek", "DSeek"),
        ("bump(RedReader): add support for `2.0`", "RedReader Alpha", "RedReader Alpha"),
        ("bump(imo): add support for `2.0`", "imo HD", "imo HD"),
        ("bump(Joyn): add support for `2.0`", "Joyn", "Joyn"),
        ("fix(Pepper): require Android 9", "Pepper NL", "Pepper NL"),
    ),
    "targets and code in one commit": (
        ("fix(Pepper - Floating navigation bar): dim cards", "Pepper NL", TARGETS),
        ("fix(Pepper): dim cards", "Pepper NL, Cards.kt", TARGETS),
        ("fix(Proton Pass and VPN - Floating navigation bar): blur", "Proton Pass (F-Droid)", TARGETS),
        ("bump(Pepper): add support for `3.0`", "Pepper NL, Fingerprints.kt", "Pepper NL"),
        ("fix(Pepper apps - Floating navigation bar): dim cards", "Pepper NL", PEPPER),
        ("fix(Pepper NL - Floating navigation bar): dim cards", "Pepper NL", "Pepper NL"),
    ),
    "added and removed patches": (
        ("feat(Viber): add Clone app patch", "", "Viber"), ("feat(Viber): add `Clone app` patch", "", "Viber"),
        ("feat(DeepSeek): add Keep chats patch", "", "DeepSeek"),
        ("feat(Pepper): add Quiet mode patch", "", "Chollometro, Pepper NL"),
        ("feat(Proton): add Hide sidebar entries patch", "", "Proton Mail"),
        ("feat(Proton): add Custom accent color patch", "", SEVERAL),
        ("feat(imo): add New patch beta patch", "", IMO), ("feat(New app): add New patch (beta) patch", "", "New app"),
        ("feat(Viber): add Clone aap patch", "", UNNAMED), ("feat(Pepper): add Quite mode patch", "", UNNAMED),
        ("fix(Viber): remove Old name patch", "", "Viber"),
    ),
    "type and scope": (
        ("feat(Viber - Clone app)!: use new package name", "", "Viber"),
        ("feat(Proton Pass and VPN - Floating navigation bar)!: drop old style", "", f"{PASS}, {VPN}"),
        ("perf(Viber - Clone app): start faster", "", "Viber"), ("fix: keep Viber calls alive", "", UNNAMED),
        ("fix: receive push notifications in six apps", "", UNNAMED),
        ("feat: update to Patcher", "", UNNAMED), ("feat: update to Patcher 2.9.1 in Viber", "", UNNAMED),
        ("feat(Vibre): update to Patcher 2.9.1", "", UNNAMED),
        ("fix(Viber): share links with Yuka", "", "Viber"),
    ),
}
RELEASES = {
    "no commit": ((), ()),
    "only build and ci commits": (("build(Needs bump): rebuild for Patcher 2.9.1", "ci: tidy", "chore: sort"), ()),
    "two changes to one app": (
        ("fix(Viber - Clone app): keep icon", "fix(Viber - Clone app): keep badge", "feat(Viber): add Clone app patch"),
        ("**Viber - Clone app:** keep badge", "**Viber - Clone app:** keep icon", "**Viber:** add Clone app patch")),
    "revert before the release": (
        ("fix(Viber - Clone app): keep icon", "fix(Yuka): open scanner",
         'Revert "fix(Viber - Clone app): keep icon"\n\nThis reverts commit {0}.'),
        ("**Yuka:** open scanner",)),
    "merge commit": (
        ("fix(Yuka): open scanner", "Merge branch 'topic'\n\nfix(Viber - Clone app): keep icon"),
        ("**Yuka:** open scanner",)),
    "breaking change": (
        ("feat(Proton Mail and VPN - Custom accent color): tint buttons\n\nBREAKING CHANGE: pick the color again",),
        (f"**Proton Mail, {VPN}:** Custom accent color: pick the color again",
         f"**Proton Mail, {VPN}:** Custom accent color: tint buttons")),
}
LINES = (
    ("Viber - Clone app", "**Viber - Clone app:** dim"),
    ("ExifTool - Unlock premium", "**ExifTool for photos:** Unlock premium: dim"),
    ("Outlook - Summarize messages BYOK", "**Outlook - Summarize messages (BYOK):** dim"),
    ("GmsCore support", "**Shared - GmsCore support:** dim"),
    ("Pepper", "**Chollometro, Pepper, Pepper NL, Preisjäger:** dim"),
    ("Pepper - Quiet mode", "**Chollometro, Pepper NL:** Quiet mode: dim"),
)
UNCLEAR_LINES = (
    ("Proton - Material 3 switches", "**Proton Lumo, Proton Mail:** Material 3 switches: dim"),
    ("Viber - Clone aap", "**Viber - Clone aap:** dim"),
)
MESSAGES = {
    "Proton - Custom accent color": r"SEVERAL \w{7} .+\n  This names Proton Mail, Proton Pass, Proton VPN\. Write only the "
                                    r"changed apps, as in Proton Mail and Pass, or Proton apps for all of them\.",
    "Viber - Clone aap": r"UNNAMED \w{7} .+\n  The changelog cannot tell which app this changed\. .+",
}


def constant(name):
    return "".join(character if character.isalnum() else "_" for character in name).upper()


def patches_list(patches=PATCHES):
    return {"patches": [{"name": name, "compatiblePackages": [{"name": app} for app in apps.split(", ")] if apps else None}
                        for name, apps in patches]}


class Checkout:

    def __init__(self, folder):
        self.folder = folder
        self.sources = folder / changelog_apps.SOURCES
        self.versions = {app: 1 for _, apps in PATCHES if apps for app in apps.split(", ")} | {"New app": 1}
        subprocess.run(["git", "init", "--quiet", "--initial-branch=dev", folder], check=True)
        (folder / changelog_apps.COMPATIBILITIES).parent.mkdir(parents=True)
        self.write("NewPatch.kt", NEW_PATCH)
        self.write("Push.kt", 'fun push(app: Compatibility) = patch(name = "New push") { compatibleWith(app) }')
        self.write("app/NewPushPatch.kt", "val newPushPatch = push(AppCompatibilities.IMO)")
        (folder / "patches-list.json").write_text(json.dumps(patches_list()), encoding="utf-8")
        self.start = self.commit("chore: start")

    def git(self, *arguments, **options):
        return subprocess.run(["git", "-c", "user.name=test", "-c", "user.email=test@example.com", *arguments],
                              cwd=self.folder, capture_output=True, text=True,
                              env={**os.environ, "GIT_CONFIG_GLOBAL": os.devnull}, **options)

    def write(self, file, text):
        (self.sources / file).write_text(text, encoding="utf-8")

    def commit(self, message, changed=""):
        for name in filter(None, changed.split(", ")):
            if name.endswith(".kt"):
                self.write(name, message)
            else:
                self.versions[name] += 1
        apps = [f'    val {constant(name)} = Compatibility(\n        name = "{name}",\n'
                f'        targets = listOf(AppTarget(version = "{version}")),\n    )\n' for name, version in self.versions.items()]
        groups = [f"    val {group}_APPS = arrayOf({', '.join(map(constant, apps.split(', ')))})\n" for group, apps in GROUPS.items()]
        (self.folder / changelog_apps.COMPATIBILITIES).write_text("\n".join(apps + groups), encoding="utf-8")
        self.git("add", ".", check=True)
        self.git("commit", "--quiet", "--allow-empty", "--no-verify", "-m", message, check=True)
        return self.git("rev-parse", "HEAD", check=True).stdout.strip()


class ChangelogAppsTest(unittest.TestCase):

    @classmethod
    def setUpClass(cls):
        cls.addClassCleanup(os.chdir, Path.cwd())

    def setUp(self):
        self.checkout = Checkout(Path(self.enterContext(tempfile.TemporaryDirectory()), "checkout"))
        os.chdir(self.checkout.folder)

    def note(self, commit, subject, patches=PATCHES):
        entry = changelog_apps.SUBJECT.match(subject)
        scope = f"**{entry['scope']}:** " if entry["scope"] else ""
        link = f" ([{commit[:7]}](https://github.com/example/patches/commit/{commit})), closes [#1](https://example.com/1)"
        source = Path(changelog_apps.COMPATIBILITIES).read_text(encoding="utf-8")
        apps = changelog_apps.Apps(patches_list(patches), source)
        notes, unclear = changelog_apps.notes_with_apps(f"### Bug Fixes\n\n* {scope}{entry['text']}{link}\n", apps)
        heading, _, line, end = notes.split("\n")
        self.assertEqual((heading, end, line[-len(link):]), ("### Bug Fixes", "", link))
        return line.removeprefix("* ").removesuffix(link), unclear

    def apps_in_note(self, commit, subject):
        scope = self.note(commit, subject)[0].partition(":** ")[0].removeprefix("**")
        return scope if ", " in scope and " - " not in scope else changelog_apps.apps_at("HEAD").split(scope)[0]

    def refused(self):
        found = changelog_apps.unclear_commits([f"{self.checkout.start}..HEAD"])
        return {commit: kind for kind, commit, *_ in (message.split(" ", 2) for message in found)}

    def assert_named(self, kinds):
        commits = [(kind, subject, expected, self.checkout.commit(subject, changed))
                   for kind, cases in kinds.items() for subject, changed, expected in cases]
        refused = self.refused()
        for kind, subject, expected, commit in commits:
            with self.subTest(kind=kind, subject=subject):
                named = refused.get(commit[:7]) or self.apps_in_note(commit, subject)
                self.assertEqual(sorted(named.split(", ")), sorted(expected.split(", ")))

    def test_scope_names_exactly_its_apps_or_is_refused(self):
        self.assert_named({kind: [(f"fix({scope}): dim", "", expected) for scope, expected in cases]
                           for kind, cases in SCOPES.items()})

    def test_commit_names_exactly_the_apps_it_changed_or_is_refused(self):
        self.assert_named(CHANGES)

    def test_line_keeps_a_clear_scope_and_moves_the_patch_behind_other_names(self):
        commit = self.checkout.commit("ci: tidy")
        for scope, line in LINES:
            with self.subTest(scope=scope):
                self.assertEqual(self.note(commit, f"fix({scope}): dim"), (line, []))
        for scope, line in UNCLEAR_LINES:
            with self.subTest(scope=scope):
                self.assertEqual(self.note(commit, f"fix({scope}): dim"), (line, [f"* **{scope}:** dim"]))

    def test_patcher_update_needs_no_app(self):
        commit = self.checkout.commit("feat: update to Patcher 2.9.1")
        self.assertEqual(self.refused(), {})
        self.assertEqual(self.note(commit, "feat: update to Patcher 2.9.1"), ("update to Patcher 2.9.1", []))

    def test_refusal_says_what_to_write(self):
        for scope in MESSAGES:
            self.checkout.commit(f"fix({scope}): dim")
        self.checkout.commit("feat(Pepper): add Quite mode patch")
        self.checkout.commit("fix(Pepper - Floating navigation bar): dim", "Chollometro, Pepper, Pepper NL")
        check = subprocess.run(["python3", SCRIPTS / "changelog_apps.py", f"{self.checkout.start}..HEAD"],
                               capture_output=True, text=True)
        self.assertEqual(check.returncode, 1, check.stderr)
        self.assertRegex(check.stdout, "\n".join((
            r"\ATARGETS \w{7} .+\n  This leaves out Preisjäger, whose app targets did not change\. Write Pepper apps if .+",
            r"UNNAMED \w{7} .+\n  No patch is named Quite mode\. Write its name as in the sources\.",
            *reversed(MESSAGES.values()))) + r"\n\Z")

    def test_app_or_patch_newer_than_the_published_list_is_accepted(self):
        for scope in ("imo - New patch beta", "imo - New push", "ExifTool - New patch beta", "New app", "New app - Hide ads"):
            self.checkout.commit(f"fix({scope}): dim")
        self.assertEqual(self.refused(), {})

    def test_name_from_before_a_rename_move_or_removal_reaches_no_other_app(self):
        versions = self.checkout.versions
        versions["Castle"] = 1
        self.checkout.commit("feat(Castle): support app")
        before = self.checkout.commit("fix(Castle): stop crash")
        del versions["Castle"], versions["Yuka"]
        versions["Yuka Scanner"] = 1
        self.checkout.commit("chore: rename Yuka and remove Castle")
        changed = {("Unlock premium", "Yuka"): ("Unlock premium", "Yuka Scanner"), ("Clone app", "Viber"): ("Clone app", "Albo")}
        patches = [changed.get(patch, patch) for patch in PATCHES] + [("Fix calls", "Viber")]
        for scope, clear in (("Castle", False), ("Yuka", False), ("Yuka - Unlock premium", False), ("Viber - Clone app", False),
                             ("Yuka Scanner - Unlock premium", True), ("Albo - Clone app", True), ("Viber - Fix calls", True)):
            with self.subTest(scope=scope):
                line = f"**{scope}:** dim"
                self.assertEqual(self.note(before, f"fix({scope}): dim", patches), (line, [] if clear else [f"* {line}"]))

    def test_release_lists_each_shipped_change_once(self):
        releases = []
        for messages, _ in RELEASES.values():
            hashes = []
            for message in messages:
                hashes.append(self.checkout.commit(message.format(*hashes)))
            releases.append([{"hash": commit, "message": message.format(*hashes), "committerDate": "2026-12-27"}
                             for commit, message in reversed(list(zip(hashes, messages)))])
        Path(".github").symlink_to(ROOT / ".github")
        script = """import { readFileSync } from 'node:fs'
import { generateNotes } from './.github/scripts/release/release_notes.mjs'
const { cwd, releases } = JSON.parse(readFileSync(0, 'utf8'))
const plugins = JSON.parse(readFileSync('.releaserc', 'utf8')).plugins
const [, config] = plugins.find(entry => entry[0] === './.github/scripts/release/release_notes.mjs')
const notes = []
for (const commits of releases) notes.push(await generateNotes(config, {
  commits, cwd, env: process.env, stderr: process.stderr, logger: { log() {} },
  options: { repositoryUrl: 'https://github.com/example/patches' },
  lastRelease: { gitTag: 'v1.0.0' }, nextRelease: { gitTag: 'v1.1.0', version: '1.1.0' },
}))
process.stdout.write(JSON.stringify(notes))"""
        result = subprocess.run(["node", "--input-type=module", "-e", script], cwd=ROOT, capture_output=True, text=True, check=True,
                                input=json.dumps({"cwd": str(self.checkout.folder), "releases": releases}))
        self.assertEqual(result.stderr, "")
        for (kind, (_, expected)), notes in zip(RELEASES.items(), json.loads(result.stdout)):
            with self.subTest(kind=kind):
                lines = [re.sub(r" \(\[[0-9a-f]{7}\].*", "", line[2:]) for line in notes.splitlines() if line.startswith("* ")]
                self.assertEqual(sorted(lines), sorted(expected))

    def test_push_with_an_unclear_commit_is_refused_until_it_is_published(self):
        git, commit = self.checkout.git, self.checkout.commit
        remote = self.checkout.folder.with_name("remote")
        subprocess.run(["git", "init", "--quiet", "--bare", remote], check=True)
        git("remote", "add", "origin", remote)
        git("push", "--quiet", "origin", "dev", "dev:main", check=True)
        git("config", "core.hooksPath", ROOT / ".githooks")
        commit("fix(Proton Mail - Custom accent color): tint")
        accepted = git("push", "origin", "dev")
        commit("fix(Proton - Custom accent color): tint")
        commit("fix(imo - Hide ad): skip")
        refused = git("push", "origin", "dev")
        other_branch = git("push", "origin", "dev:refs/heads/topic")
        published = git("push", "--no-verify", "origin", "dev")
        git("checkout", "--quiet", "-b", "main", "origin/main")
        git("merge", "--quiet", "--no-ff", "-m", "Merge dev", "dev")
        merged = git("push", "origin", "main")
        for push in (accepted, other_branch, published, merged):
            self.assertEqual(push.returncode, 0, push.stderr)
        self.assertEqual(refused.returncode, 1)
        self.assertRegex(refused.stderr, r"(?s)UNNAMED \w{7} fix\(imo - Hide ad\).+SEVERAL \w{7} fix\(Proton - .+refused")

    def test_every_app_group_is_read_from_the_repository(self):
        source = (ROOT / changelog_apps.COMPATIBILITIES).read_text(encoding="utf-8")
        apps = changelog_apps.Apps(json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8")), source)
        self.assertEqual(len(apps.groups), source.count("_APPS = arrayOf("))
        self.assertLessEqual({"DeepSeek", "DSeek"}, apps.groups["DEEPSEEK"])


if __name__ == "__main__":
    unittest.main()
