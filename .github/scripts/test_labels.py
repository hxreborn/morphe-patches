import json
import subprocess
import tempfile
from datetime import datetime, timezone
from pathlib import Path
from types import SimpleNamespace
from unittest.mock import patch

import labels
from issue_comment import closed_issue_reply, timestamp

PATCHES = {"patches": [{"compatiblePackages": [
    {"name": "One", "targets": [{"version": "1.0"}]},
    {"name": "Two", "targets": [{"version": "2.0"}]},
]}]}


NOW = datetime(2026, 12, 16, tzinfo=timezone.utc)
HELD = {"BeReal", "Coddy", "KWGT", "MovieBox", "MovieBox TV", "Poe"}


def issue(*names, body="", state="open", user_type="User", **extra):
    return {"number": 9, "state": state, "body": body, "labels": [{"name": name} for name in names],
            "user": {"type": user_type}, "created_at": "2026-12-16T00:00:00Z", **extra}


def report(symptom, previous="I have not checked", app="One 1.0"):
    return (f"### App and version\n\n{app}\n\n### What does not work\n\n{symptom}\n\n"
            f"### Did this work before\n\n{previous}")


def event(name, action="labeled", actor_type="User"):
    return {"event": action, "label": {"name": name}, "actor": {"type": actor_type}}


assert labels.reported_regression(issue("bug", body=report("The patch has no visible effect", previous=labels.REGRESSION_ANSWER)), PATCHES) is True
assert labels.reported_regression(issue("bug", body=report("The patch has no visible effect", previous=labels.REGRESSION_ANSWER, app="Two 2.0")), PATCHES) is True
assert labels.reported_regression(issue("bug", body=report("The patch has no visible effect", previous="No, it has never worked for me")), PATCHES) is False
assert labels.reported_regression(issue("bug", body=report("The patch has no visible effect", app="One 9.0")), PATCHES) is None
assert labels.reported_regression(issue("bug", body=report("The patch has no visible effect", app="Unknown 1.0")), PATCHES) is None
assert labels.reported_regression(issue("bug", body=report("The patch has no visible effect", app="One 10")), PATCHES) is None
assert labels.reported_regression(issue("bug", "untargeted version", body=report("The patch has no visible effect")), PATCHES) is None
assert labels.reported_regression(issue("bug", "needs info", body=report("The patch has no visible effect")), PATCHES) is None
assert labels.reported_regression(issue("app-update", user_type="Bot"), PATCHES) is None
assert labels.reported_regression(issue("bug", pull_request={"url": "example"}), PATCHES) is None
assert labels.reported_regression(issue("bug", body=report("The patch has no visible effect") + "\n\n### Does the unpatched app do the same thing\n\nThe unpatched app fails the same way"), PATCHES) is None
print("Per-app regression evidence passes")

for names, body, expected in [(("bug",), report("The app will not open at all"), {"P1"}),
                              (("bug",), report("The app opens, then crashes"), {"P1"}),
                              (("bug",), report("The patch has no visible effect", previous=labels.REGRESSION_ANSWER), {"P1", "regression"}),
                              (("bug",), report("The patch has no visible effect"), {"P2"}),
                              (("enhancement",), "### Priority\n\nP0\n\nurgent", {"P2"}),
                              (("app-update",), "Please update this app", {"P2"})]:
    item = issue(*names, body=body)
    assert labels.automatic_changes(item, labels.reported_regression(item, PATCHES), [], NOW, HELD) == (expected, set())
owner = {"author_association": "OWNER"}
for kind, expected in (("bug", "P1"), ("feature", "P2"), ("enhancement", "P2"), ("app-update", "P2")):
    item = issue(kind, **owner)
    assert labels.automatic_changes(item, None, [], NOW, HELD) == ({expected}, set())
    assert labels.automatic_changes(item, None, [event("P3", "unlabeled")], NOW, HELD) == (set(), set())
for item in (issue("bug", state="closed", **owner), issue("bug", pull_request={"url": "example"}, **owner),
             issue("bug", "bot-wrong", **owner)):
    assert labels.automatic_changes(item, None, [], NOW, HELD) == (set(), set())
assert labels.automatic_changes(issue("feature", "P3", **owner), None, [event("P3")], NOW, HELD) == (set(), set())
assert labels.automatic_changes(issue("bug", user_type="Bot", **owner), None, [], NOW, HELD) == ({"P1"}, set())
assert labels.automatic_changes(issue("feature", author_association="MEMBER"), None, [], NOW, HELD) == ({"P2"}, set())
assert labels.automatic_changes(issue("bug", "stale", **owner), True, [], NOW, HELD) == ({"P1", "regression"}, {"stale"})
for priority in labels.PRIORITIES:
    assert labels.automatic_changes(issue(priority), None, [event(priority)], NOW, HELD) == (set(), set())
assert labels.automatic_changes(issue("P1", "P3"), None, [event("P3"), event("P1")], NOW, HELD) == (set(), {"P3"})
assert labels.automatic_changes(issue("P1", "P3"), None, [event("P1"), event("P3")], NOW, HELD) == (set(), {"P1"})
assert labels.automatic_changes(issue("P0", "P1"), None, [event("P1"), event("P0")], NOW, HELD) == (set(), {"P1"})
assert labels.automatic_changes(issue("P3"), None, [event("P1", actor_type="Bot"), event("P3"), event("P1", "unlabeled", "Bot")], NOW, HELD) == (set(), set())
assert labels.automatic_changes(issue("P1"), True, [event("P1"), event("regression", "unlabeled")], NOW, HELD) == (set(), set())
assert labels.automatic_changes(issue("P1", "regression"), False, [event("P1"), event("regression", actor_type="Bot")], NOW, HELD) == (set(), {"regression"})
assert labels.automatic_changes(issue("confirmed", "P1"), None, [event("P1")], NOW, HELD) == (set(), set())
assert labels.automatic_changes(issue("stale", "no-stale"), None, [], NOW, HELD) == ({"P3"}, {"stale"})
assert labels.automatic_changes(issue("stale", "confirmed"), None, [], NOW, HELD) == ({"P2"}, {"stale"})
assert labels.automatic_changes(issue("stale", "P1"), None, [event("P1")], NOW, HELD) == (set(), {"stale"})
assert labels.automatic_changes(issue("bot-wrong", "needs info", state="closed"), None, [], NOW, HELD) == (set(), set())
assert labels.automatic_changes(issue("bug", "P1", "incomplete", "confirmed", "no-stale", *labels.TEMPORARY, state="closed"), None, [], NOW, HELD) == (set(), labels.TEMPORARY)
print("Manual overrides and closure cleanup pass")


def points(*names, **extra):
    return labels.priority_points(issue(*names, **extra), NOW)


assert points("bug") == {"bug": 40}
assert points("app-update") == {"app-update": 30}
assert points("feature") == points("enhancement") == {"feature": 30}
assert points() == {"untyped": 20}
assert points(title="feat(One): Add a toggle") == {"feature": 30}
assert points(title="update(One): Support 2.0") == {"app-update": 30}
assert points("feature", title="bug(One): Fails") == {"feature": 30}
assert points("bug", "regression") == {"bug": 40, "regression": 25}
assert points("bug", body=report("The app will not open at all")) == {"bug": 40, "crash or not working at all": 15}
assert points("bug", body="### What happened\n\nPatching finished, the APK would not install") == {"bug": 40, "crash or not working at all": 15}
for title in ("bug(One): Crashes on launch", "bug(One): Doesn't work at all", "bug(One): Won't open", "bug(One): Fails to patch",
              "bug(One): Crash loop after login", "bug(One): Crashloop on start", "bug(One): Crashes on report export"):
    assert points("bug", title=title) == {"bug": 40, "crash or not working at all": 15}, title
assert points("bug", title="bug(One): Dark mode has no visible effect") == {"bug": 40}
assert points("feature", title="feat(One): Show crash reports") == {"feature": 30}
for title in ("bug(One): Crash reporter dialog has no visible effect", "bug(One): Crashlytics consent shows again"):
    assert points("bug", title=title) == {"bug": 40}, title
assert points("bug", author_association="OWNER") == {"bug": 40, "owner": 20}
assert points("bug", "confirmed") == {"bug": 40, "confirmed": 10}
assert points("feature", reactions={"total_count": 6, "+1": 1, "heart": 1, "-1": 1, "confused": 2, "laugh": 1})["reactions"] == 10
assert points("feature", reactions={"hooray": 1, "rocket": 1})["reactions"] == 10
assert points("feature", reactions={"+1": 9})["reactions"] == 20
assert "reactions" not in points("feature", reactions={"total_count": 4, "-1": 2, "confused": 1, "eyes": 1})
assert points("feature", comments=2)["comments"] == 2
assert points("feature", comments=40)["comments"] == 5
assert "age" not in points("feature", created_at="2026-12-10T00:00:00Z")
assert points("feature", created_at="2026-12-02T00:00:00Z")["age"] == 4
assert points("feature", created_at="2026-01-01T00:00:00Z")["age"] == 6
print("Priority score inputs pass")


def priority(*names, **extra):
    return labels.automatic_priority(issue(*names, **extra), NOW, HELD)


assert priority(comments=5) == "P3"
assert priority(comments=4, reactions={"+1": 1}) == "P3"
assert priority(reactions={"+1": 2}) == "P2"
assert priority("feature") == "P2"
assert priority("feature", comments=4, reactions={"+1": 4}) == "P2"
assert priority("feature", comments=5, reactions={"+1": 4}) == "P1"
assert priority("bug", comments=40, created_at="2026-01-01T00:00:00Z") == "P2"
assert priority("bug", reactions={"+1": 2}) == "P2"
assert priority("bug", reactions={"+1": 3}) == "P1"
assert priority("bug", "regression", body=report("The app opens, then crashes"), comments=4, reactions={"+1": 1}) == "P1"
assert priority("bug", "regression", body=report("The app opens, then crashes"), reactions={"+1": 2}) == "P0"
for name in ("needs info", "incomplete"):
    assert priority("bug", "regression", name, author_association="OWNER") == "P3"
for name in ("untargeted version", "upstream", "other bundle", "server-side"):
    assert priority("bug", name, author_association="OWNER") == "P2"
    assert priority(name) == "P3"
for app in HELD:
    assert priority("app-update", title=f"update({app}): Support 9.9", user_type="Bot", author_association="OWNER") == "P3"
assert priority("app-update", title="update(MovieBox Lite): Support 9.9") == "P2"
assert priority("app-update", "non-dex", title="update(Musicolet): Support 9.9") == "P3"
assert priority("bug", title="bug(MovieBox): Crashes on launch") == "P1"
assert priority("bug", pull_request={"url": "example"}) is None
print("Priority thresholds and overrides pass")

bot_p2 = [event("P2", actor_type="Bot")]
assert labels.automatic_changes(issue("bug", "P2", reactions={"+1": 3}), None, bot_p2, NOW, HELD) == ({"P1"}, {"P2"})
assert labels.automatic_changes(issue("bug", "P2", "needs info"), None, bot_p2, NOW, HELD) == ({"P3"}, {"P2"})
assert labels.automatic_changes(issue("bug", "P2"), None, bot_p2, NOW, HELD) == (set(), set())
assert labels.automatic_changes(issue("bug", "P3", comments=5), None, [*bot_p2, event("P3")], NOW, HELD) == (set(), set())
assert labels.automatic_changes(issue("bug", comments=5), None, [*bot_p2, event("P2", "unlabeled")], NOW, HELD) == (set(), set())
assert labels.automatic_changes(issue("bug", comments=5), None, [{"event": "labeled", "label": {"name": "P2"}, "actor": None}], NOW, HELD) == (set(), set())
assert labels.automatic_changes(issue("bug", "P2", "P3"), None, [*bot_p2, event("P3", actor_type="Bot")], NOW, HELD) == (set(), {"P3"})
assert labels.automatic_changes(issue("bug", "P1", state="closed"), None, bot_p2, NOW, HELD) == (set(), set())
person_p3 = [event("P3")]
assert labels.automatic_changes(issue("bug", "P3", "auto priority"), None, person_p3, NOW, HELD) == ({"P2"}, {"P3"})
assert labels.automatic_changes(issue("bug", "auto priority"), None, [*person_p3, event("P3", "unlabeled")], NOW, HELD) == ({"P2"}, set())
assert labels.automatic_changes(issue("bug", "P2", "auto priority"), None, person_p3, NOW, HELD) == (set(), set())
print("Automatic priorities defer to people")

held_patches = {"patches": [{"compatiblePackages": [
    {"name": "BeReal", "packageName": "com.bereal.ft"},
    {"name": "Other", "packageName": "com.example.other"},
]}, {"compatiblePackages": None}]}
assert labels.app_names(held_patches, labels.HELD_UPDATE_PACKAGES) == {"BeReal"}
print("Held update apps resolve from package names")

calls = []
existing = [{"name": "bug", "color": "d73a4a", "description": "Old description"},
            {"name": "dependencies", "color": "0366d6", "description": "Old dependency label"},
            {"name": "custom", "color": "ffffff", "description": "Keep this label"}]


def fake_api(repo, path, *args, paginated=False):
    assert repo == "example/repo"
    if path == "labels?per_page=100":
        assert paginated
        return existing
    calls.append((path, args))
    if path == "labels/enhancement":
        return {**existing[0], "name": "feature"}
    return None


labels.api = fake_api
catalog = {"labels": {"bug": {"color": "D73A4A", "description": "New description"},
                      "P0": {"color": "B60205", "description": "Urgent"}},
           "retired": ["dependencies", "missing"]}
labels.sync_labels("example/repo", catalog)
assert [(path, args[1]) for path, args in calls] == [("labels/bug", "PATCH"), ("labels", "POST"), ("labels/dependencies", "DELETE")]
existing[:] = [{"name": name, **definition} for name, definition in catalog["labels"].items()]
calls.clear()
labels.sync_labels("example/repo", catalog)
assert calls == []
existing[:] = [{"name": "enhancement", "color": "123456", "description": "Feature"}]
labels.sync_labels("example/repo", {"labels": {"feature": {"color": "123456", "description": "Feature"}}, "retired": []})
assert calls == [("labels/enhancement", ("--method", "PATCH", "-f", "new_name=feature"))]
calls.clear()
print("Label synchronization and idempotence pass")


def live_api(repo, path, *args, paginated=False):
    assert repo == "example/repo"
    if path == "issues/9/timeline?per_page=100":
        assert paginated
        return []
    calls.append((path, args))
    return None


labels.api = live_api
with patch.object(labels, "api", return_value=[event("P2", "unlabeled")]) as request:
    labels.reconcile_issue("example/repo", issue("feature", **owner), PATCHES, HELD, NOW)
    request.assert_called_once_with("example/repo", "issues/9/timeline?per_page=100", paginated=True)
with patch.object(labels, "api") as request:
    labels.reconcile_issue("example/repo", issue("feature", "P2"), PATCHES, HELD, NOW)
    request.assert_not_called()
with patch.object(labels, "api", return_value=[event("P3")]) as request:
    labels.reconcile_issue("example/repo", issue("feature", "P3"), PATCHES, HELD, NOW)
    request.assert_called_once_with("example/repo", "issues/9/timeline?per_page=100", paginated=True)
labels.reconcile_issue("example/repo", issue("bug", body=report("The patch has no visible effect", previous=labels.REGRESSION_ANSWER)), PATCHES, HELD, NOW)
assert calls == [("issues/9/labels", ("--method", "POST", "-f", "labels[]=P1", "-f", "labels[]=regression"))]
calls.clear()
labels.reconcile_issue("example/repo", issue("feature", pull_request={"url": "example"}), PATCHES, HELD, NOW)
assert calls == []
labels.reconcile_issue("example/repo", issue("in pre-release", "bug", state="closed"), PATCHES, HELD, NOW)
assert calls == [("issues/9/labels/in%20pre-release", ("--method", "DELETE"))]
print("Issue label mutations pass")

with tempfile.TemporaryDirectory() as directory:
    event_path = Path(directory) / "event.json"
    event_path.write_text(json.dumps({"action": "closed", "number": 9, "pull_request": {"number": 9}}))
    with patch.dict(labels.os.environ, GITHUB_REPOSITORY="example/repo", GITHUB_EVENT_PATH=str(event_path)), \
            patch.object(labels.sys, "argv", ["labels.py", "event"]), \
            patch.object(labels, "api", side_effect=[issue("in progress", state="closed"), None]) as request:
        labels.main()
    assert [call.args for call in request.call_args_list] == [
        ("example/repo", "issues/9"),
        ("example/repo", "issues/9/labels/in%20progress", "--method", "DELETE"),
    ]
print("Closed pull request event removes temporary labels")

with tempfile.TemporaryDirectory() as directory:
    event_path = Path(directory) / "event.json"
    event_path.write_text(json.dumps({"action": "opened", "issue": {"number": 9}}))
    with patch.dict(labels.os.environ, GITHUB_REPOSITORY="example/repo", GITHUB_EVENT_PATH=str(event_path)), \
            patch.object(labels.sys, "argv", ["labels.py", "event"]), \
            patch.object(labels, "api", side_effect=[issue("bug", title="bug(One): Crashes on launch"), [], None]) as request:
        labels.main()
    assert [call.args for call in request.call_args_list] == [
        ("example/repo", "issues/9"),
        ("example/repo", "issues/9/timeline?per_page=100"),
        ("example/repo", "issues/9/labels", "--method", "POST", "-f", "labels[]=P1"),
    ]
print("Opened issue event assigns a priority")

with patch.dict(labels.os.environ, GITHUB_REPOSITORY="example/repo"), \
        patch.object(labels.sys, "argv", ["labels.py", "open"]), \
        patch.object(labels, "reconcile_discussions") as discussions, \
        patch.object(labels, "api", side_effect=[[issue("feature"), issue("bug", pull_request={"url": "example"})], [], None]) as request:
    labels.main()
assert [call.args for call in request.call_args_list] == [
    ("example/repo", "issues?state=open&per_page=100"),
    ("example/repo", "issues/9/timeline?per_page=100"),
    ("example/repo", "issues/9/labels", "--method", "POST", "-f", "labels[]=P2"),
]
discussions.assert_not_called()
print("Open issue pass skips closed issues and discussions")

removal_error = subprocess.CalledProcessError(1, ["gh", "api"], stderr="Label removal failed")
remaining_labels = []
read_error = None


def failed_removal_api(repo, path, *args, paginated=False):
    assert repo == "example/repo"
    calls.append((path, args))
    if path == "issues/9/labels/in%20pre-release":
        assert args == ("--method", "DELETE")
        raise removal_error
    assert path == "issues/9/labels?per_page=100" and paginated
    if read_error:
        raise read_error
    return remaining_labels


labels.api = failed_removal_api
calls.clear()
remaining_labels[:] = [{"name": "bug"}, {"name": "P1"}]
labels.reconcile_issue("example/repo", issue("in pre-release", "bug", "P1", state="closed"), PATCHES, HELD, NOW)
assert calls == [("issues/9/labels/in%20pre-release", ("--method", "DELETE")),
                 ("issues/9/labels?per_page=100", ())]
remaining_labels.append({"name": "in pre-release"})
try:
    labels.reconcile_issue("example/repo", issue("in pre-release", state="closed"), PATCHES, HELD, NOW)
except subprocess.CalledProcessError as error:
    assert error is removal_error
else:
    raise AssertionError("Label removal failure was suppressed while the label was present")
read_error = subprocess.CalledProcessError(1, ["gh", "api"], stderr="Label lookup failed")
try:
    labels.reconcile_issue("example/repo", issue("in pre-release", state="closed"), PATCHES, HELD, NOW)
except subprocess.CalledProcessError as error:
    assert error is read_error
else:
    raise AssertionError("Label lookup failure was suppressed")
print("Concurrent label removal and API failure handling pass")

discussion_calls = []


def run_discussion(command, **kwargs):
    assert kwargs["env"]["REPO"] == "example/repo"
    if command[-2:] == ["list", "app-requests"]:
        items = [issue("needs info", state="CLOSED"), issue("needs info", state="OPEN"),
                 issue("bot-wrong", "needs info", state="CLOSED")]
        return SimpleNamespace(stdout=json.dumps(items))
    discussion_calls.append(command)


original_run = labels.subprocess.run
labels.subprocess.run = run_discussion
labels.reconcile_discussions("example/repo")
assert discussion_calls == [["bash", ".github/actions/triage/discussion.sh", "remove-labels", "9", "needs info"]]
labels.subprocess.run = original_run
print("Closed discussion cleanup passes")

catalog = json.loads(Path(".github/labels.json").read_text())
assert labels.PRIORITIES | {"regression", "confirmed", "no-stale"} <= set(catalog["labels"])
assert not set(catalog["labels"]) & set(catalog["retired"])
for definition in catalog["labels"].values():
    assert len(definition["color"]) == 6 and int(definition["color"], 16) >= 0
    assert 0 < len(definition["description"]) <= 100
print("Label catalog validation passes")

reply = closed_issue_reply(timestamp("2026-11-07T00:00:00Z"), keep_unlocked=True)
assert "will be locked" not in reply
print("Lock exemption reply passes")
