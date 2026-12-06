import json
import sys
from datetime import datetime, timedelta, timezone
from pathlib import Path

from discussion_timeouts import timestamp

NEEDS_INFO_TIMEOUT = timedelta(days=3)
EXEMPT_LABELS = {"bot-wrong", "app-update", "in pre-release", "no-stale"}


def needs_info_since(issue):
    return max((timestamp(event["createdAt"]) for event in issue["labelEvents"]
                if event["label"] == "needs info"), default=None)


def timed_out(issue, now):
    labels = {label["name"] for label in issue["labels"]}
    since = needs_info_since(issue)
    if "needs info" not in labels or labels & EXEMPT_LABELS or since is None or since > now - NEEDS_INFO_TIMEOUT:
        return False
    return not any(comment["author"] == issue["author"] and timestamp(comment["createdAt"]) > since
                   for comment in issue["comments"])


if __name__ == "__main__":
    issues = json.loads(Path(sys.argv[1]).read_text())
    now = datetime.now(timezone.utc)
    for issue in issues:
        if timed_out(issue, now):
            print(issue["number"])
