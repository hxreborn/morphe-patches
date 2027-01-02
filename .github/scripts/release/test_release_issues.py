import json
import os
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import release_issues
from changelog_apps import COMPATIBILITIES

ROOT = Path(__file__).resolve().parents[3]
REPO = "example/patches"
LABEL = "in pre-release"
NEEDS_INFO = "needs info"


class ReleaseIssues(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        directory = tempfile.TemporaryDirectory()
        cls.addClassCleanup(directory.cleanup)
        cls.addClassCleanup(os.chdir, Path.cwd())
        os.chdir(directory.name)
        git = ["git", "-c", "user.name=t", "-c", "user.email=t@t", "-c", "core.hooksPath=/dev/null",
               "-c", "commit.gpgsign=false", "-c", "tag.gpgsign=false"]
        subprocess.run([*git, "init", "-q"], check=True)
        manifest = {"patches": [
            {"name": name, "compatiblePackages": [{"name": app, "targets": [{"version": "2.0"}]} for app in apps]}
            for name, apps in (("Skip ads", ["Player"]), ("Unlock premium", ["Reader: Books and News"]),
                               ("Glass bar", ["Proton Mail", "Proton VPN"]), ("Guest mode", ["Proton VPN"]))]}
        Path("patches-list.json").write_text(json.dumps(manifest))
        Path(COMPATIBILITIES).parent.mkdir(parents=True)
        Path(COMPATIBILITIES).write_text("".join(
            f'    val {name.upper()} = Compatibility(\n        name = "Proton {name}",\n        targets = null,\n    )\n'
            for name in ("Mail", "VPN")) + "    val PROTON_APPS = arrayOf(MAIL, VPN)\n")
        subprocess.run([*git, "add", "."], check=True)
        for tag, subject, body in (
            ("v1.0.0", "fix(Reader - Sync): restore sync", "Fixes #1\nCloses #6\nCloses #7"),
            ("v2.0.0", "feat(Player - Skip ads): skip ads", "Closes #2\nFixes #3\nResolves #1300\nFixes example/other#5\nRefs #6\nRefs #2"),
            ("v2.1.0-dev.1", "fix(Player): resume playback", "Fixes example/patches#4\nResolves #7\nReferences #5\nRef #3\nRefs #1300"),
        ):
            subprocess.run([*git, "commit", "-q", "--allow-empty", "-m", subject, "-m", body], check=True)
            subprocess.run([*git, "tag", tag], check=True)
        subprocess.run([*git, "update-ref", "refs/remotes/origin/dev", "HEAD"], check=True)

    def setUp(self):
        self.records = {n: {"number": n, "title": "Player", "state": "OPEN", "author": "reporter", "labels": ["feature"]}
                        for n in range(1, 8)}
        self.records[3]["state"] = "CLOSED"
        for n in (1, 3, 4, 5, 7):
            self.records[n]["labels"].append(LABEL)
        self.comments = {n: [] for n in self.records}
        self.commands = []
        self.fail_close = None
        api = self.enterContext(patch.object(release_issues, "subprocess", wraps=subprocess))
        api.CalledProcessError = subprocess.CalledProcessError
        api.check_output.side_effect = self.read
        api.run.side_effect = self.write

    def read(self, command, **options):
        if command[0] == "git":
            return subprocess.check_output(command, **options)
        self.assertIn("--paginate", command)
        if "graphql" in command:
            self.assertIn("issues(first:", next(arg for arg in command if arg.startswith("query=")))
            rows = self.records.values()
        else:
            endpoint = next(arg for arg in command if arg.endswith("/comments"))
            rows = self.comments[int(endpoint.split("/")[-2])]
        return "\n".join(json.dumps(row) for row in rows)

    def write(self, command, **options):
        _, _, action, number, *_ = command
        number = int(number)
        self.commands.append((action, number))
        if action == "comment":
            self.comments[number].append(options["input"])
        elif action == "close":
            if self.fail_close == number:
                raise subprocess.CalledProcessError(1, command)
            self.records[number]["state"] = "CLOSED"
        elif "--remove-label" in command:
            self.records[number]["labels"].remove(command[-1])
        else:
            self.assertIn("--add-label", command)
            self.records[number]["labels"].append(command[-1])

    def stable(self, apply=True):
        release_issues.reconcile(REPO, "v1.0.0", "v2.0.0", apply=apply)

    def test_close_current_fixes_and_labelled_older_fixes(self):
        self.stable(apply=False)
        self.assertEqual([], self.commands)
        self.stable()
        self.assertEqual([("comment", 1), ("close", 1), ("edit", 1), ("comment", 2), ("close", 2),
                          ("comment", 3), ("edit", 3), ("comment", 6)], self.commands)
        self.assertEqual(["A change for this issue is available in the stable release "
                          "[v2.0.0](https://github.com/example/patches/releases/tag/v2.0.0)."], self.comments[6])
        self.assertEqual("OPEN", self.records[6]["state"])
        self.assertIn("[Skip ads](https://github.com/example/patches/blob/v2.0.0/PATCHES.md#player-skip-ads) for Player is",
                      self.comments[2][0])
        self.assertIn("Thanks for testing!", self.comments[1][0])
        self.commands.clear()
        self.stable()
        self.assertEqual([], self.commands)

    def test_retry_after_a_failed_close_and_finish_other_issues(self):
        self.fail_close = 1
        with self.assertRaisesRegex(SystemExit, "issues 1"):
            self.stable()
        self.assertIn(LABEL, self.records[1]["labels"])
        self.assertEqual("CLOSED", self.records[2]["state"])
        self.fail_close = None
        self.commands.clear()
        self.stable()
        self.assertEqual([("close", 1), ("edit", 1)], self.commands)

    def test_prerelease_comments_and_labels_without_closing(self):
        self.records[4]["labels"].remove(LABEL)
        release_issues.reconcile(REPO, "v2.0.0", "v2.1.0-dev.1", apply=True)
        self.assertEqual([("comment", 4), ("edit", 4), ("edit", 4), ("comment", 5), ("edit", 5),
                          ("comment", 7), ("edit", 7)], self.commands)
        for number in (4, 5, 7):
            self.assertIn(NEEDS_INFO, self.records[number]["labels"])
        self.assertIn("Please try it", self.comments[4][0])
        self.assertEqual(["A change for this issue has been added in the pre-release "
                          "[v2.1.0-dev.1](https://github.com/example/patches/releases/tag/v2.1.0-dev.1). "
                          "Please try it and reply whether it works."], self.comments[5])
        self.commands.clear()
        release_issues.reconcile(REPO, "v2.0.0", "v2.1.0-dev.1", apply=True)
        self.assertEqual([], self.commands)

    def test_do_not_wait_again_after_the_reporter_answered(self):
        release_issues.reconcile(REPO, "v2.0.0", "v2.1.0-dev.1", apply=True)
        self.records[5]["labels"].remove(NEEDS_INFO)
        release_issues.reconcile(REPO, "v2.0.0", "v2.1.0-dev.1", apply=True)
        self.assertNotIn(NEEDS_INFO, self.records[5]["labels"])

    def test_do_not_wait_for_the_maintainer(self):
        self.records[5]["author"] = "example"
        release_issues.reconcile(REPO, "v2.0.0", "v2.1.0-dev.1", apply=True)
        self.assertNotIn(NEEDS_INFO, self.records[5]["labels"])

    def test_stop_waiting_when_the_stable_release_closes_the_issue(self):
        self.records[1]["labels"].append(NEEDS_INFO)
        self.stable()
        self.assertEqual(("CLOSED", ["feature"]), (self.records[1]["state"], self.records[1]["labels"]))

    def test_keep_existing_release_notice_on_an_open_issue(self):
        self.comments[1].append("The fix has been added in the stable release [v2.0.0]"
                                "(https://github.com/example/patches/releases/tag/v2.0.0).")
        self.stable()
        self.assertNotIn(("comment", 1), self.commands)
        self.assertIn(("close", 1), self.commands)

    def test_link_a_feature_to_an_app_that_has_it(self):
        url = "https://github.com/example/patches/blob/v2.0.0/PATCHES.md"
        for title, scope, feature in (
            ("Add glass bar", "Proton - Glass bar", f"[Glass bar]({url}#proton-mail-glass-bar) for Proton Mail, Proton VPN"),
            ("Proton VPN: glass bar", "Proton - Glass bar", f"[Glass bar]({url}#proton-vpn-glass-bar) for Proton VPN, Proton Mail"),
            ("Bar", "Proton VPN and Mail - Glass bar", f"[Glass bar]({url}#proton-mail-glass-bar) for Proton Mail, Proton VPN"),
            ("Guest mode", "Proton - Guest mode", f"[Guest mode]({url}#proton-vpn-guest-mode) for Proton VPN"),
            ("Premium", "Reader - Unlock premium",
             f"[Unlock premium]({url}#reader-books-and-news-unlock-premium) for Reader: Books and News"),
            ("Menu", "Proton - Patches menu", "Patches menu"),
            ("Menu", "Player - Patches menu", "Patches menu for Player"),
        ):
            with self.subTest(title=title, scope=scope):
                issue = {"title": title, "labels": ["feature"]}
                body = release_issues.release_comment(issue, [f"feat({scope}): add it"], REPO, "v2.0.0")
                self.assertTrue(body.startswith(f"{feature} is available in the stable release"), body)

    def test_name_only_a_shipped_app_update_in_its_notice(self):
        for title in ("update(Player): Support 2.0", "[App Update]: Player 2.0", "update(Player): Support 3.0"):
            with self.subTest(title=title):
                issue = {"title": title, "labels": ["app-update"]}
                body = release_issues.release_comment(issue, [], REPO, "v2.0.0")
                self.assertEqual("Player `2.0` support" in body, "2.0" in title)
                self.assertNotIn("3.0", body)

    def test_release_notes_name_only_closing_issues(self):
        script = """import { readFileSync } from 'node:fs'
import { generateNotes } from './.github/scripts/release/release_notes.mjs'
const plugins = JSON.parse(readFileSync('.releaserc', 'utf8')).plugins
const [, config] = plugins.find(entry => entry[0] === './.github/scripts/release/release_notes.mjs')
const messages = ['feat(Player - Skip ads): skip ads\\n\\nCloses #1', 'fix(Player): resume playback\\n\\nRefs #2',
  'feat(Reader - Sync): restore sync\\n\\nFixes #3\\nReferences #4', 'fix(Reader): load feeds\\n\\nRefs other/repo#5']
process.stdout.write(await generateNotes(config, {
  commits: messages.map((message, index) => ({ hash: String(index).repeat(40), message })),
  cwd: process.cwd(), env: process.env, stderr: process.stderr, logger: { log() {} },
  options: { repositoryUrl: 'https://github.com/example/patches' },
  lastRelease: { gitTag: 'v1.0.0' }, nextRelease: { gitTag: 'v1.1.0', version: '1.1.0' },
}))"""
        result = subprocess.run(["node", "--input-type=module", "-e", script], cwd=ROOT, capture_output=True,
                                text=True, check=True)
        notes = result.stdout
        self.assertNotIn("Release notes do not name their apps", result.stderr)
        issue = "[#{0}](https://github.com/example/patches/issues/{0})"
        commit = "([{0}](https://github.com/example/patches/commit/{1}))"
        self.assertIn(f"* **Player - Skip ads:** skip ads {commit.format('0' * 7, '0' * 40)}, closes {issue.format(1)}\n",
                      notes)
        self.assertIn(f"* **Player:** resume playback {commit.format('1' * 7, '1' * 40)}\n", notes)
        self.assertIn(f"{commit.format('2' * 7, '2' * 40)}, closes {issue.format(3)}\n", notes)
        self.assertIn(f"* **Reader:** load feeds {commit.format('3' * 7, '3' * 40)}\n", notes)

    def test_record_tag_before_later_plugins_fail(self):
        plugins = json.loads((ROOT / ".releaserc").read_text())["plugins"]
        names = [entry[0] if isinstance(entry, list) else entry for entry in plugins]
        hook = "./.github/scripts/release/release.mjs"
        github = names.index("@semantic-release/github")
        self.assertEqual(0, names.index(hook))
        self.assertIs(False, plugins[github][1]["successCommentCondition"])
        self.assertIs(False, plugins[github][1]["releasedLabels"])
        script = f"import {{publish}} from '{hook}';\npublish(null, {{env:process.env, nextRelease:{{gitTag:'v2.0.0'}}, " \
                 "lastRelease:{gitTag:'v1.0.0'}});\nthrow Error('later plugin failed');"
        output = Path.cwd() / "output"
        result = subprocess.run(["node", "--input-type=module", "-e", script], cwd=ROOT, capture_output=True,
                                env={**os.environ, "GITHUB_OUTPUT": str(output)})
        self.assertNotEqual(0, result.returncode)
        self.assertEqual(["new_release_tagged=true", "new_release_git_tag=v2.0.0", "last_release_git_tag=v1.0.0"],
                         output.read_text().splitlines())
        workflow = (ROOT / ".github/workflows/release.yml").read_text()
        for step in ("Attest", "Reconcile issues fixed in this release", "Comment on app requests shipped in the pre-release",
                     "Close shipped app requests"):
            condition = workflow.split(f"- name: {step}\n")[1].splitlines()[0]
            self.assertIn("!cancelled() && steps.release.outputs.new_release_tagged == 'true'", condition)


if __name__ == "__main__":
    unittest.main()
