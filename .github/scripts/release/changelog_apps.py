#!/usr/bin/env python3
"""python3 changelog_apps.py < release-notes.md > release-notes-with-apps.md
python3 changelog_apps.py origin/dev..dev"""

import json
import re
import subprocess
import sys
from pathlib import Path

COMPATIBILITIES = "patches/src/main/kotlin/app/morphe/patches/shared/compat/AppCompatibilities.kt"
COMPATIBILITY = re.compile(
    r'^    val (\w+) = Compatibility\(\n        name = "([^"]+)",\n.+?^    \)', re.MULTILINE | re.DOTALL)
APP_GROUP = re.compile(r"^    val (\w+)_APPS = arrayOf\((.+?)\)", re.MULTILINE | re.DOTALL)
ENTRY = re.compile(
    r"^\* (?:\*\*(?P<scope>.+?):\*\* )?(?P<text>.+?)(?P<link> \(\[[0-9a-f]+\]\(\S*/commit/(?P<commit>[0-9a-f]+)\)\).*)$")
SUBJECT = re.compile(r"^(?:feat|fix|perf|bump)(?:\((?P<scope>.+?)\))?!?: (?P<text>.+)$")
ADDED_PATCH = re.compile(r"add (.+) patch")
SEPARATOR = " - "
MENU = "Patches menu"
SHARED = "Shared"


def git(*args):
    return subprocess.run(["git", *args], check=True, stdout=subprocess.PIPE).stdout.decode("utf-8")


def retargeted_apps(commit):
    old, new = ({(match[2], match[0]) for match in COMPATIBILITY.finditer(git("show", f"{revision}:{COMPATIBILITIES}"))}
                for revision in (f"{commit}^", commit))
    return {name for name, _ in old ^ new}


class Apps:

    def __init__(self, patches_list, compatibilities):
        self.patches = [(patch["name"], {app["name"] for app in patch.get("compatiblePackages") or []})
                        for patch in patches_list["patches"]]
        self.names = set().union(*(apps for _, apps in self.patches))
        self.patch_names = {name for name, _ in self.patches} | {MENU}
        declared = {match[1]: match[2] for match in COMPATIBILITY.finditer(compatibilities)}
        self.new_names = set(declared.values()) - self.names
        self.groups = {group: {declared[member] for member in re.findall(r"\w+", members)}
                       for group, members in APP_GROUP.findall(compatibilities)}

    def split(self, scope):
        app = max((name for name in self.names | self.new_names if f"{scope}{SEPARATOR}".startswith(name + SEPARATOR)),
                  key=len, default=scope.partition(SEPARATOR)[0])
        return app, scope[len(app) + len(SEPARATOR):]

    def full_name(self, app):
        longer = [name for name in self.names | self.new_names if app and re.match(rf"{re.escape(app)}\W", name)]
        return longer[0] if app not in self.names and len(longer) == 1 else app

    def builds(self, app):
        group = self.groups.get(app.upper(), set())
        if app not in self.names:
            return group
        sharing = set().union(*(apps for _, apps in self.patches if app in apps))
        return {name for name in sharing if name in group or f"{name} ".startswith(f"{app} ")}

    def with_patch(self, app, patch):
        family = {name for name in self.names if app.upper() in self.groups and name.startswith(f"{app} ")}
        having_patch = set().union(*(apps for name, apps in self.patches if name == patch
                                     and (app in apps or app not in self.names)))
        return (self.builds(app) | family) & having_patch

    def apps_for(self, app, patch):
        return self.with_patch(app, patch) if patch and patch != MENU else self.builds(app)

    def changed_apps(self, app, patch, text, commit):
        added = None if patch else ADDED_PATCH.fullmatch(text)
        apps = added and self.with_patch(app, added[1]) or self.apps_for(app, patch)
        if len(apps) < 2:
            return apps
        return apps & retargeted_apps(commit) or apps

    def entry_with_apps(self, scope, text, commit):
        app, patch = self.split(scope)
        full_name = self.full_name(app)
        if full_name != app and f'name = "{app}"' not in git("show", f"{commit}^:{COMPATIBILITIES}"):
            app = full_name
        apps = self.changed_apps(app, patch, text, commit)
        if apps - {scope.partition(SEPARATOR)[0]}:
            return f"**{', '.join(sorted(apps, key=str.casefold))}:** {f'{patch}: ' if patch else ''}{text}"
        names_shared_patch = scope.removeprefix(SHARED + SEPARATOR) in self.patch_names
        return f"**{scope}:** {text}" if apps or app in self.new_names or names_shared_patch else None


def notes_with_apps(notes, apps):
    lines, unnamed = [], []
    for line in notes.split("\n"):
        entry = ENTRY.match(line)
        if entry:
            named = apps.entry_with_apps(entry["scope"] or "", entry["text"], entry["commit"])
            if named:
                line = f"* {named}{entry['link']}"
            else:
                unnamed.append(line.removesuffix(entry["link"]))
        lines.append(line)
    return "\n".join(lines), unnamed


def unnamed_commits(revision_range, apps):
    head = revision_range.rpartition("..")[2]
    for row in git("log", "--no-merges", "--format=%H %s", revision_range).splitlines():
        commit, _, subject = row.partition(" ")
        entry = SUBJECT.match(subject)
        if entry and not apps.entry_with_apps(entry["scope"] or "", entry["text"], commit):
            app, patch = apps.split(entry["scope"] or "")
            new_patch = patch and apps.builds(apps.full_name(app)) and subprocess.run(
                ["git", "grep", "-qF", f'"{patch}"', head, "--", "patches/src/main/kotlin"]).returncode == 0
            if not new_patch:
                yield f"{commit[:7]} {subject}"


if __name__ == "__main__":
    release_apps = Apps(json.loads(Path("patches-list.json").read_text(encoding="utf-8")),
                        Path(COMPATIBILITIES).read_text(encoding="utf-8"))
    if len(sys.argv) > 1:
        unnamed_entries = list(unnamed_commits(sys.argv[1], release_apps))
        print(*(f"UNNAMED {entry}" for entry in unnamed_entries), sep="\n", end="\n" if unnamed_entries else "")
        sys.exit(bool(unnamed_entries))
    named_notes, unnamed_entries = notes_with_apps(sys.stdin.read(), release_apps)
    sys.stdout.write(named_notes)
    for entry in unnamed_entries:
        print(f"::warning::Changelog entry names no app: {entry}", file=sys.stderr)
