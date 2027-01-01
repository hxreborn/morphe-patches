#!/usr/bin/env python3
"""python3 changelog_apps.py < release-notes.md > release-notes-with-apps.md
python3 changelog_apps.py origin/dev..dev
python3 changelog_apps.py dev --not origin/dev origin/main"""

import functools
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
    r"^\* (?:\*\*(?P<scope>.+?):\*\* )?(?P<text>.+?)(?P<link> \(\[[0-9a-f]+\]\(\S*/commit/(?P<commit>[0-9a-f]+)\)\).*)?$")
SUBJECT = re.compile(r"^(?P<kind>feat|fix|perf|bump)(?:\((?P<scope>.+?)\))?!?: (?P<text>.+)$")
PATCHER_UPDATE = re.compile(r"update to Patcher \d+(\.\d+)+")
ADDED_PATCH = re.compile(r"add `?(.+?)`? patch")
SEPARATOR = " - "
MENU = "Patches menu"
SHARED = "Shared"
APPS_SEPARATOR = " and "
ALL_APPS = " apps"
SUPPORT = "add support for "
SOURCES = "patches/src/main/kotlin"


def git(*args, check=True):
    return subprocess.run(["git", *args], check=check, stdout=subprocess.PIPE).stdout.decode("utf-8")


@functools.cache
def show(revision, path):
    return git("show", f"{revision}:{path}", check=False)


def apps_at(revision):
    return Apps(json.loads(show(revision, "patches-list.json")), show(revision, COMPATIBILITIES))


def retargeted_apps(commit):
    if not commit:
        return set()
    old, new = ({(match[2], match[0]) for match in COMPATIBILITY.finditer(show(revision, COMPATIBILITIES))}
                for revision in (f"{commit}^", commit))
    return {name for name, _ in old ^ new}


def changes_only_targets(commit):
    changed = git("show", "--name-only", "--format=", commit, "--", SOURCES, "extensions/*/src/main/*")
    return changed.splitlines() == [COMPATIBILITIES]


class Apps:

    def __init__(self, patches_list, compatibilities):
        self.patches = [(patch["name"], {app["name"] for app in patch.get("compatiblePackages") or []})
                        for patch in patches_list["patches"]]
        patch_names = [name for name, _ in self.patches]
        self.patch_names = {*patch_names, MENU}
        self.shared_patches = {MENU} | {name for name, apps in self.patches if not apps or patch_names.count(name) > 1}
        self.declared = {match[1]: match[2] for match in COMPATIBILITY.finditer(compatibilities)}
        self.names = set().union(*(apps for _, apps in self.patches))
        self.known_names = self.names.union(self.declared.values())
        self.subject_spellings = {re.sub(r"[()]", "", name): name for name in self.known_names | self.patch_names}
        self.groups = {group: {self.declared[member] for member in re.findall(r"\w+", members)}
                       for group, members in APP_GROUP.findall(compatibilities)}

    def split(self, scope):
        app = max((name for name in self.known_names if f"{scope}{SEPARATOR}".startswith(name + SEPARATOR)),
                  key=len, default=scope.partition(SEPARATOR)[0])
        return tuple(self.subject_spellings.get(name, name) for name in (app, scope[len(app) + len(SEPARATOR):]))

    def full_name(self, app):
        if not app or app in self.names:
            return app
        longer = [name for name in self.known_names if re.match(rf"{re.escape(app)}\W", name)]
        return longer[0] if len(longer) == 1 else app

    def builds(self, app, patch):
        group = self.groups.get(app.upper(), set())
        same_name = {name for name in self.names if f"{name} ".startswith(f"{app} ")}
        family = group if group and patch == MENU else group | same_name
        sharing = [apps for name, apps in self.patches if patch in ("", MENU, name)]
        with_app = [apps for apps in sharing if app in apps]
        return family.intersection(set().union(*(with_app or sharing if group else with_app)))

    def constants(self, names):
        return [constant for constant, name in self.declared.items() if name in names] + [
            f"{group}_APPS" for group, members in self.groups.items() if members & names]

    def listed_apps(self, app):
        if app in self.names:
            return [app]
        first, *others = app.removesuffix(ALL_APPS).split(APPS_SEPARATOR)
        family = first.partition(" ")[0]
        listed = [first, *(name if name in self.names else f"{family} {name}" for name in others)]
        return [self.subject_spellings.get(name, name) for name in listed]

    def builds_by_app(self, app, patch):
        listed = self.listed_apps(app)
        if len(listed) > 1 and not self.names.issuperset(listed):
            return []
        builds = [self.builds(name, patch) for name in listed]
        return builds if all(builds) else []

    def apps_for(self, app, patch):
        return set().union(*self.builds_by_app(app, patch))

    def added_patch(self, patch, text):
        added = None if patch else ADDED_PATCH.fullmatch(text)
        return added and self.subject_spellings.get(added[1], added[1])

    def builds_for_entry(self, app, patch, text):
        added = self.added_patch(patch, text)
        return added and self.builds_by_app(app, added) or self.builds_by_app(app, patch)

    def changed_apps(self, app, patch, text, commit):
        builds = self.builds_for_entry(app, patch, text)
        if app.endswith(ALL_APPS) or not any(len(names) > 1 for names in builds):
            return set().union(*builds)
        retargeted = retargeted_apps(commit)
        return set().union(*(names & retargeted or names for names in builds))

    def left_out_apps(self, app, patch, text, commit):
        app = self.full_name(app)
        left_out = set().union(*self.builds_for_entry(app, patch, text)) - self.changed_apps(app, patch, text, commit)
        if not left_out or text.startswith(SUPPORT) or not patch and changes_only_targets(commit):
            return set()
        return left_out

    def undecided_apps(self, app, patch, text):
        if app in self.names or self.listed_apps(app) != [app]:
            return []
        apps = set().union(*self.builds_for_entry(app, patch, text)) or self.builds(app, "")
        different = {name for name in apps if not any(name.startswith(f"{other} ") for other in apps)}
        return sorted(different, key=str.casefold) if len(different) > 1 else []

    def entry_with_apps(self, app, patch, text, commit):
        scope = SEPARATOR.join(filter(None, (app, patch)))
        full_name = self.full_name(app)
        if full_name != app and not (commit and f'name = "{app}"' in show(f"{commit}^", COMPATIBILITIES)):
            app = full_name
        apps = self.changed_apps(app, patch, text, commit)
        if apps - {scope.partition(SEPARATOR)[0]}:
            return f"**{', '.join(sorted(apps, key=str.casefold))}:** {f'{patch}: ' if patch else ''}{text}"
        if apps or app in self.known_names - self.names:
            return f"**{scope}:** {text}"
        shared_patch = scope.removeprefix(SHARED + SEPARATOR)
        return f"**{SHARED}{SEPARATOR}{shared_patch}:** {text}" if shared_patch in self.shared_patches else None


def updates_patcher(entry):
    return not entry["scope"] and PATCHER_UPDATE.fullmatch(entry["text"])


def notes_with_apps(notes, apps):
    lines, unclear = [], []
    for line in notes.split("\n"):
        entry = ENTRY.match(line)
        if entry and not updates_patcher(entry):
            (app, patch), text, link = apps.split(entry["scope"] or ""), entry["text"], entry["link"] or ""
            named = apps.entry_with_apps(app, patch, text, entry["commit"])
            if not named or apps.undecided_apps(app, patch, text):
                unclear.append(line.removesuffix(link))
            if named:
                line = f"* {named}{link}"
        lines.append(line)
    return "\n".join(lines), unclear


def files_with(revision, pattern, *paths):
    found = git("grep", "-lE", "-e", pattern, revision, "--", *paths, check=False)
    return [path.partition(":")[2] for path in found.splitlines()]


def files_naming_patch(patch, revision):
    patch_name = " ".join(rf"[(]?{re.escape(word)}[)]?" for word in patch.split(" "))
    return files_with(revision, f'"{patch_name}"', SOURCES) if patch else []


def sources_have_patch(apps, app, patch, revision):
    declaring_files = files_naming_patch(patch, revision)
    if not declaring_files:
        return False
    named_after_patch = f":(icase){SOURCES}/*/{re.sub(r'[^A-Za-z0-9]', '', patch)}Patch.kt"
    constants = [apps.constants(names) for names in apps.builds_by_app(apps.full_name(app), "")]
    return bool(constants) and all(
        names and files_with(revision, rf"\b({'|'.join(names)})\b", *declaring_files, named_after_patch)
        for names in constants)


def unclear_commits(revisions):
    head = revisions[0].rpartition("..")[2]
    apps = apps_at(head)
    for row in git("log", "--no-merges", "--format=%H %s", *revisions).splitlines():
        commit, _, subject = row.partition(" ")
        entry = SUBJECT.match(subject)
        if not entry or updates_patcher(entry):
            continue
        (app, patch), text = apps.split(entry["scope"] or ""), entry["text"]
        if several := apps.undecided_apps(app, patch, text):
            some = f"{several[0]}{APPS_SEPARATOR}{several[1].removeprefix(f'{app} ')}"
            yield (f"SEVERAL {commit[:7]} {subject}\n  This names {', '.join(several)}. "
                   f"Write only the changed apps, as in {some}, or {app}{ALL_APPS} for all of them.")
        elif left_out := apps.left_out_apps(app, patch, text, commit):
            yield (f"TARGETS {commit[:7]} {subject}\n  This leaves out {', '.join(sorted(left_out, key=str.casefold))}, "
                   f"whose app targets did not change. Write {app}{ALL_APPS} if the change reaches them too, or put the "
                   "app targets in their own commit.")
        elif (added := apps.added_patch(patch, text)) and not (added in apps.patch_names or files_naming_patch(added, head)):
            yield f"UNNAMED {commit[:7]} {subject}\n  No patch is named {added}. Write its name as in the sources."
        elif not apps.entry_with_apps(app, patch, text, commit) and not sources_have_patch(apps, app, patch, head):
            yield (f"UNNAMED {commit[:7]} {subject}\n  The changelog cannot tell which app this changed. Write the full app "
                   f"and patch names without parentheses, or {SHARED}{SEPARATOR}Patch name for every app with that patch. "
                   "A change to no app is a build or ci commit.")


if __name__ == "__main__":
    if len(sys.argv) > 1:
        unclear = list(unclear_commits(sys.argv[1:]))
        print(*unclear, sep="\n", end="\n" if unclear else "")
        sys.exit(bool(unclear))
    release_apps = Apps(json.loads(Path("patches-list.json").read_text(encoding="utf-8")),
                        Path(COMPATIBILITIES).read_text(encoding="utf-8"))
    named_notes, unclear = notes_with_apps(sys.stdin.read(), release_apps)
    sys.stdout.write(named_notes)
    for entry in unclear:
        print(f"::warning::Changelog entry does not say which apps it changed: {entry}", file=sys.stderr)
