#!/usr/bin/env python3
"""python3 changelog_app_lines.py <CHANGELOG.md> <patches-list.json> <patches.mpp>"""

import json
import re
import subprocess
import sys
import zipfile
from itertools import groupby
from pathlib import Path

from commit_apps import commit_packages
from update_report import join_names
from versions import app_names

GROUPED_ENTRY = re.compile(r"^\* \*\*(.+?)(?: - (.+?))?:\*\* ")
UNSCOPED_ENTRY = re.compile(r"^\* (.+) \(\[[0-9a-f]+\]\(\S+/commit/([0-9a-f]+)\)\)")
RELEASE_HEADING = re.compile(r"^#{1,2} \[")
CHANGELOG_SCOPES_FILE = "changelog-scopes.tsv"
SHARED_GROUP = "Shared"
SCOPE_KIND = "scope"
FAMILY_KIND = "family"
APPS_PREFIX = "  * "
SCOPE_APPS_SEPARATOR = " / "


class ChangelogGroups:

    def __init__(self, patches_list, changelog_scopes):
        self.patches_list = patches_list
        self.scope_packages = {}
        self.family_packages = {}
        self.patch_names = set()
        self.app_packages = {}
        for patch in patches_list["patches"]:
            self.patch_names.add(patch["name"])
            for package in patch.get("compatiblePackages") or []:
                self.scope_packages.setdefault(patch["name"], set()).add(package["packageName"])
                self.app_packages.setdefault(package.get("name"), set()).add(package["packageName"])
        for number, row in enumerate(changelog_scopes.splitlines(), start=1):
            fields = row.split("\t")
            if len(fields) != 3 or fields[0] not in (SCOPE_KIND, FAMILY_KIND):
                raise ValueError(f"{CHANGELOG_SCOPES_FILE} row {number} is not scope|family, name, package: {row!r}")
            kind, name, package = fields
            rows = self.family_packages if kind == FAMILY_KIND else self.scope_packages
            rows.setdefault(name, set()).add(package)
        for group, packages in self.family_packages.items():
            packages |= self.app_packages.get(group, set())

    def entry(self, line):
        match = GROUPED_ENTRY.match(line)
        if match and (match.group(1) == SHARED_GROUP or match.group(1) in self.family_packages):
            return match.groups()
        return None, None

    def manager_badges(self, group, scope):
        return group == SHARED_GROUP and scope in self.patch_names

    def needs_apps_in_scope(self, group):
        return group in self.family_packages and group not in self.app_packages

    def group_packages(self, group, scope):
        if scope is None:
            return self.family_packages.get(group, set())
        packages = self.scope_packages.get(scope, set())
        return packages if group == SHARED_GROUP else packages & self.family_packages[group]

    def sorted_app_names(self, packages):
        return sorted(app_names(self.patches_list, packages), key=str.casefold)

    def apps_line(self, group, packages):
        names = [name for name in self.sorted_app_names(packages) if name != group]
        return APPS_PREFIX + join_names(names) if names else None

    def with_apps_in_scope(self, line, group, packages):
        names = self.sorted_app_names(packages)
        if not names:
            return line
        owner = names[0] if len(names) == 1 else f"{SCOPE_APPS_SEPARATOR.join(names)}, {group}"
        return line.replace(f"**{group}", f"**{owner}", 1)


def newest_section_end(lines):
    return next((index for index, line in enumerate(lines) if index > 0 and RELEASE_HEADING.match(line)), len(lines))


def add_app_lines(changelog, groups):
    # Morphe Manager offers a repatch only when a changelog line names the app, or names a patch it carries under a
    # group that is no app's name, so Patches menu and app-named family lines still need their apps, and a family
    # named after no app carries them in its scope
    lines = changelog.split("\n")
    end = newest_section_end(lines)
    section = lines[:end]
    annotated = []
    unmatched_scopes = []
    position = 0
    for group, run in groupby(section, key=lambda line: groups.entry(line)[0]):
        run = list(run)
        position += len(run)
        if group is None:
            annotated += run
            continue
        run_packages = set()
        for line in run:
            scope = groups.entry(line)[1]
            if groups.manager_badges(group, scope):
                annotated.append(line)
                continue
            scope_packages = groups.group_packages(group, scope)
            if not scope_packages:
                unmatched_scopes.append(" - ".join(filter(None, (group, scope))))
            if groups.needs_apps_in_scope(group):
                annotated.append(groups.with_apps_in_scope(line, group, scope_packages))
            else:
                annotated.append(line)
                run_packages |= scope_packages
        apps_line = groups.apps_line(group, run_packages)
        following = section[position] if position < len(section) else ""
        if apps_line and following != apps_line:
            annotated.append(apps_line)
    return "\n".join(annotated + lines[end:]), unmatched_scopes


def add_unscoped_app_lines(changelog, groups, packages_of_commit):
    lines = changelog.split("\n")
    end = newest_section_end(lines)
    annotated = []
    unmatched_entries = []
    for line, following in zip(lines[:end], [*lines[1:end], ""]):
        annotated.append(line)
        match = UNSCOPED_ENTRY.match(line)
        if match is None or GROUPED_ENTRY.match(line):
            continue
        subject, commit = match.groups()
        try:
            packages, complete = packages_of_commit(commit)
        except (KeyError, subprocess.CalledProcessError) as error:
            print(f"Changed files of {commit} not read: {error}", file=sys.stderr)
            packages, complete = set(), False
        apps_line = groups.apps_line(None, packages)
        if not (apps_line and complete):
            unmatched_entries.append(subject)
        if apps_line and following != apps_line:
            annotated.append(apps_line)
    return "\n".join(annotated + lines[end:]), unmatched_entries


if __name__ == "__main__":
    changelog_path, list_path, bundle_path = (Path(path) for path in sys.argv[1:4])
    with zipfile.ZipFile(bundle_path) as bundle:
        changelog_scopes = bundle.read(CHANGELOG_SCOPES_FILE).decode("utf-8")
    groups = ChangelogGroups(json.loads(list_path.read_text(encoding="utf-8")), changelog_scopes)
    changelog, unmatched_scopes = add_app_lines(changelog_path.read_text(encoding="utf-8"), groups)
    changelog_path.write_text(changelog, encoding="utf-8")
    changelog, unmatched_entries = add_unscoped_app_lines(changelog, groups, commit_packages)
    changelog_path.write_text(changelog, encoding="utf-8")
    for entry in unmatched_scopes + unmatched_entries:
        print(f"Changelog entry {entry} has changes that match no app, so its apps line leaves them out",
              file=sys.stderr)
