from datetime import datetime, timedelta, timezone

from issue_timeouts import EXEMPT_LABELS, NEEDS_INFO_TIMEOUT, needs_info_since, timed_out
from replies import REPLIES

NOW = datetime(2026, 12, 6, 12, tzinfo=timezone.utc)
LIMIT = NEEDS_INFO_TIMEOUT


def issue(labeled, *labels, comments=(), events=None):
    return {"number": 1, "author": "reporter", "labels": [{"name": name} for name in ("needs info", *labels)],
            "labelEvents": events if events is not None else [{"label": "needs info", "createdAt": labeled.isoformat()}],
            "comments": list(comments)}


def comment(author, when):
    return {"author": author, "createdAt": when.isoformat()}


assert timed_out(issue(NOW - LIMIT), NOW)
assert not timed_out(issue(NOW - LIMIT + timedelta(seconds=1)), NOW)
assert timed_out(issue(NOW - timedelta(days=40)), NOW)
print("Three-day clock starts at the label")

busy = [comment("developer", NOW - timedelta(days=1)), comment("github-actions[bot]", NOW),
        comment("other", NOW - timedelta(hours=1))]
assert timed_out(issue(NOW - LIMIT, comments=busy), NOW)
print("Owner, bot and bystander comments do not restart the clock")

assert not timed_out(issue(NOW - timedelta(days=5), comments=[comment("reporter", NOW - timedelta(days=1))]), NOW)
assert timed_out(issue(NOW - timedelta(days=5), comments=[comment("reporter", NOW - timedelta(days=6))]), NOW)
print("Only a reporter reply after the label stops the close")

relabeled = [{"label": "needs info", "createdAt": (NOW - timedelta(days=9)).isoformat()},
             {"label": "bug", "createdAt": (NOW - timedelta(days=1)).isoformat()},
             {"label": "needs info", "createdAt": (NOW - timedelta(days=2)).isoformat()}]
assert needs_info_since(issue(NOW, events=relabeled)) == NOW - timedelta(days=2)
assert not timed_out(issue(NOW, events=relabeled), NOW)
assert not timed_out(issue(NOW, events=[]), NOW)
print("The latest needs info label sets the clock")

for label in ("P0", "P1", "confirmed", "in progress", "upstream", "regression"):
    assert label not in EXEMPT_LABELS
    assert timed_out(issue(NOW - LIMIT, label), NOW)
for label in EXEMPT_LABELS:
    assert not timed_out(issue(NOW - LIMIT, label), NOW)
unlabeled = issue(NOW - LIMIT)
unlabeled["labels"] = []
assert not timed_out(unlabeled, NOW)
assert "within 3 days" in REPLIES["issue-needs-info-closed"]()
print("Priority labels no longer protect a needs info issue")
