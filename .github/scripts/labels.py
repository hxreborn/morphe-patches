import argparse
import json
import os
import re
import subprocess
import sys
from datetime import datetime, timezone
from pathlib import Path
from urllib.parse import quote

from versions import HELD_UPDATE_PACKAGES, app_names, targets, update_title

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "actions" / "triage"))
from fields import field, parse_fields

PRIORITIES = {"P0", "P1", "P2", "P3"}
TEMPORARY = {"needs info", "in progress", "in pre-release", "stale"}
WAITING = {"needs info", "incomplete"}
OUT_OF_SCOPE = {"untargeted version", "upstream", "other bundle", "server-side"}
UNASSESSED = WAITING | OUT_OF_SCOPE
REGRESSION_ANSWER = "Yes, with an older patches release on the same app version"
STALE_EXEMPT = {"no-stale", "P0", "P1", "confirmed", "in progress", "in pre-release"}
AUTO_PRIORITY = "auto priority"
POSITIVE_REACTIONS = ("+1", "heart", "hooray", "rocket")
KINDS = (("bug", {"bug"}, "bug("), ("app-update", {"app-update"}, "update("),
         ("feature", {"feature", "enhancement"}, "feat("))
KIND_POINTS = {"bug": 40, "app-update": 30, "feature": 30, "untyped": 20}
THRESHOLDS = (("P0", 90), ("P1", 55), ("P2", 30))
TOTAL_FAILURE_ANSWERS = {"The app will not open at all", "The app opens, then crashes",
                         "Patching started and stopped with an error", "Patching finished, the APK would not install"}
TOTAL_FAILURE_TITLE = re.compile(r"\bcrash(?:es|ed|ing|[ -]?loops?)?\b(?! report)|force[ -]?clos|work(?:s|ing)? at all"
                                 r"|fails? to (?:patch|install|apply)"
                                 r"|(?:won'?t|will not|does(?:n'?t| not)|can'?t|cannot) (?:open|start|launch|install)",
                                 re.I)


def label_names(item):
    return {label["name"] for label in item.get("labels", [])}


def assessable(item):
    return not (item.get("pull_request") or item.get("user", {}).get("type") == "Bot" or label_names(item) & UNASSESSED)


def reported_regression(item, patches_list):
    if not assessable(item) or "bug" not in label_names(item):
        return None
    fields = parse_fields(item.get("body") or "")
    reported = field(fields, "App and version")
    supported = targets(patches_list)
    app = next((name for name in sorted(supported, key=len, reverse=True)
                if reported.casefold().startswith(name.casefold() + " ")), None)
    if not app:
        return None
    version = field(fields, "Other version") or reported[len(app):].strip()
    if version.casefold().removeprefix("v") not in {v.casefold().removeprefix("v") for v in supported[app]}:
        return None
    if field(fields, "Does the unpatched app do the same thing") == "The unpatched app fails the same way":
        return None
    answer = field(fields, "Did this work before")
    return answer == REGRESSION_ANSWER if answer else None


def issue_kind(item):
    labels = label_names(item)
    title = item.get("title") or ""
    return (next((kind for kind, names, _ in KINDS if labels & names), None)
            or next((kind for kind, _, prefix in KINDS if title.startswith(prefix)), "untyped"))


def reports_total_failure(item):
    fields = parse_fields(item.get("body") or "")
    answers = {field(fields, "What does not work"), field(fields, "What happened")}
    return bool(answers & TOTAL_FAILURE_ANSWERS or TOTAL_FAILURE_TITLE.search(item.get("title") or ""))


def held_update(item, held_apps):
    title = item.get("title") or ""
    return issue_kind(item) == "app-update" and (
        "non-dex" in label_names(item) or any(title.startswith(update_title(app, "")) for app in held_apps))


def priority_points(item, now):
    labels = label_names(item)
    kind = issue_kind(item)
    reactions = item.get("reactions") or {}
    opened = datetime.fromisoformat(item["created_at"].replace("Z", "+00:00"))
    points = {
        kind: KIND_POINTS[kind],
        "regression": 25 if "regression" in labels else 0,
        "crash or not working at all": 15 if kind == "bug" and reports_total_failure(item) else 0,
        "owner": 20 if item.get("author_association") == "OWNER" else 0,
        "confirmed": 10 if "confirmed" in labels else 0,
        "reactions": min(5 * sum(reactions.get(name, 0) for name in POSITIVE_REACTIONS), 20),
        "comments": min(item.get("comments", 0), 5),
        "age": min(2 * ((now - opened).days // 7), 6),
    }
    return {name: value for name, value in points.items() if value}


def automatic_priority(item, now, held_apps):
    labels = label_names(item)
    if item.get("pull_request"):
        return None
    if labels & WAITING or held_update(item, held_apps):
        return "P3"
    score = sum(priority_points(item, now).values())
    priority = next((name for name, floor in THRESHOLDS if score >= floor), "P3")
    return "P2" if priority in {"P0", "P1"} and labels & OUT_OF_SCOPE else priority


def priority_set_by_person(timeline):
    return any(event.get("event") in {"labeled", "unlabeled"} and event.get("label", {}).get("name") in PRIORITIES
               and (event.get("actor") or {}).get("type") != "Bot" for event in timeline)


def automatic_changes(item, regression, timeline, now, held_apps):
    labels = label_names(item)
    if "bot-wrong" in labels:
        return set(), set()
    if item["state"] == "closed":
        return set(), labels & TEMPORARY
    added, removed = set(), set()
    if regression is not None:
        events = [event for event in timeline if event.get("event") in {"labeled", "unlabeled"}
                  and event.get("label", {}).get("name") == "regression"]
        manual = any((event.get("actor") or {}).get("type") != "Bot" for event in events)
        if not manual:
            if regression:
                added |= {"regression"} - labels
            else:
                removed |= {"regression"} & labels
    priorities = labels & PRIORITIES
    relabeled = {**item, "labels": [{"name": name} for name in (labels | added) - removed]}
    bot_managed = AUTO_PRIORITY in labels or not priority_set_by_person(timeline)
    priority = automatic_priority(relabeled, now, held_apps) if bot_managed else None
    if priority:
        added |= {priority} - labels
        removed |= priorities - {priority}
    elif len(priorities) > 1:
        chosen = min(priorities)
        for event in reversed(timeline):
            if event.get("event") == "labeled" and event.get("label", {}).get("name") in priorities:
                chosen = event["label"]["name"]
                break
        removed |= priorities - {chosen}
    if ((labels | added) - removed) & STALE_EXEMPT:
        removed |= labels & {"stale"}
    return added, removed


def api(repo, path, *args, paginated=False):
    command = ["gh", "api", f"repos/{repo}/{path}", *args]
    if paginated:
        command += ["--paginate", "--slurp"]
    output = subprocess.run(command, check=True, capture_output=True, text=True).stdout
    result = json.loads(output) if output.strip() else None
    return [item for page in result for item in page] if paginated else result


def sync_labels(repo, catalog):
    existing = {label["name"]: label for label in api(repo, "labels?per_page=100", paginated=True)}
    if "enhancement" in existing and "feature" not in existing and "feature" in catalog["labels"]:
        existing["feature"] = api(repo, "labels/enhancement", "--method", "PATCH", "-f", "new_name=feature")
    for name, definition in catalog["labels"].items():
        current = existing.get(name)
        if (current and current["color"].lower() == definition["color"].lower()
                and current["description"] == definition["description"]):
            continue
        path = "labels/" + quote(name, safe="") if current else "labels"
        args = ["--method", "PATCH" if current else "POST", "-f", f'name={name}',
                "-f", f'color={definition["color"]}', "-f", f'description={definition["description"]}']
        api(repo, path, *args)
        print(f"Updated label: {name}")
    for name in catalog["retired"]:
        if name in existing:
            api(repo, "labels/" + quote(name, safe=""), "--method", "DELETE")
            print(f"Removed label: {name}")


def reconcile_issue(repo, item, patches_list, held_apps, now):
    if "bot-wrong" in label_names(item):
        return
    regression = reported_regression(item, patches_list)
    timeline = []
    if item["state"] == "open":
        priorities = label_names(item) & PRIORITIES
        scored = automatic_priority(item, now, held_apps)
        if regression is not None or len(priorities) > 1 or (scored and {scored} != priorities):
            timeline = api(repo, f'issues/{item["number"]}/timeline?per_page=100', paginated=True)
    added, removed = automatic_changes(item, regression, timeline, now, held_apps)
    if not added and not removed:
        return
    number = item["number"]
    if added:
        args = ["--method", "POST"]
        for label in sorted(added):
            args.extend(("-f", f"labels[]={label}"))
        api(repo, f"issues/{number}/labels", *args)
    for label in sorted(removed):
        try:
            api(repo, f"issues/{number}/labels/{quote(label, safe='')}", "--method", "DELETE")
        except subprocess.CalledProcessError:
            remaining = api(repo, f"issues/{number}/labels?per_page=100", paginated=True)
            if any(item["name"] == label for item in remaining):
                raise
    print(f"#{number}: added {sorted(added)}, removed {sorted(removed)}")


def reconcile_discussions(repo):
    command = ["bash", ".github/actions/triage/discussion.sh"]
    env = {**os.environ, "REPO": repo}
    output = subprocess.run([*command, "list", "app-requests"], env=env, check=True, capture_output=True, text=True)
    for item in json.loads(output.stdout):
        if item["state"] != "CLOSED" or "bot-wrong" in label_names(item):
            continue
        removed = label_names(item) & TEMPORARY
        if removed:
            subprocess.run([*command, "remove-labels", str(item["number"]), *sorted(removed)], env=env, check=True)
            print(f'Discussion #{item["number"]}: removed {sorted(removed)}')


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("command", choices=("sync", "event", "open", "sweep"))
    parser.add_argument("--catalog", type=Path, default=Path(".github/labels.json"))
    parser.add_argument("--patches-list", type=Path, default=Path("patches-list.json"))
    args = parser.parse_args()
    repo = os.environ["GITHUB_REPOSITORY"]
    if args.command == "sync":
        sync_labels(repo, json.loads(args.catalog.read_text()))
        return
    patches_list = json.loads(args.patches_list.read_text())
    held_apps = app_names(patches_list, HELD_UPDATE_PACKAGES)
    now = datetime.now(timezone.utc)
    if args.command == "event":
        event = json.loads(Path(os.environ["GITHUB_EVENT_PATH"]).read_text())
        number = (event.get("issue") or event.get("pull_request"))["number"]
        reconcile_issue(repo, api(repo, f"issues/{number}"), patches_list, held_apps, now)
        return
    state = "open" if args.command == "open" else "all"
    for item in api(repo, f"issues?state={state}&per_page=100", paginated=True):
        reconcile_issue(repo, item, patches_list, held_apps, now)
    if args.command == "sweep":
        reconcile_discussions(repo)


if __name__ == "__main__":
    main()
