#!/usr/bin/env python3
"""python3 app_request.py <issue-number> <issue-body-file> <requests.json> <patches-list.json> [bundles.json] [elsewhere-dir] [previous-comment]"""

import hashlib
import json
import os
import re
import sys
from datetime import datetime, timedelta, timezone
from pathlib import Path
from urllib.parse import parse_qs, urlparse

sys.path.insert(0, str(Path(__file__).parent))
from fields import code_span, field, normalize, parse_fields
from replies import ALL_FORMS
from discussion_ai import review as review_discussion

MARKER = "<!-- app-request-bot facts={} -->"
REPO = os.environ.get("GITHUB_REPOSITORY", "")
TITLE_PREFIX = re.compile(r"^\s*(?:\[[^\]]{0,30}\]|app\s*request\b)\s*[:|\-\u2013\u2014\uff1a]?\s*", re.I)
MAX_TITLE = 256
NAME_TYPO_FLOOR = 6
PACKAGE_TYPO_FLOOR = 8
URL = re.compile(r"https?://\S+")
MARKDOWN_LINK = re.compile(r"\[([^\[\]]*)\]\([^)]*\)")
REGISTRY_PAGE = "https://morphe-patches.software/#apps"
REPO_PATH = re.compile(r"[\w.-]+/[\w.-]+")
PACKAGE = re.compile(r"\b[A-Za-z][A-Za-z0-9_]*(?:\.[A-Za-z0-9_]+)+\b")
DOMAIN_ENDINGS = {"com", "net", "org", "io", "ph", "me", "app", "co", "in", "tv", "apk", "xyz", "to"}
NAME_NOISE = {"app", "android", "apk", "for", "the"}
EDITION_WORDS = {"pro", "premium", "lite", "free", "paid", "plus", "full", "donate", "unlocked", "key", "adfree", "gold",
                 "vip", "prime", "ad", "no", "ads"}
GENERIC_APP_WORDS = {"movies", "music", "player", "reader", "video", "videos", "radio", "calendar", "camera", "editor",
                     "browser", "launcher", "manager", "notes", "photo", "photos", "scanner", "tracker", "weather",
                     "messenger", "keyboard", "books", "ebook", "stream", "streaming", "mobile", "maps", "translate",
                     "dictionary"}
REQUEST_BOILERPLATE = re.compile(r"\[[^\]]*request[^\]]*\]|\b(feat|feature|bug|request|app request|new app|patch request|"
                                 r"patch|unlock(ing)?|add|support for|please|premium|pro|for)\b|[\[\]():]", re.I)
LOGIN = re.compile(r"[A-Za-z0-9-]+")
BUG_TITLE = re.compile(r"\W*(bug|not working|broken|crash)", re.I)
POSTED_LINK = re.compile(r"\[([\w.-]+/[\w.-]+)#(\d+)\]\(https://github\.com/")
STORE_QUERY = {"play.google.com": "id", "h5-api.aoneroom.com": "p"}
MAX_LISTED = 5
QUIET_DAYS = 14
OPEN_LIMIT = 3
EXEMPT_ASSOCIATIONS = {"OWNER", "MEMBER", "COLLABORATOR"}
CHECKBOX = re.compile(r"^\s*[-*]\s+\[([ xX])\]", re.M)
FEATURE_SEPARATOR = re.compile(r"[\n,;]|\band\b|^\s*[-*\u2022]\s*", re.I | re.M)
FEATURE_FILLER = {"the", "a", "an", "of", "to", "for", "and", "all", "in", "on", "my", "app", "game", "feature",
                  "features", "please", "option", "hide", "remove", "block", "disable", "stop", "no", "unlock",
                  "enable", "add", "get", "skip", "free", "thank", "thanks", "you"}
FEATURE_SYNONYMS = {"analytic": "tracking", "telemetry": "tracking", "tracker": "tracking", "advert": "ad",
                    "advertisement": "ad"}
MAX_FEATURE_WORDS = 6
KEPT_OPEN_FOR_LACKING = "This request is kept open for those."
PLATFORM_FIELD = "Where the app runs"
CATEGORY_FIELD = "App category"
WANTS_FIELD = "What you want"
DECLINED_CATEGORIES = {
    normalize("Movies and series streaming"): "movie and series apps",
    normalize("Exam preparation"): "exam preparation apps",
}
UNLIKELY_OPTIONS = (
    (PLATFORM_FIELD, normalize("Android TV"), "tv-app", "Android TV apps"),
    (PLATFORM_FIELD, normalize("Android Auto"), "android-auto", "Android Auto apps"),
    (WANTS_FIELD, normalize("Region restriction"), "region", "region unlocks"),
)


def is_package(text):
    parts = text.split(".")
    return bool(PACKAGE.fullmatch(text)) and not (len(parts) == 2 and parts[1].lower() in DOMAIN_ENDINGS)


def store_package(url):
    try:
        parts = urlparse(url)
    except ValueError:
        return ""
    value = parse_qs(parts.query).get(STORE_QUERY.get(parts.hostname), [""])[0]
    linked = PACKAGE.match(value)
    return linked.group(0) if linked else ""


def find_package(body):
    fields = parse_fields(body)
    declared = field(fields, "Package name", "Package").strip().strip("`").strip()
    if is_package(declared):
        return declared
    return next(filter(None, map(store_package, URL.findall(field(fields, "App")))), "")


def name_words(raw):
    raw = re.split(r"[,(:]| - ", URL.sub(" ", raw), maxsplit=1)[0]
    return [w for w in map(normalize, re.findall(r"\w+", raw)) if w and w not in NAME_NOISE]


def comparable_name(raw):
    return "".join(name_words(raw))


def app_name(body, title=""):
    return comparable_name(field(parse_fields(body), "App") or TITLE_PREFIX.sub("", title))


def requested_words(body, title=""):
    for raw in (field(parse_fields(body), "App"), TITLE_PREFIX.sub("", title)):
        words = [w for w in name_words(raw) if w not in EDITION_WORDS]
        if any(w not in GENERIC_APP_WORDS for w in words):
            return words
    return []


def same_word(a, b, typo_floor=None):
    short, long = sorted((a, b), key=len)
    if typo_floor is not None and len(short) < typo_floor:
        return False
    if a == b or (len(long) - len(short) == 1 and long.startswith(short) and long[-1] != "s"):
        return True
    if typo_floor is None or len(long) - len(short) > 1:
        return False
    i = next((k for k, (x, y) in enumerate(zip(a, b)) if x != y), len(short))
    if len(a) == len(b):
        return len(a) - i > 2 and a[i + 1:] == b[i + 1:]
    return long[i + 1:] == short[i:]


def looks_like(supported_name, supported_package, name, package):
    ours = comparable_name(supported_name)
    if ours == name:
        return supported_package != package
    return same_word(ours, name, NAME_TYPO_FLOOR) or bool(package) and same_word(
        supported_package, package, PACKAGE_TYPO_FLOOR)


def brand_at(words):
    return next((i for i, w in enumerate(words) if w not in GENERIC_APP_WORDS), None)


def names_same_app(other, package, ours):
    title = str(other.get("title") or "")
    if BUG_TITLE.match(title) or any("bug" in str(label).lower() for label in other.get("labels") or []):
        return False
    text = f"{title} {other.get('body') or ''}".lower()
    if package and re.search(rf"(?<![\w.]){re.escape(package.lower())}(?!\.?\w)", text):
        return True
    theirs = [w for w in map(normalize, re.findall(r"\w+", REQUEST_BOILERPLATE.sub(" ", title)))
              if w and w not in NAME_NOISE | EDITION_WORDS]
    i, j = brand_at(ours), brand_at(theirs)
    if i is None or j is None or len(ours[i]) < 5 or not same_word(ours[i], theirs[j]):
        return False
    following = ours[i + 1:i + 2] + theirs[j + 1:j + 2]
    return len(following) < 2 or same_word(*following)


def cross_posts(registry, package, ours, elsewhere, previous=""):
    listed = {str(b.get("repo")).lower() for b in registry["bundles"] if isinstance(b, dict)}
    owner = REPO.split("/")[0].lower()
    kept = {(repo, int(number)) for repo, number in POSTED_LINK.findall(previous)}
    kept |= {(o["repo"], o["number"]) for o in elsewhere
             if isinstance(o, dict) and REPO_PATH.fullmatch(str(o.get("repo"))) and isinstance(o.get("number"), int)
             and names_same_app(o, package, ours)}
    return sorted((repo, number) for repo, number in kept
                  if repo.lower() in listed and repo.split("/")[0].lower() != owner)


def shown_name(body):
    raw = URL.sub(" ", MARKDOWN_LINK.sub(r"\1", field(parse_fields(body), "App")))
    return next(iter(raw.splitlines()), "").strip(" \t,;:|`-\u2013\u2014")


def canonical_title(title, body):
    rest = TITLE_PREFIX.sub("", title).strip() or shown_name(body) or find_package(body)
    return rest[:MAX_TITLE] if rest else title


def supported_apps(patches_list):
    return {
        package["packageName"].lower(): package["name"]
        for patch in patches_list["patches"]
        for package in patch.get("compatiblePackages") or []
    }


def discussed_recently(issue, now):
    cutoff = now - timedelta(days=QUIET_DAYS)
    return any(
        (post.get("author") or {}).get("login") != "github-actions"
        and datetime.fromisoformat(post["createdAt"].replace("Z", "+00:00")) > cutoff
        for comment in issue.get("comments") or []
        for post in [comment, *(comment.get("replies") or [])]
    )


def link(issue):
    return f"#{issue['number']}"


def listed_bundles(registry, package):
    return sorted(
        (b for b in registry["bundles"]
         if isinstance(b, dict) and REPO_PATH.fullmatch(str(b.get("repo"))) and b["repo"].lower() != REPO.lower()
         and isinstance(b.get("targetApps"), list) and package in b["targetApps"]),
        key=lambda b: -b["stars"] if isinstance(b.get("stars"), int) else 0,
    )


def bundle_name(bundle):
    return re.sub(r"[^A-Za-z0-9 .'+&-]", "", str(bundle.get("name") or ""))[:60].strip() or bundle["repo"]


def feature_words(text):
    words = {normalize(w) for w in re.findall(r"\w+", text)}
    singular = {w[:-1] if len(w) > 3 and w.endswith("s") else w for w in words if w and w not in FEATURE_FILLER}
    return {FEATURE_SYNONYMS.get(w, w) for w in singular}


def requested_features(body):
    lines = field(parse_fields(body), "Requested features").splitlines()
    candidates = []
    for line in lines:
        if re.search(r"<img\b|<video\b|!\[|https?://", line, re.I):
            continue
        if len(line.split()) > MAX_FEATURE_WORDS:
            continue
        candidates.append(line)
    items = (" ".join(item.split()) for line in candidates for item in FEATURE_SEPARATOR.split(line))
    return [item for item in items if feature_words(item) and len(item.split()) <= MAX_FEATURE_WORDS
            and not item.endswith(":") and not re.search(r"[<>]", item)]


def bundle_patch_names(registry, bundle, package):
    compatibilities = registry.get("compatibilities")
    if not isinstance(compatibilities, list):
        return []
    names = []
    for patch in bundle.get("patches") or []:
        key = patch.get("compatiblePackagesKey") if isinstance(patch, dict) else None
        packages = compatibilities[key] if isinstance(key, int) and 0 <= key < len(compatibilities) else []
        if any(isinstance(p, dict) and p.get("packageName") == package for p in packages or []):
            names.append(str(patch.get("name") or ""))
    return names


def features_no_bundle_has(body, registry, bundles, package):
    patched = [words for b in bundles for words in map(feature_words, bundle_patch_names(registry, b, package)) if words]
    if not patched:
        return []
    return [item for item in requested_features(body) if not any(words <= feature_words(item) for words in patched)]


def author(issue):
    return (issue.get("author") or {}).get("login") or ""


def missing_form_parts(body):
    fields = parse_fields(body)
    missing = [f"the {name} field" for name in ("App", "Requested features") if not field(fields, name)]
    boxes = CHECKBOX.findall(field(fields, "Acknowledgements"))
    if not boxes or " " in boxes:
        missing.append("the checked acknowledgements")
    return missing


def chosen_options(fields, name):
    return {normalize(option) for option in field(fields, name).split(",") if normalize(option)}


def has_new_form_fields(fields):
    return any(field(fields, name) for name in (PLATFORM_FIELD, CATEGORY_FIELD, WANTS_FIELD))


def declined_category(fields):
    return next((phrase for key, phrase in DECLINED_CATEGORIES.items() if key in chosen_options(fields, CATEGORY_FIELD)), "")


def unlikely_options(fields):
    return [(label, phrase) for name, key, label, phrase in UNLIKELY_OPTIONS if key in chosen_options(fields, name)]


def joined_with_and(items):
    return f"{', '.join(items[:-1])} and {items[-1]}" if len(items) > 1 else items[0]


def open_requests_at_limit(this, requests):
    login = author(this)
    others = [r for r in requests if login and r is not this and r["state"] == "OPEN" and author(r) == login]
    return sorted(others, key=lambda r: r["number"]) if len(others) >= OPEN_LIMIT else []


def decide(number, body, requests, patches_list, registry=None, title="", now=None, elsewhere=(), previous="",
           enforce_limit=False, ai_review=None, ai_marker=""):
    package = find_package(body)
    name = app_name(body, title)
    supported = supported_apps(patches_list)
    earlier = sorted((r for r in requests if r["number"] < number), key=lambda r: r["number"])
    same_package = [r for r in earlier if package and find_package(r["body"] or "").lower() == package.lower()]
    open_same = [r for r in same_package if r["state"] == "OPEN"]
    verdict, reason, duplicate_of, labels, lines = "pass", "", 0, [], []

    if package and package.lower() in supported:
        verdict, reason = "close", "completed"
        app = supported[package.lower()]
        lines.append(
            f"{app} (`{package}`) is already supported. This discussion is now closed. "
            f"For anything else about {app}, open an issue:\n\n{ALL_FORMS}"
        )
    elif open_same:
        canonical = open_same[0]
        verdict, reason, duplicate_of = "close", "duplicate", canonical["number"]
        lines.append(
            f"Thanks for the request! {link(canonical)} already asks for `{package}`, so this discussion is now "
            f"closed as a duplicate. Please upvote {link(canonical)} instead."
        )
    elif same_package:
        prior = same_package[-1]
        verdict, labels = "flag", ["duplicate"]
        lines.append(
            f"{link(prior)} already asked for `{package}` and was closed. Please reply here with what this request adds."
        )

    this = next((r for r in requests if r["number"] == number), {})
    missing = missing_form_parts(body)
    if verdict == "pass" and missing and this.get("association") not in EXEMPT_ASSOCIATIONS:
        verdict, reason, labels = "close", "no form", ["app request"]
        parts = f"{', '.join(missing[:-1])} and {missing[-1]}" if len(missing) > 1 else missing[0]
        lines.append(
            f"This request didn't use the app request form, so it's missing {parts}. "
            "This discussion is now closed and locked. Please open a new request with the form:\n\n"
            f"https://github.com/{REPO}/discussions/new?category=app-requests"
        )

    fields = parse_fields(body)
    declined = declined_category(fields)
    if declined and verdict != "close" and this.get("association") not in EXEMPT_ASSOCIATIONS:
        verdict, reason, duplicate_of, labels = "close", "not planned", 0, []
        lines = [f"Requests for {declined} aren't being taken for now. This discussion is now closed and locked."]

    unlikely = unlikely_options(fields)
    if unlikely and verdict != "close":
        verdict = "flag"
        labels += [label for label, _ in unlikely if label not in labels]
        lines.append(
            f"Requests for {joined_with_and([phrase for _, phrase in unlikely])} are unlikely to be taken on. "
            "This request is kept open."
        )

    if not package and has_new_form_fields(fields) and verdict != "close":
        verdict = "flag"
        if "needs info" not in labels:
            labels.append("needs info")
        lines.append(
            "No valid Android package name was found in the package name field or the app link. "
            "It's the text after `id=` in the Play Store link, such as `com.example.app`."
        )

    if verdict == "close" and discussed_recently(this, now or datetime.now(timezone.utc)):
        verdict, reason, duplicate_of, labels, lines = "hold", "", 0, [], []

    open_by_author = open_requests_at_limit(this, requests) if enforce_limit and verdict != "close" else []
    if open_by_author:
        verdict, reason, duplicate_of, labels = "close", "not planned", 0, []
        rows = [f"- [#{r['number']}](https://redirect.github.com/{REPO}/discussions/{r['number']}) "
                f"{code_span(r.get('title') or '')}" for r in open_by_author]
        lines = [f"You have {len(rows)} app requests open, the maximum per person:\n\n"
                 + "\n".join(rows)
                 + "\n\nThis discussion is now closed. To request this app again, either:\n\n"
                 "- close one of the requests above\n- wait until one of them is added or rejected"]

    if verdict == "pass" and name:
        lookalikes = [r for r in earlier if r["state"] == "OPEN" and r not in same_package
                      and app_name(r["body"] or "", r.get("title", "")) == name]
        lookalikes += [{"number": 0, "name": n} for p, n in supported.items()
                       if looks_like(n, p, name, (package or "").lower())]
        if lookalikes:
            verdict = "flag"
            if "duplicate" not in labels:
                labels.append("duplicate")
            apps = " or ".join(r["name"] for r in lookalikes if not r["number"])
            request_links = " or ".join(link(r) for r in lookalikes if r["number"])
            if apps:
                lines.append(
                    f"This looks like {apps}, which this bundle already supports. If it's a different app, edit this "
                    f"request and add its package name.\n\nIf it's {apps}, open an issue instead:\n\n{ALL_FORMS}"
                )
            if request_links:
                lines.append(
                    f"This looks like the app requested in {request_links}. If it's a different app, edit this request and "
                    f"add its package name. If it's the same app, please upvote {request_links} instead."
                )

    bundles, lacking = [], []
    if package and verdict in ("pass", "flag") and registry:
        bundles = listed_bundles(registry, package)
        if bundles:
            host = {"github": "https://github.com", "gitlab": "https://gitlab.com"}
            rows = [
                f"- [{bundle_name(b)}]({host.get(b.get('source'), host['github'])}/{b['repo']})"
                for b in bundles[:MAX_LISTED]
            ]
            if len(bundles) > MAX_LISTED:
                rows.append(f"- [{len(bundles) - MAX_LISTED} more]({REGISTRY_PAGE})")
            if verdict == "pass":
                verdict = "flag"
            checks_features = not previous or KEPT_OPEN_FOR_LACKING in previous
            patched_names = [name for bundle in bundles for name in bundle_patch_names(registry, bundle, package)]
            lacking = [item for item in ai_review["uncovered"]
                       if not any(feature_words(item) <= feature_words(name) for name in patched_names)] if ai_review else \
                (features_no_bundle_has(body, registry, bundles, package) if checks_features else [])
            reported_broken = bool(ai_review and ai_review["reported_broken"])
            wanted = ("other bundle",) if lacking or reported_broken else ("needs info", "other bundle")
            labels += [label for label in wanted if label not in labels]
            lacking_rows = "\n".join(f"- {code_span(item, 60)}" for item in lacking)
            if reported_broken:
                features = ai_review["features"]
                reported = ", ".join(code_span(item, 60) for item in features)
                lines.append(
                    f"These bundles list patches for `{package}`:\n\n" + "\n".join(rows)
                    + "\n\nThe requester reports that existing patches fail"
                    + (f" for {reported}" if reported else "")
                    + " on the app version they tested. This request is kept open for that reported failure."
                    + (f"\n\nTheir patch lists also do not name coverage for:\n\n{lacking_rows}" if lacking else "")
                )
            elif ai_review and lacking:
                lines.append(
                    f"These bundles list patches for `{package}`:\n\n" + "\n".join(rows)
                    + f"\n\nTheir patch lists do not name coverage for:\n\n{lacking_rows}\n\n"
                    "This request is kept open for those features."
                )
            elif len(bundles) == 1 and lacking:
                lines.append(
                    f"{rows[0][2:]} already patches `{package}`, but it has no patch for:\n\n{lacking_rows}\n\n"
                    f"{KEPT_OPEN_FOR_LACKING} If that bundle doesn't support your app version or a patch "
                    "broke, open an issue on that bundle.\n\nThis doesn't guarantee the request gets picked up."
                )
            elif lacking:
                lines.append(
                    f"These bundles already patch `{package}`:\n\n" + "\n".join(rows)
                    + f"\n\nNone of them has a patch for:\n\n{lacking_rows}\n\n{KEPT_OPEN_FOR_LACKING} "
                    "If they don't support your app version or a patch broke, open an issue on one of them.\n\n"
                    "This doesn't guarantee the request gets picked up."
                )
            elif len(bundles) == 1:
                lines.append(
                    f"{rows[0][2:]} already patches `{package}`. To keep work from being split across bundles, a request "
                    "for an app another bundle covers is kept open only for what that bundle lacks.\n\n"
                    "- **It doesn't support your app version, or a patch broke:** open an issue on that bundle\n"
                    "- **It's missing a feature you need:** reply here and name the feature\n\n"
                    "A reply doesn't guarantee the request gets picked up."
                )
            else:
                lines.append(
                    f"These bundles already patch `{package}`:\n\n" + "\n".join(rows)
                    + "\n\nTo keep work from being split across bundles, a request for an app other bundles cover "
                    "is kept open only for what none of them has.\n\n"
                    "- **They don't support your app version, or a patch broke:** open an issue on one of them\n"
                    "- **None of them has a feature you need:** reply here and name the feature\n\n"
                    "A reply doesn't guarantee the request gets picked up."
                )

    posts = []
    if verdict in ("pass", "flag") and registry:
        posts = cross_posts(registry, package, requested_words(body, title), elsewhere, previous)[:MAX_LISTED]
        if posts:
            verdict = "flag"
            if "other bundle" not in labels:
                labels.append("other bundle")
            refs = ", ".join(f"[{repo}#{number}](https://github.com/{repo}/issues/{number})" for repo, number in posts)
            lines.append(
                f"This app is also requested at {refs}. Keeping one request open helps developers avoid building the "
                "same patches twice.\n\n- **Fine with the other one:** close this discussion\n"
                f"- **Prefer this one:** close {'that one' if len(posts) == 1 else 'the others'} and reply here\n\n"
                "Thanks for helping keep requests in one place!"
            )

    if "needs info" in labels:
        lines.append("This discussion closes after 1 day without a reply.")

    facts = hashlib.sha256(json.dumps([
        package, verdict, reason, duplicate_of, sorted(labels), [b["repo"] for b in bundles], posts,
        *([lacking] if lacking else []), ai_review["reported_broken"] if ai_review else False,
        ai_review["features"] if ai_review else [], ai_marker,
        [r["number"] for r in open_by_author], [line.split("\n")[0] for line in lines if line.startswith("This looks like")],
    ]).encode()).hexdigest()[:12]
    return {
        "package": package,
        "verdict": verdict,
        "facts": facts,
        "reason": reason,
        "duplicate_of": duplicate_of,
        "labels": labels,
        "matches": [b["repo"] for b in bundles],
        "cross_posts": [f"{repo}#{number}" for repo, number in posts],
        "title": canonical_title(title, body),
        "comment": MARKER.format(facts) + ("\n" + ai_marker if ai_marker else "") + "\n" + "\n\n".join(lines) if lines else "",
    }


if __name__ == "__main__":
    number = int(sys.argv[1])
    body = Path(sys.argv[2]).read_text(encoding="utf-8")
    requests = json.loads(Path(sys.argv[3]).read_text(encoding="utf-8"))
    patches_list = json.loads(Path(sys.argv[4]).read_text(encoding="utf-8"))
    registry_path = Path(sys.argv[5]) if len(sys.argv) > 5 else None
    registry = None
    if registry_path and registry_path.is_file():
        try:
            registry = json.loads(registry_path.read_text(encoding="utf-8"))
        except ValueError:
            pass
    if not (isinstance(registry, dict) and isinstance(registry.get("bundles"), list)):
        registry = None
    this = next((r for r in requests if r["number"] == number), {})
    login = author(this)
    posted = Path(sys.argv[6]) / f"{login}.jsonl" if len(sys.argv) > 6 and LOGIN.fullmatch(login) else None
    elsewhere = []
    if posted and posted.is_file():
        elsewhere = [json.loads(line) for line in posted.read_text(encoding="utf-8").splitlines() if line.strip()]
    previous = Path(sys.argv[7]).read_text(encoding="utf-8") if len(sys.argv) > 7 else ""
    enforce_limit = os.environ.get("ACTION") == "created" and os.environ.get("ASSOCIATION") not in EXEMPT_ASSOCIATIONS
    package = find_package(body)
    ai_review, ai_marker = None, ""
    if registry and package and package.lower() not in supported_apps(patches_list):
        bundles = listed_bundles(registry, package)
        if bundles:
            patch_names = [name for bundle in bundles for name in bundle_patch_names(registry, bundle, package)]
            ai_review, ai_marker = review_discussion(body, this, patch_names, previous)
            if os.environ.get("OPENROUTER_API_KEY") and ai_review is None \
                    and field(parse_fields(body), "Requested features") and this.get("commentsComplete", True):
                print(json.dumps({"verdict": "hold"}))
                sys.exit(0)
    print(json.dumps(decide(number, body, requests, patches_list, registry, this.get("title", ""),
                            elsewhere=elsewhere, previous=previous, enforce_limit=enforce_limit,
                            ai_review=ai_review, ai_marker=ai_marker)))
