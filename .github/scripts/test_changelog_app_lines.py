#!/usr/bin/env python3
"""python3 .github/scripts/test_changelog_app_lines.py"""

import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from changelog_app_lines import ChangelogGroups, add_app_lines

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
])
GROUPS = ChangelogGroups(PATCHES_LIST, CHANGELOG_SCOPES)

FEATURE = "* **Shared - Patches menu:** slide between pages ([b57e38e](https://x/commit/b57e38e))"
SECOND_FEATURE = "* **Shared - Patches menu:** show scrollbar ([a260bb8](https://x/commit/a260bb8))"
BAR_FIX = "* **Shared - Floating navigation bar:** keep badges ([ad83aee](https://x/commit/ad83aee))"
APP_FIX = "* **Outlook - Hide ads:** hide banners ([1234567](https://x/commit/1234567))"
PEPPER_FIX = "* **Pepper - Remove ads:** hide banners ([2345678](https://x/commit/2345678))"
PEPPER_FEATURE = "* **Pepper - Exact times:** show seconds ([3456789](https://x/commit/3456789))"
PROTON_FIX = "* **Proton - AMOLED dark theme:** use black dialogs ([4567890](https://x/commit/4567890))"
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

MENU_APPS = "  * Outlook and Pepper"
BAR_APPS = "  * AliExpress and Pepper"
PEPPER_APPS = "  * Dealabs and Mydealz"
PROTON_APPS = "  * Proton Mail and Proton Pass"


class ChangelogAppLinesTest(unittest.TestCase):

    def test_each_group_lists_its_apps_once_per_section(self):
        annotated, unmatched_scopes = add_app_lines(CHANGELOG, GROUPS)
        self.assertEqual(annotated.split("\n")[4:19], [
            APP_FIX,
            PEPPER_FIX,
            PEPPER_FEATURE,
            PEPPER_APPS,
            PROTON_FIX,
            PROTON_APPS,
            BAR_FIX,
            BAR_APPS,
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

    def test_single_app_has_no_conjunction(self):
        changelog = "## [1.0.0](https://x) (2026-12-18)\n\n* **Shared - Hide ads:** fix ([1234567](https://x))"
        annotated, _ = add_app_lines(changelog, GROUPS)
        self.assertTrue(annotated.endswith("\n  * Outlook"))

    def test_malformed_scope_row_is_rejected(self):
        with self.assertRaisesRegex(ValueError, "row 1"):
            ChangelogGroups(PATCHES_LIST, "alias\tVPN Super\tcom.vpn")

    def test_scope_of_an_app_outside_any_family_is_left_alone(self):
        changelog = f"## [1.0.0](https://x) (2026-12-18)\n\n{APP_FIX}"
        annotated, _ = add_app_lines(changelog, GROUPS)
        self.assertEqual(annotated, changelog)

    def test_other_sub_bullet_keeps_the_apps_line(self):
        changelog = ("## [1.0.0](https://x) (2026-12-18)\n\n"
                     "* **Shared - Hide ads:** fix ([1234567](https://x))\n  * note")
        annotated, _ = add_app_lines(changelog, GROUPS)
        self.assertIn("\n  * Outlook\n  * note", annotated)


if __name__ == "__main__":
    unittest.main()
