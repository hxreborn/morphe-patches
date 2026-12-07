#!/usr/bin/env python3
"""python3 .github/actions/triage/test_in_app_report.py"""

import json
import os
import re
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from fields import parse_fields

TRIAGE = HERE / "triage.py"
FORMS = HERE.parents[1] / "ISSUE_TEMPLATE"
APPS = {"version": "1.60.0", "patches": [{"compatiblePackages": [
    {"name": "Proton Mail", "packageName": "ch.protonmail.android",
     "targets": [{"version": "7.11.10"}, {"version": "7.12.11"}]},
]}]}
BUNDLES = ("1.59.0", "1.60.0", "1.60.1-dev.2")
PROTON_MAIL_IN_APP_REPORT = """### App and version

Proton Mail 7.12.11

### Patches version

1.60.0

### Device and Android version

Google Pixel 9 Pro, Android 16

### Architecture

arm64-v8a

### What does not work

The patch has no visible effect

### Did this work before

No, it has never worked for me

### Does the unpatched app do the same thing

The unpatched app works fine, only the patched one fails

### APK source

https://www.apkmirror.com/apk/proton-technologies-ag/proton-mail/

### Patched with

Morphe Manager

### Manager, desktop or CLI version

2.5.0

### "Optimize for device architecture" in Manager's Advanced settings

Off

### Other bundles enabled

_No response_

### Steps to reproduce

1. Open the app
2. Open the inbox
3. The signature patch does nothing

### Expected behaviour

The default signature is replaced with the custom one.

### Actual behaviour

Every new message still has the default signature.

### Screenshots

_No response_

### Error logs

_No response_

### Acknowledgements

- [x] I repatched with the newest release of this bundle and it still happens.
- [x] I uninstalled the app before installing the patched build.
- [x] Nothing personal in my screenshots or logs."""
PREFILLED = {"app": "App and version", "patches": "Patches version", "device": "Device and Android version",
             "architecture": "Architecture"}
NOT_WORKING_ORDER = (
    "App and version", "Other version", "Patches version", "What does not work", "Did this work before",
    "Does the unpatched app do the same thing", "Patch that breaks it", "Device and Android version", "APK source",
    "Architecture", "Patched with", "Manager, desktop or CLI version",
    '"Optimize for device architecture" in Manager\'s Advanced settings', "Other bundles enabled",
    "Steps to reproduce", "Expected behaviour", "Actual behaviour", "Screenshots", "Error logs", "Acknowledgements",
)


def render(fields):
    return "\n\n".join(f"### {key}\n\n{value}" for key, value in fields.items())


def in_app_report(**prefilled):
    fields = parse_fields(PROTON_MAIL_IN_APP_REPORT)
    fields.update({PREFILLED[name]: value for name, value in prefilled.items()})
    return render(fields)


def not_working_report(**prefilled):
    fields = parse_fields(in_app_report(**prefilled))
    fields.update({"Other version": "_No response_", "Patch that breaks it": "_No response_"})
    return render({label: fields[label] for label in NOT_WORKING_ORDER})


def form_labels(form):
    labels = []
    for item in form.read_text(encoding="utf-8").split("\n  - type: ")[1:]:
        if re.search(r"^    id: ", item, re.M):
            label = re.search(r"^      label: (.*)$", item, re.M)[1]
            labels.append(json.loads(label) if label.startswith('"') else label)
    return labels


class InAppReport(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.directory = tempfile.TemporaryDirectory()
        root = Path(cls.directory.name)
        cls.list_path = root / "patches-list.json"
        git = ["git", "-c", "user.name=t", "-c", "user.email=t@t", "-c", "core.hooksPath=/dev/null",
               "-c", "commit.gpgsign=false", "-c", "tag.gpgsign=false", "-C", str(root)]
        subprocess.run([*git, "init", "-q"], check=True)
        for version in BUNDLES:
            data = {**APPS, "version": version}
            if version == "1.59.0":
                data["patches"] = [{"compatiblePackages": [{"name": "Proton Mail", "packageName": "ch.protonmail.android",
                                                            "targets": [{"version": "7.10.0"}]}]}]
            cls.list_path.write_text(json.dumps(data))
            subprocess.run([*git, "add", "patches-list.json"], check=True)
            subprocess.run([*git, "commit", "-qm", version], check=True)
            subprocess.run([*git, "tag", f"v{version}"], check=True)
        cls.list_path.write_text(json.dumps(APPS))

    @classmethod
    def tearDownClass(cls):
        cls.directory.cleanup()

    def triage(self, body, title="bug(Proton Mail): signature is not replaced"):
        body_path = self.list_path.with_name("body.md")
        body_path.write_text(body)
        result = subprocess.run([sys.executable, str(TRIAGE), str(body_path), str(self.list_path)],
                                env={**os.environ, "ACTION": "opened", "ISSUE_TITLE": title,
                                     "GITHUB_REPOSITORY": "hxreborn/morphe-patches"},
                                capture_output=True, text=True, check=True)
        return json.loads(result.stdout)

    def same_as_not_working(self, **values):
        result = self.triage(in_app_report(**values))
        self.assertEqual(self.triage(not_working_report(**values)), result)
        return result

    def test_open_with_the_four_prefilled_inputs_first(self):
        text = (FORMS / "in_app_report.yml").read_text()
        self.assertEqual(["app", "patches-version", "device", "architecture"],
                         [line.split(": ")[1] for line in text.splitlines() if line.startswith("    id: ")][:4])
        self.assertEqual(4, text.count("  - type: input\n    id: ", 0, text.index("  - type: markdown")))
        self.assertIn('labels: ["bug"]', text)

    def test_keep_the_fixture_headings_in_step_with_the_form(self):
        headings = re.findall(r"^### (.+)$", PROTON_MAIL_IN_APP_REPORT, re.M)
        self.assertEqual(form_labels(FORMS / "in_app_report.yml"), headings)

    def test_triage_the_fixture_like_a_complete_not_working_report(self):
        result = self.triage(PROTON_MAIL_IN_APP_REPORT)
        self.assertEqual(self.triage(not_working_report()), result)
        self.assertEqual("pass", result["verdict"])
        self.assertEqual("Proton Mail", result["app"])
        self.assertEqual(PROTON_MAIL_IN_APP_REPORT, in_app_report())

    def test_leave_the_generated_lists_out_of_the_form(self):
        self.assertNotIn("# generated:", (FORMS / "in_app_report.yml").read_text())

    def test_pass_a_supported_app_version(self):
        result = self.same_as_not_working()
        self.assertEqual("pass", result["verdict"])
        self.assertEqual("Proton Mail", result["app"])
        self.assertEqual("current", result["manifest"]["source"])

    def test_label_a_version_that_is_not_a_target(self):
        result = self.same_as_not_working(app="Proton Mail 7.12.99")
        self.assertEqual("flag", result["verdict"])
        self.assertEqual(["untargeted version"], result["labels"])
        self.assertIn("7.11.10", result["comment"])

    def test_ask_for_a_newer_version_as_an_update_request(self):
        result = self.same_as_not_working(app="Proton Mail 8.0.0")
        self.assertIn("app update request", result["comment"])

    def test_read_an_edited_app_line(self):
        result = self.same_as_not_working(app="proton mail 7.12.11 (beta)")
        self.assertEqual("Proton Mail", result["app"])
        self.assertEqual("Proton Mail", self.same_as_not_working(app="Proton Mail")["app"])

    def test_flag_an_app_line_that_names_no_supported_app(self):
        result = self.same_as_not_working(app="Some Other App 2.0")
        self.assertEqual("flag", result["verdict"])
        self.assertEqual(["needs info"], result["labels"])
        self.assertIn("isn't supported by this bundle", result["comment"])

    def test_flag_an_empty_app_line(self):
        result = self.same_as_not_working(app="_No response_")
        self.assertEqual("flag", result["verdict"])
        self.assertNotEqual([], result["labels"])

    def test_pass_a_tagged_pre_release_patches_version(self):
        result = self.same_as_not_working(patches="1.60.1-dev.2")
        self.assertEqual("pass", result["verdict"])
        self.assertEqual("reported", result["manifest"]["source"])

    def test_ask_for_a_pre_release_that_has_no_tag(self):
        result = self.same_as_not_working(patches="1.95.0-dev.18")
        self.assertEqual("flag", result["verdict"])
        self.assertEqual({"source": "current", "version": APPS["version"]}, result["manifest"])
        self.assertEqual(["needs info"], result["labels"])
        self.assertIn("1.95.0-dev.18", result["comment"])

    def test_check_current_targets_with_an_unverified_patches_version(self):
        for patches in ("1.9", "v1.99", "latest", "newest", "1.99.0 dev", "2.5.0", "99.0.0", "1.95.0-dev.18",
                        "1.60.0 / 1.59.0", "_No response_", ""):
            with self.subTest(patches=patches):
                result = self.triage(in_app_report(app="Proton Mail 8.0.0", patches=patches))
                self.assertEqual(("flag", ["untargeted version"]), (result["verdict"], result["labels"]))
                self.assertIn("8.0.0", result["comment"])
                self.assertIn("app update request", result["comment"])
                supported = self.triage(in_app_report(patches=patches))
                self.assertEqual(["needs info"], supported["labels"])

    def test_check_current_targets_without_a_patches_field(self):
        fields = parse_fields(in_app_report(app="Proton Mail 7.11.11"))
        del fields["Patches version"]
        result = self.triage(render(fields))
        self.assertEqual(["untargeted version"], result["labels"])
        self.assertNotIn("app update request", result["comment"])

    def test_check_an_unknown_app_with_a_partial_patches_version(self):
        result = self.triage(in_app_report(app="Unlisted Reader 1.0", patches="1.9"))
        self.assertEqual(["needs info"], result["labels"])
        self.assertIn("isn't supported by this bundle", result["comment"])

    def test_use_current_targets_only_for_a_checked_repatch(self):
        body = in_app_report(app="Proton Mail 7.10.0", patches="1.59.0")
        for marker, labels in (("[x]", ["untargeted version"]), ("[ ]", [])):
            with self.subTest(marker=marker):
                result = self.triage(body.replace("[x] I repatched", marker + " I repatched"))
                self.assertEqual(labels, result["labels"])
        result = self.triage(in_app_report(patches="1.59.0"))
        self.assertEqual("pass", result["verdict"])

    def test_check_older_between_and_newer_decorated_versions(self):
        for version, newer in (("v7.10.0 (123)", False), ("7.11.11 (arm64)", False),
                               ("v7.13.1 (split APK, arm64-v8a)", True)):
            with self.subTest(version=version):
                result = self.triage(in_app_report(app=f"pRoToNmAiL {version}", patches="latest"))
                self.assertEqual(["untargeted version"], result["labels"])
                self.assertEqual(newer, "app update request" in result["comment"])
        for version in ("v7.12.11 (12345)", "7.12.11 (split APK, arm64-v8a)"):
            with self.subTest(version=version):
                result = self.triage(in_app_report(app=f"PROTONMAIL {version}"))
                self.assertEqual("pass", result["verdict"])

    def test_ask_which_of_two_app_versions_was_patched(self):
        result = self.triage(in_app_report(app="Proton Mail 8.0.0 & 7.12.11", patches="latest"))
        self.assertEqual(["needs info"], result["labels"])
        self.assertIn("which app version", result["comment"])

    def test_check_an_app_name_repeated_in_the_other_version_field(self):
        body = not_working_report(app="Proton Mail (another version, type it below)")
        fields = parse_fields(body)
        fields["Other version"] = "Proton Mail 7.12.11"
        self.assertEqual("pass", self.triage(render(fields))["verdict"])

    def test_prefer_an_exact_manager_source_to_a_placeholder(self):
        body = in_app_report(patches="latest") + "\n\n### Manager report\n\nSource: hxreborn's patches v1.60.1-dev.2"
        result = self.triage(body)
        self.assertEqual("pass", result["verdict"])
        self.assertEqual({"source": "reported", "version": "1.60.1-dev.2"}, result["manifest"])

    def test_check_the_manager_package_and_version_when_app_fields_are_empty(self):
        for source in ("v1.9", "v1.95.0-dev.18", "v1.60.0"):
            with self.subTest(source=source):
                body = in_app_report(app="_No response_", patches="")
                body += f"\n\n### Manager report\n\nPackage: ch.protonmail.android\nVersion: 8.0.0\nSource: hxreborn's patches {source}"
                result = self.triage(body)
                self.assertEqual(["untargeted version"], result["labels"])

    def test_include_unsupported_version_in_an_incomplete_report_reply(self):
        result = self.triage(in_app_report(app="Proton Mail 7.10.0", patches="1.9", device="Pixel"))
        self.assertEqual("close", result["verdict"])
        for text in ("Android version", "7.10.0", "7.12.11"):
            self.assertIn(text, result["comment"])

    def test_pass_an_architecture_outside_the_common_four(self):
        for architecture in ("riscv64", "arm64-v8a, armeabi-v7a", "x86_64 (emulator)"):
            with self.subTest(architecture=architecture):
                self.assertEqual("pass", self.same_as_not_working(architecture=architecture)["verdict"])

    def test_close_a_device_without_an_android_version(self):
        result = self.same_as_not_working(device="Pixel")
        self.assertEqual("close", result["verdict"])


if __name__ == "__main__":
    unittest.main()
