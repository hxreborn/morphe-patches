import argparse
import functools
import json
import re
import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from changelog_apps import MENU, apps_at, show
from closed_issues import REFERENCING, issue_subjects
from versions import targets, tracked_version

sys.path.insert(0, str(Path(__file__).resolve().parents[2] / "actions" / "triage"))
from replies import release_notes

PRERELEASE_LABEL = "in pre-release"
NEEDS_INFO_LABEL = "needs info"
ISSUES = """query($owner: String!, $name: String!, $endCursor: String) {
  repository(owner: $owner, name: $name) {
    issues(first: 100, after: $endCursor) {
      pageInfo { hasNextPage endCursor }
      nodes { number title state author { login } labels(first: 100) { nodes { name } } }
    }
  }
}"""


def issues(repo):
    owner, name = repo.split("/")
    result = subprocess.check_output([
        "gh", "api", "graphql", "--paginate", "-f", f"query={ISSUES}", "-f", f"owner={owner}", "-f", f"name={name}",
        "--jq", ".data.repository.issues.nodes[] | {number,title,state,author:.author.login,labels:[.labels.nodes[].name]} | @json",
    ], text=True)
    return [json.loads(row) for row in result.splitlines()]


@functools.cache
def tag_targets(tag):
    return targets(json.loads(show(tag, "patches-list.json")))


tag_apps = functools.cache(apps_at)


def linked_feature(scope, issue_title, repo, tag):
    apps = tag_apps(tag)
    app, patch = apps.split(scope)
    app = apps.full_name(app)
    names = [] if patch == MENU else sorted(
        apps.apps_for(app, patch), key=lambda name: (name not in issue_title, name.casefold()))
    if not names:
        return f"{patch} for {app}" if app in apps.names else patch
    anchor = re.sub(r"[^a-z0-9]+", "-", f"{names[0]} {patch}".lower()).strip("-")
    return f"[{patch}](https://github.com/{repo}/blob/{tag}/PATCHES.md#{anchor}) for {', '.join(names)}"


def release_link(repo, tag):
    return f"[{tag}](https://github.com/{repo}/releases/tag/{tag})"


def release_comment(issue, subjects, repo, tag):
    link = release_link(repo, tag)
    labels = issue["labels"]
    if "-dev." in tag:
        return (f"The change has been added in the pre-release {link}. Please try it and reply whether it works. "
                "This issue will close when the change reaches a stable release.")
    stable = f"available in the stable release {link}."
    thanks = " Thanks for testing!" if PRERELEASE_LABEL in labels else ""
    if "bug" in labels:
        return f"The fix is {stable} Thanks for reporting" + (" and testing it!" if thanks else " it!")
    if "app-update" in labels:
        apps = tag_targets(tag)
        for app, versions in apps.items():
            version = tracked_version(issue["title"], app, apps)
            if version in versions:
                return f"{app} `{version}` support is {stable}{thanks}"
    if {"feature", "enhancement"}.intersection(labels):
        features = []
        for subject in subjects:
            scope = re.match(r"\w+\((.+? - .+?)\)!?:", subject)
            if scope:
                feature = linked_feature(scope[1], issue["title"], repo, tag)
                if feature not in features:
                    features.append(feature)
        feature = " and ".join(features) or "The requested feature"
        verb = "are" if len(features) > 1 else "is"
        return f"{feature} {verb} {stable}{thanks}\n\n{release_notes(repo)}"
    return f"The change is {stable}{thanks}"


def reference_comment(repo, tag):
    link = release_link(repo, tag)
    if "-dev." in tag:
        return (f"A change for this issue has been added in the pre-release {link}. "
                "Please try it and reply whether it works.")
    return f"A change for this issue is available in the stable release {link}."


def already_notified(repo, number, tag):
    comments = subprocess.check_output([
        "gh", "api", "--paginate", f"repos/{repo}/issues/{number}/comments",
        "--jq", '.[] | select(.user.login == "github-actions[bot]") | .body | @json',
    ], text=True)
    link = f"release {release_link(repo, tag)}"
    return any(link in json.loads(line) for line in comments.splitlines())


def change_issue(repo, tag, number, apply, command, *args, body=None):
    print(f"{command} #{number} {' '.join(args)} ({tag})", flush=True)
    if apply:
        subprocess.run(["gh", "issue", command, str(number), "--repo", repo, *args], input=body, text=True, check=True)


def notify(repo, tag, issue, body, apply):
    number = issue["number"]
    if already_notified(repo, number, tag):
        return
    change_issue(repo, tag, number, apply, "comment", "--body-file", "-", body=body)
    if "-dev." in tag and NEEDS_INFO_LABEL not in issue["labels"] and issue["author"] != repo.split("/")[0]:
        change_issue(repo, tag, number, apply, "edit", "--add-label", NEEDS_INFO_LABEL)


def update_issue(repo, tag, issue, subjects, apply):
    labels = issue["labels"]
    change = functools.partial(change_issue, repo, tag, issue["number"], apply)

    notify(repo, tag, issue, release_comment(issue, subjects, repo, tag), apply)
    if "-dev." in tag:
        if PRERELEASE_LABEL not in labels:
            change("edit", "--add-label", PRERELEASE_LABEL)
        return
    if issue["state"] == "OPEN":
        change("close", "--reason", "completed")
    for label in (PRERELEASE_LABEL, NEEDS_INFO_LABEL):
        if label in labels:
            change("edit", "--remove-label", label)


def reconcile(repo, previous, tag, apply=False):
    prerelease = "-dev." in tag
    revisions = f"{previous}..{tag}" if previous else tag
    recent = issue_subjects(repo, revisions)
    referenced = issue_subjects(repo, revisions, REFERENCING)
    backlog = {}
    if previous and not prerelease:
        backlog = issue_subjects(repo, tag)
        for number in issue_subjects(repo, f"{tag}..refs/remotes/origin/dev"):
            backlog.pop(number, None)
    failed = []
    closing = []
    for issue in issues(repo):
        number = issue["number"]
        subjects = recent.get(number)
        if not subjects and not prerelease and PRERELEASE_LABEL in issue["labels"]:
            subjects = backlog.get(number)
        try:
            if subjects and not (prerelease and issue["state"] != "OPEN"):
                if not prerelease and issue["state"] == "OPEN":
                    closing.append(number)
                update_issue(repo, tag, issue, subjects, apply)
            elif not subjects and number in referenced and issue["state"] == "OPEN":
                notify(repo, tag, issue, reference_comment(repo, tag), apply)
        except subprocess.CalledProcessError:
            failed.append(str(number))
    if failed:
        raise SystemExit("Failed to reconcile issues " + ", ".join(failed))
    if not apply:
        print("Open issues to close:", ", ".join(f"#{n}" for n in closing) or "none")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("repo")
    parser.add_argument("previous")
    parser.add_argument("tag")
    parser.add_argument("--apply", action="store_true")
    reconcile(**vars(parser.parse_args()))
