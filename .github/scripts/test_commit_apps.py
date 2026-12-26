#!/usr/bin/env python3
"""python3 .github/scripts/test_commit_apps.py"""

import contextlib
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from commit_apps import COMPATIBILITIES, LIBRARY_VERSIONS, PATCH_SOURCES, commit_packages

TRAINLINE = f"{PATCH_SOURCES}/trainline/ads/HideAdsPatch.kt"
SPOOF = f"{PATCH_SOURCES}/shared/misc/signature/SpoofHeaderPatch.kt"
SPOOF_FINGERPRINT = f"{PATCH_SOURCES}/shared/misc/signature/Fingerprints.kt"
PROTON_UNUSED = f"{PATCH_SOURCES}/proton/Unused.kt"
UNUSED = f"{PATCH_SOURCES}/shared/misc/Unused.kt"
CATZY_COINS = f"{PATCH_SOURCES}/catzy/misc/CoinsPatch.kt"
MENU_CODE = "extensions/shared/patches-menu/src/main/java/Menu.java"
SOURCES = {
    COMPATIBILITIES: """package app.shared.compat

internal object AppCompatibilities {
    val CATZY = Compatibility(
        packageName = "com.catzy",
    )

    val PROTON_MAIL = Compatibility(packageName = "ch.protonmail.android")

    val PROTON_PASS = Compatibility(packageName = "proton.android.pass")

    val PROTON_APPS = arrayOf(
        PROTON_MAIL,
        PROTON_PASS,
    )

    val TRAINLINE = Compatibility(packageName = "com.thetrainline")

    val TRAINLINE_ANY_VERSION = Compatibility(
        packageName = TRAINLINE.packageName!!,
    )
}
""",
    SPOOF_FINGERPRINT: "package app.shared.signature\n\ninternal object HeaderFingerprint : Fingerprint()\n",
    SPOOF: """package app.shared.signature

private const val MASK = 2

internal val spoofHeaderPatch = patch { HeaderFingerprint.match(MASK) }
""",
    UNUSED: """package app.shared.signature

private const val MASK = 1

internal fun Method.unused() = MASK
""",
    PROTON_UNUSED: "package app.proton\n\ninternal fun unusedPromotion() = 1\n",
    TRAINLINE: """package app.trainline.ads

import app.shared.compat.AppCompatibilities
import app.shared.signature.spoofHeaderPatch

val hideAdsPatch = patch(name = "Hide ads") {
    dependsOn(spoofHeaderPatch)
    compatibleWith(AppCompatibilities.TRAINLINE_ANY_VERSION)
}
""",
    f"{PATCH_SOURCES}/proton/PromoPatch.kt": """package app.proton

val promoPatch = patch(name = "Hide promotions") {
    compatibleWith(*AppCompatibilities.PROTON_APPS)
}
""",
    f"{PATCH_SOURCES}/catzy/CatzyPatch.kt": """package app.catzy

internal fun catzyPatch(name: String) = patch(name) { compatibleWith(AppCompatibilities.CATZY) }
""",
    CATZY_COINS: "package app.catzy.misc\n\nimport app.catzy.catzyPatch\n\nval coinsPatch = catzyPatch(\"Coins\")\n",
    LIBRARY_VERSIONS: "morphe-patcher = \"2.9.0\"\n",
    MENU_CODE: "class Menu {}\n",
    "README.md": "patches\n",
}


class CommitAppsTest(unittest.TestCase):

    def setUp(self):
        repository = tempfile.TemporaryDirectory()
        self.addCleanup(repository.cleanup)
        self.root = Path(repository.name)
        self.enterContext(contextlib.chdir(self.root))
        self.git("init", "--quiet")
        for path, text in SOURCES.items():
            file = self.root / path
            file.parent.mkdir(parents=True, exist_ok=True)
            file.write_text(text, encoding="utf-8")
        self.commit()

    def git(self, *args):
        settings = ("user.name=test", "user.email=test@example.com", "commit.gpgsign=false", "core.hooksPath=")
        options = [option for setting in settings for option in ("-c", setting)]
        return subprocess.run(["git", *options, *args], check=True, capture_output=True, text=True).stdout.strip()

    def commit(self):
        self.git("add", "--all")
        self.git("commit", "--quiet", "--message", "change")
        return self.git("rev-parse", "HEAD")

    def commit_change(self, *paths):
        for path in paths:
            with (self.root / path).open("a", encoding="utf-8") as file:
                file.write("\n")
        return self.commit()

    def packages_after_changing(self, *paths):
        return commit_packages(self.commit_change(*paths))

    def test_app_file_names_its_own_app(self):
        self.assertEqual(self.packages_after_changing(TRAINLINE), ({"com.thetrainline"}, True))

    def test_shared_file_names_the_apps_that_use_it_indirectly(self):
        self.assertEqual(self.packages_after_changing(SPOOF_FINGERPRINT), ({"com.thetrainline"}, True))

    def test_compatibility_group_names_every_member(self):
        self.assertEqual(self.packages_after_changing(f"{PATCH_SOURCES}/proton/PromoPatch.kt"),
                         ({"ch.protonmail.android", "proton.android.pass"}, True))

    def test_app_file_without_a_compatibility_names_the_app_of_its_folder(self):
        self.assertEqual(self.packages_after_changing(CATZY_COINS), ({"com.catzy"}, True))

    def test_unused_file_in_a_folder_of_several_apps_names_no_app(self):
        self.assertEqual(self.packages_after_changing(PROTON_UNUSED), (set(), False))

    def test_unused_shared_file_with_a_repeated_private_name_names_no_app(self):
        self.assertEqual(self.packages_after_changing(UNUSED), (set(), False))

    def test_compatibility_list_names_no_app(self):
        self.assertEqual(self.packages_after_changing(COMPATIBILITIES), (set(), False))

    def test_extension_code_beside_a_patch_is_incomplete(self):
        self.assertEqual(self.packages_after_changing(MENU_CODE, TRAINLINE), ({"com.thetrainline"}, False))

    def test_library_update_names_no_app_even_with_adapted_patches(self):
        self.assertEqual(self.packages_after_changing(LIBRARY_VERSIONS, TRAINLINE, SPOOF), (set(), False))

    def test_change_outside_the_bundle_names_no_app(self):
        self.assertEqual(self.packages_after_changing("README.md"), (set(), False))

    def test_deleted_shared_file_leaves_the_changed_patches_complete(self):
        (self.root / UNUSED).unlink()
        self.assertEqual(self.packages_after_changing(TRAINLINE), ({"com.thetrainline"}, True))

    def test_app_removed_after_the_commit_is_read_from_the_commit(self):
        commit = self.commit_change(TRAINLINE, SPOOF)
        (self.root / TRAINLINE).unlink()
        self.commit()
        self.assertEqual(commit_packages(commit), ({"com.thetrainline"}, True))

    def test_missing_commit_raises_a_git_error(self):
        with self.assertRaises(subprocess.CalledProcessError):
            commit_packages("0" * 40)


if __name__ == "__main__":
    unittest.main()
