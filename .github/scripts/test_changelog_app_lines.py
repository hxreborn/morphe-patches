#!/usr/bin/env python3
"""python3 .github/scripts/test_changelog_app_lines.py"""

import contextlib
import io
import subprocess
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from changelog_app_lines import ChangelogGroups, add_app_lines, add_unscoped_app_lines

PATCHES_LIST = {"patches": [
    {"name": "Floating navigation bar", "compatiblePackages": [
        {"name": "Pepper", "packageName": "com.pepperdeals"},
        {"name": "AliExpress", "packageName": "com.alibaba.aliexpresshd"},
    ]},
    {"name": "Hide ads", "compatiblePackages": [{"name": "Outlook", "packageName": "com.microsoft.office.outlook"}]},
    {"name": "Remove ads", "compatiblePackages": [
        {"name": "Pepper", "packageName": "com.pepperdeals"},
        {"name": "Mydealz", "packageName": "com.mydealz"},
    ]},
    {"name": "Exact times", "compatiblePackages": [
        {"name": "Pepper", "packageName": "com.pepperdeals"},
        {"name": "Mydealz", "packageName": "com.mydealz"},
        {"name": "Dealabs", "packageName": "com.dealabs.apps.android"},
    ]},
    {"name": "AMOLED dark theme", "compatiblePackages": [
        {"name": "Proton Mail", "packageName": "ch.protonmail.android"},
        {"name": "Proton Pass", "packageName": "proton.android.pass"},
    ]},
    {"name": "Skip autofill confirmation", "compatiblePackages": [
        {"name": "Proton Pass", "packageName": "proton.android.pass"},
        {"name": "Proton Pass (F-Droid)", "packageName": "proton.android.pass.fdroid"},
    ]},
    {"name": "GmsCore support", "compatiblePackages": [
        {"name": "Outlook", "packageName": "com.microsoft.office.outlook"},
        {"name": "VPN Super Unlimited Proxy", "packageName": "com.free.vpn"},
    ]},
    {"name": "Universal", "compatiblePackages": None},
]}
CHANGELOG_SCOPES = "\n".join([
    "scope\tPatches menu\tcom.pepperdeals",
    "scope\tPatches menu\tcom.microsoft.office.outlook",
    "scope\tPatches menu\tcom.unlisted.app",
    "family\tPepper\tcom.pepperdeals",
    "family\tPepper\tcom.mydealz",
    "family\tPepper\tcom.dealabs.apps.android",
    "family\tProton\tch.protonmail.android",
    "family\tProton\tproton.android.pass",
    "family\tProton Pass\tproton.android.pass.fdroid",
    "family\tVPN Super\tcom.free.vpn",
])
GROUPS = ChangelogGroups(PATCHES_LIST, CHANGELOG_SCOPES)

FEATURE = "* **Shared - Patches menu:** slide between pages ([b57e38e](https://x/commit/b57e38e))"
SECOND_FEATURE = "* **Shared - Patches menu:** show scrollbar ([a260bb8](https://x/commit/a260bb8))"
BAR_FIX = "* **Shared - Floating navigation bar:** keep badges ([ad83aee](https://x/commit/ad83aee))"
APP_FIX = "* **Outlook - Hide ads:** hide banners ([1234567](https://x/commit/1234567))"
PEPPER_FIX = "* **Pepper - Remove ads:** hide banners ([2345678](https://x/commit/2345678))"
PEPPER_FEATURE = "* **Pepper - Exact times:** show seconds ([3456789](https://x/commit/3456789))"
PROTON_FIX = "* **Proton - AMOLED dark theme:** use black dialogs ([4567890](https://x/commit/4567890))"
PROTON_FIX_FOR_APPS = PROTON_FIX.replace("**Proton", "**Proton Mail / Proton Pass, Proton")
OLD_SHARED = "* **Shared - Patches menu:** older change ([7654321](https://x/commit/7654321))"
CHANGELOG = "\n".join([
    "## [1.108.0](https://x/compare/v1.107.0...v1.108.0) (2026-12-18)",
    "",
    "### Bug Fixes",
    "",
    APP_FIX,
    PEPPER_FIX,
    PEPPER_FEATURE,
    PROTON_FIX,
    BAR_FIX,
    "",
    "### New Features",
    "",
    FEATURE,
    SECOND_FEATURE,
    "",
    "## [1.107.0](https://x/compare/v1.106.0...v1.107.0) (2026-12-17)",
    "",
    "### New Features",
    "",
    OLD_SHARED,
    "",
])

PUSH_COMMIT = "a" * 40
LIBRARY_COMMIT = "b" * 40
MISSING_COMMIT = "c" * 40
PUSH_FIX = f"* receive push notifications ([aaaaaaa](https://x/commit/{PUSH_COMMIT})), closes [#1](https://x/issues/1)"
LIBRARY_UPDATE = f"* update to Patcher 2.9.1 ([bbbbbbb](https://x/commit/{LIBRARY_COMMIT}))"
MISSING_FIX = f"* fix a gone commit ([ccccccc](https://x/commit/{MISSING_COMMIT}))"
COMMIT_PACKAGES = {
    PUSH_COMMIT: ({"com.microsoft.office.outlook", "com.pepperdeals", "com.removed.app"}, True),
    LIBRARY_COMMIT: (set(), False),
}
MENU_APPS = "  * Outlook and Pepper"
PEPPER_APPS = "  * Dealabs and Mydealz"


class ChangelogAppLinesTest(unittest.TestCase):

    def test_each_group_lists_its_apps_once_per_section(self):
        annotated, unmatched_scopes = add_app_lines(CHANGELOG, GROUPS)
        self.assertEqual(annotated.split("\n")[4:17], [
            APP_FIX,
            PEPPER_FIX,
            PEPPER_FEATURE,
            PEPPER_APPS,
            PROTON_FIX_FOR_APPS,
            BAR_FIX,
            "",
            "### New Features",
            "",
            FEATURE,
            SECOND_FEATURE,
            MENU_APPS,
            "",
        ])
        self.assertEqual(unmatched_scopes, [])

    def test_family_line_names_only_apps_carrying_the_patch(self):
        changelog = f"## [1.0.0](https://x) (2026-12-18)\n\n{PEPPER_FIX}"
        annotated, _ = add_app_lines(changelog, GROUPS)
        self.assertTrue(annotated.endswith(f"{PEPPER_FIX}\n  * Mydealz"))

    def test_family_scope_without_a_patch_is_reported_without_a_line(self):
        changelog = "## [1.0.0](https://x) (2026-12-18)\n\n* **Pepper - Card layout:** fix ([1234567](https://x))"
        annotated, unmatched_scopes = add_app_lines(changelog, GROUPS)
        self.assertEqual(annotated, changelog)
        self.assertEqual(unmatched_scopes, ["Pepper - Card layout"])

    def test_bare_family_entry_names_the_whole_family(self):
        changelog = "## [1.0.0](https://x) (2026-12-18)\n\n* **Pepper:** add regional apps ([1234567](https://x))"
        annotated, unmatched_scopes = add_app_lines(changelog, GROUPS)
        self.assertTrue(annotated.endswith(f"\n{PEPPER_APPS}"))
        self.assertEqual(unmatched_scopes, [])

    def test_older_releases_stay_unchanged(self):
        annotated, _ = add_app_lines(CHANGELOG, GROUPS)
        self.assertEqual(annotated.split("\n## [1.107.0]")[1], CHANGELOG.split("\n## [1.107.0]")[1])

    def test_running_twice_changes_nothing(self):
        once, _ = add_app_lines(CHANGELOG, GROUPS)
        twice, _ = add_app_lines(once, GROUPS)
        self.assertEqual(twice, once)

    def test_unknown_scope_is_reported_without_a_line(self):
        changelog = ("## [1.108.0](https://x) (2026-12-18)\n\n"
                     "* **Shared - Card layout:** fix ([1234567](https://x))\n")
        annotated, unmatched_scopes = add_app_lines(changelog, GROUPS)
        self.assertEqual(annotated, changelog)
        self.assertEqual(unmatched_scopes, ["Shared - Card layout"])

    def annotated_entry(self, entry):
        annotated, unmatched_scopes = add_app_lines(f"## [1.0.0](https://x) (2026-12-18)\n\n{entry}", GROUPS)
        self.assertEqual(unmatched_scopes, [])
        return annotated.split("\n", 2)[2]

    def test_family_named_after_no_app_carries_its_apps_in_the_scope(self):
        self.assertEqual(self.annotated_entry(PROTON_FIX), PROTON_FIX_FOR_APPS)

    def test_bare_family_named_after_no_app_carries_the_whole_family_in_the_scope(self):
        self.assertEqual(self.annotated_entry("* **Proton:** fix menu ([1234567](https://x))"),
                         "* **Proton Mail / Proton Pass, Proton:** fix menu ([1234567](https://x))")

    def test_family_with_one_app_is_replaced_by_its_name(self):
        self.assertEqual(self.annotated_entry("* **VPN Super - GmsCore support:** sign in ([1234567](https://x))"),
                         "* **VPN Super Unlimited Proxy - GmsCore support:** sign in ([1234567](https://x))")

    def test_family_scope_without_a_patch_keeps_its_scope(self):
        changelog = "## [1.0.0](https://x) (2026-12-18)\n\n* **Proton - Card layout:** fix ([1234567](https://x))"
        annotated, unmatched_scopes = add_app_lines(changelog, GROUPS)
        self.assertEqual(annotated, changelog)
        self.assertEqual(unmatched_scopes, ["Proton - Card layout"])

    def test_app_entry_names_the_variant_build_carrying_the_patch(self):
        entry = "* **Proton Pass - Skip autofill confirmation:** fix ([1234567](https://x))"
        self.assertEqual(self.annotated_entry(entry), f"{entry}\n  * Proton Pass (F-Droid)")

    def test_app_entry_for_a_patch_missing_in_the_variant_build_stays_unchanged(self):
        entry = "* **Proton Pass - AMOLED dark theme:** fix ([1234567](https://x))"
        self.assertEqual(self.annotated_entry(entry), entry)

    def test_shared_patch_is_left_to_manager(self):
        changelog = f"## [1.0.0](https://x) (2026-12-18)\n\n{BAR_FIX}"
        annotated, unmatched_scopes = add_app_lines(changelog, GROUPS)
        self.assertEqual(annotated, changelog)
        self.assertEqual(unmatched_scopes, [])

    def test_malformed_scope_row_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "row 1"):
            ChangelogGroups(PATCHES_LIST, "alias\tVPN Super\tcom.vpn")

    def test_scope_of_an_app_outside_any_family_is_left_alone(self):
        changelog = f"## [1.0.0](https://x) (2026-12-18)\n\n{APP_FIX}"
        annotated, _ = add_app_lines(changelog, GROUPS)
        self.assertEqual(annotated, changelog)

    def test_other_sub_bullet_keeps_the_apps_line(self):
        changelog = ("## [1.0.0](https://x) (2026-12-18)\n\n"
                     f"{FEATURE}\n  * note")
        annotated, _ = add_app_lines(changelog, GROUPS)
        self.assertIn(f"\n{MENU_APPS}\n  * note", annotated)


class UnscopedAppLinesTest(unittest.TestCase):

    def annotate(self, *entries, packages=COMMIT_PACKAGES):
        def packages_of_commit(commit):
            if commit == MISSING_COMMIT:
                raise subprocess.CalledProcessError(128, "git")
            return packages[commit]

        changelog = "\n".join(["## [1.1.0](https://x) (2026-12-18)", "", *entries])
        with contextlib.redirect_stderr(io.StringIO()):
            annotated, unmatched_entries = add_unscoped_app_lines(changelog, GROUPS, packages_of_commit)
        return annotated.split("\n")[2:], unmatched_entries

    def test_entry_names_the_apps_of_its_commit(self):
        self.assertEqual(self.annotate(PUSH_FIX), ([PUSH_FIX, MENU_APPS], []))

    def test_library_update_beside_a_fix_is_reported_without_a_line(self):
        self.assertEqual(self.annotate(PUSH_FIX, LIBRARY_UPDATE),
                         ([PUSH_FIX, MENU_APPS, LIBRARY_UPDATE], ["update to Patcher 2.9.1"]))

    def test_missing_commit_is_reported_without_a_line(self):
        self.assertEqual(self.annotate(MISSING_FIX, PUSH_FIX),
                         ([MISSING_FIX, PUSH_FIX, MENU_APPS], ["fix a gone commit"]))

    def test_incomplete_commit_is_reported_with_its_line(self):
        packages = {PUSH_COMMIT: ({"com.pepperdeals"}, False)}
        self.assertEqual(self.annotate(PUSH_FIX, packages=packages),
                         ([PUSH_FIX, "  * Pepper"], ["receive push notifications"]))

    def test_scoped_entries_and_entries_without_a_commit_are_left_alone(self):
        entries = [APP_FIX, FEATURE, MENU_APPS, "* a breaking change", ""]
        self.assertEqual(self.annotate(*entries), (entries, []))

    def test_running_twice_changes_nothing(self):
        once, _ = self.annotate(PUSH_FIX, LIBRARY_UPDATE)
        self.assertEqual(self.annotate(*once)[0], once)

    def test_older_releases_stay_unchanged(self):
        entries = [APP_FIX, "", "## [1.0.0](https://x) (2026-12-17)", "", PUSH_FIX]
        self.assertEqual(self.annotate(*entries), (entries, []))


if __name__ == "__main__":
    unittest.main()
