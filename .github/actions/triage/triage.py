#!/usr/bin/env python3
"""python3 triage.py <issue-body-file> [patches-list.json]"""

import json
import os
import re
import subprocess
import sys
import unicodedata
from pathlib import Path
from urllib.parse import urlparse

sys.path.insert(0, str(Path(__file__).parent))
sys.path.insert(0, str(Path(__file__).parents[2] / "scripts"))
from fields import (asks_for_additional_feature, asks_for_feature, code_span, contradicting_app, field, has_any, has_image, has_media,
                    is_placeholder, normalize, parse_fields, placeholder_answers, thin_answers, word_count)
from versions import BUILD_TAG, compare, prerelease_words, same_variant
from replies import (AIRBRUSH_INCOMPLETE, APK_SOURCES, BROKEN_FORMS, CLOSED_FOOTER, LOG_GUIDE, MOVIEBOX_REPRODUCTION, bundle, closed,
                     code_list, missing, supported_downloads)

MIN_WORDS = 3
CLEAR_WORDS = 8

REPO = os.environ.get("GITHUB_REPOSITORY", "")
NEW_ISSUE = f"https://github.com/{REPO}/issues/new"

APP_NAME_FIELDS = ("App and version", "App name", "App", "Target app", "App version patched")
APP_VERSION_FIELDS = ("Other version", "App version", "Broken app version", "App version patched",
                      "App and version")
DESCRIPTION_FIELDS = ("Bug description", "What happens", "Describe the bug", "Summary")
STEP_FIELDS = ("Steps to reproduce", "Expected behaviour", "Actual behaviour")
ANSWER_FIELDS = ("Bug description", "Device and Android version", "APK source", "Manager, desktop or CLI version")
LOG_FIELDS = ("Debug log", "Error logs", "Morphe logs", "Logs")
SOURCE_FIELDS = ("APK source", "APK source and type", "APK source and architecture")
BUNDLE_VERSION = r"\d+\.\d+\.\d+(?:-dev\.\d+)?"
BUNDLE_SOURCE = re.compile(r"^[ \t]*Source:[ \t]*hxreborn[\u2019']s patches[ \t]+(.+?)[ \t]*$", re.I | re.M)

REPACKAGERS = ("softonic", "happymod", "apkmod", "apkmody", "modyolo", "moddroid", "an1.com", "rexdl",
               "apkdone", "liteapks", "apkmb", "apk4free", "androeed", "apkrabi")

APK_FILE = re.compile(r"\.(?:apk[ms]?|xapk)\s*$", re.I)

MARKER = "<!-- triage-bot -->"

REPORT = re.compile(
    r"Exception|Error|INSTALL_FAILED|Failed to match|Manager:|manager=|\(API \d+\)|^[ \t]+at \S"
    r"|Fatal signal|SIG(?:SEGV|ABRT|BUS|ILL)|backtrace:|user-attachments/files/"
    r"|https?://(?:www\.)?(?:pastebin\.com|gist\.github\.com|paste\.ee|hastebin\.com|dpaste\.org|rentry\.co)/\S+", re.I | re.M
)

STRONG_REPORT = re.compile(
    r"INSTALL_FAILED|\b[A-Za-z][\w.$]*(?:Exception|Error)\b|Failed to match|^[ \t]*(?:Manager|Patcher|Failed patch):[ \t]*\S"
    r"|^[ \t]*Source:[ \t]*hxreborn|^[ \t]+at [\w$.<>]+\(|Fatal signal|SIG(?:SEGV|ABRT|BUS|ILL)|backtrace:"
    r'|"titles":\s*\{\s*"\d+/\d+/\d+"'
    r"|user-attachments/files/"
    r"|https?://(?:www\.)?(?:pastebin\.com|gist\.github\.com|paste\.ee|hastebin\.com|dpaste\.org|rentry\.co)/\S+", re.M
)
LOG_ANSWER_WORDS = 25
LOG_UNKNOWN = re.compile(
    r"\bidk\b|\bdunno\b|\b(?:do|did)(?:\s*n['\u2019]?t|\s+not)\s+know\b|\bnot\s+sure\b|\bno\s+(?:idea|clue)\b"
    r"|\bno\s+s[e\u00e9]\b|\bn[a\u00e3]o\s+sei\b|\bcan['\u2019]?t\b|\bcannot\b|\bunable\b|\bhow\s+(?:to|do|can|would)\b", re.I,
)
GLUED_LOG_HEADING = re.compile(rf"^(###[ \t]+(?:{'|'.join(map(re.escape, LOG_FIELDS))}))(?=[A-Z])", re.M)
NOT_EVIDENCE_FIELDS = {normalize(name) for name in ("APK source", "APK source and type", "APK source and architecture",
                                                     "Device and Android version", "Acknowledgements")}
VISUAL_PROBLEM = re.compile(
    r"\b(?:layout|overlap\w*|cut ?off|clipped|truncated|misaligned|stretched|glitch\w*|flicker\w*|blurr?y|colou?rs?|theme|"
    r"dark mode|icons?|fonts?|invisible|unreadable|(?:blank|black|white|green) (?:screen|page))\b", re.I)

OPTIONS_INSTALL_FAILED = ("patchingworkedinstallfailed", "patchingfinishedtheapkwouldnotinstall")
OPTIONS_PATCHING_FAILED = ("patchingfailed", "patchingstartedandstoppedwithanerror")
OPTIONS_CRASH = ("theappwillnotopenatall", "theappopensthencrashes")
OPTION_DID_NOT_START = "patchingdidnotstart"
OPTION_STOCK_FAILS_TOO = "theunpatchedappfailsthesameway"
OPTION_NOT_TRIED = "ihavenottried"
OPTIONS_PATCH_INEFFECTIVE = (
    "thepatchedfeatureisstilllocked",
    "thepatchhasnovisibleeffect",
    "apatchdoesthewrongthing",
    "apatchismissingfromthelistinmanager",
)

OPTIONS_RUNTIME_WITHOUT_LOGS = (*OPTIONS_PATCH_INEFFECTIVE, "somethingelsetheappusedtodostoppedworking")

body_path = Path(sys.argv[1])
list_path = Path(sys.argv[2]) if len(sys.argv) > 2 else Path("patches-list.json")


def supported_apps(data):
    apps = {}
    for patch in data["patches"]:
        for package in patch.get("compatiblePackages") or []:
            key = (package["name"], package["packageName"])
            versions = apps.setdefault(key, set())
            for target in package.get("targets") or []:
                if target.get("version"):
                    versions.add(target["version"])
    return apps


def host(url):
    try:
        return urlparse(url).hostname or ""
    except ValueError:
        return ""


def repackager_in(text):
    return next((h for h in REPACKAGERS if re.search(rf"(?:^|[/.@\s]){re.escape(h)}(?![a-z0-9])", text.lower())), "")


def app_prefix(value, name):
    letters = [re.escape(c) for c in name if c.isalnum()]
    return re.match(r"[\W_]*".join(letters) + r"(?=$|[\W_])", value, re.I) if letters else None


def matching_app(apps, name):
    matched, length = None, 0
    for (app, package), versions in apps.items():
        for alias in (app, package):
            prefix = app_prefix(name, alias)
            if prefix and prefix.end() > length:
                matched, length = (app, package, versions), prefix.end()
    return matched, length


def git_manifest(path, ref):
    result = subprocess.run(["git", "-C", path.parent, "show", f"{ref}:./{path.name}"], capture_output=True, text=True)
    try:
        manifest = json.loads(result.stdout) if result.returncode == 0 else None
    except json.JSONDecodeError:
        return None
    return manifest if isinstance(manifest, dict) and isinstance(manifest.get("patches"), list) else None


def prerelease_apps(path):
    manifest = git_manifest(path, "refs/remotes/origin/dev")
    return supported_apps(manifest) if manifest else {}


def version_text(value):
    text = unicodedata.normalize("NFKC", value).casefold().strip().strip("`")
    text = "".join(str(unicodedata.decimal(c)) if c.isdecimal() else c for c in text)
    text = re.sub(r"\(\s*(?:build\s+)?\d+\s*\)", " ", text)
    text = re.sub(r"\b(?:split(?:[ -]apks?)?|apks?|apkm|xapk)\b", " ", text)
    return re.sub(r"[(),\s]+", " ", text).strip()


def version_in_file_name(value, package):
    if not APK_FILE.search(value):
        return ""
    prefix = app_prefix(value, package)
    version = re.search(r"\d+(?:\.\d+)+", value[prefix.end():] if prefix else value)
    return version[0] if version else ""


def matches_target(version, target):
    target = version_text(target)
    if version == target:
        return True
    if not same_variant(version, target) or prerelease_words(version) != prerelease_words(target):
        return False
    bare = re.sub(r"^(?:android )?v(?=\d)", "", BUILD_TAG.sub("", version)).strip(" _-")
    other = re.sub(r"^(?:android )?v(?=\d)", "", BUILD_TAG.sub("", target)).strip(" _-")
    if bare == other:
        return True
    if re.fullmatch(r"\d+(?:\.\d+)+", bare):
        return bool(re.match(re.escape(bare) + r"(?![.\d])", other))
    return bool(re.fullmatch(re.escape(other) + r"(?:-\d+| build\s*\d+)", bare))


def version_key(version):
    match = re.search(r"\d+(?:\.\d+)+", version)
    return tuple(int(part) for part in match.group(0).split(".")) if match else None


def newer_than_all(version, targets):
    key = version_key(version)
    target_keys = [k for k in map(version_key, targets) if k]
    return bool(key and target_keys and key > max(target_keys))


def report_manifest(fields, path):
    current = json.loads(path.read_text(encoding="utf-8"))
    form_version = field(fields, "Patches version")
    sources = {v.lower().removeprefix("v") for value in fields.values() for v in BUNDLE_SOURCE.findall(value)}
    form_version = form_version.lower().removeprefix("v")
    entries = sources.copy()
    if form_version and (not sources or re.search(BUNDLE_VERSION, form_version)):
        entries.add(form_version)
    if len(entries) > 1:
        return current, "current", "The report names more than one patches version. Please confirm which one was used."
    version = next(iter(entries), "")
    if not re.fullmatch(BUNDLE_VERSION, version):
        note = "Please add the exact patches version used." if entries or has_any(fields, "Patches version") else ""
        return current, "current", note

    if version == current["version"]:
        return current, "current", ""
    tagged = git_manifest(path, f"refs/tags/v{version}")
    if tagged and tagged.get("version") == version:
        newest = re.search(r"^\s*- \[x\] I repatched with the newest release of this bundle and it still happens\.\s*$",
                           field(fields, "Acknowledgements"), re.I | re.M)
        if newest and compare(version, current["version"]) < 0:
            return current, "current", ""
        return tagged, "reported", ""
    return current, "current", f"Please confirm the patches version. The manifest for `{version}` could not be verified."


issue_body = GLUED_LOG_HEADING.sub(r"\1\n", body_path.read_text(encoding="utf-8"))
fields = parse_fields(issue_body)
data, manifest_source, manifest_note = report_manifest(fields, list_path)
apps = supported_apps(data)

described = field(fields, *DESCRIPTION_FIELDS)
description = "\n".join(part for part in (
    [described] if described else [field(fields, n) for n in STEP_FIELDS]) if part and not is_placeholder(part))
if not has_any(fields, *DESCRIPTION_FIELDS, *STEP_FIELDS):
    description = max(fields.values(), key=len, default="")
description_words = word_count(description)

manager_app = re.search(r"^Package:[ \t]*(\S+)[ \t]*\nVersion:[ \t]*(\S[^\n]*)", issue_body, re.M)
app_name = field(fields, *APP_NAME_FIELDS) or (manager_app[1] if manager_app else "")
typed_version = next((v for n in APP_VERSION_FIELDS if (v := field(fields, n))), app_name)
another_version = "another version" in app_name.lower() and not field(fields, "Other version")
shown_name = re.sub(r"\(another version, type it below\)", "", app_name, flags=re.I).strip()
reported = " ".join(dict.fromkeys(filter(None, (shown_name, typed_version))))
what_happened = field(fields, "What happened")
apk_source = field(fields, *SOURCE_FIELDS)
source_hosts = [host(url) for url in re.findall(r"https?://\S+", apk_source, re.I)]
repackager_host = repackager_in(" ".join(source_hosts)) if all(map(repackager_in, source_hosts)) else ""
repackager_named = repackager_in(apk_source)
title = os.environ.get("ISSUE_TITLE", "")
debug_log = field(fields, *LOG_FIELDS)
evidence_text = "\n".join(value for key, value in fields.items() if normalize(key) not in NOT_EVIDENCE_FIELDS)
report_attached = bool(REPORT.search(debug_log)) or bool(STRONG_REPORT.search(evidence_text))


blockers = []
flags = []
notes = []
compatibility = []
labels = []

if not fields:
    notes.append(
        f"This issue has no form fields, so it can't be checked. Please open it again from one of the forms:\n\n{BROKEN_FORMS}"
    )
    labels.append("needs info")

failure = normalize(field(fields, "What does not work"))
logs_required = bool(what_happened) or not failure.startswith(OPTIONS_RUNTIME_WITHOUT_LOGS)
answer_fields = list(ANSWER_FIELDS)
if logs_required and not normalize(what_happened).startswith(OPTION_DID_NOT_START):
    answer_fields.append("Error logs")
if report_attached and "Error logs" in answer_fields:
    answer_fields.remove("Error logs")
blockers += placeholder_answers(fields, *answer_fields)

step_answers = placeholder_answers(fields, *STEP_FIELDS) + thin_answers(fields, "Steps to reproduce")
if step_answers and description_words < CLEAR_WORDS:
    flags += step_answers
    labels.append("needs info")

device = field(fields, "Device and Android version")
if device and not is_placeholder(device) and not re.search(r"\d", device):
    blockers.append("The Device and Android version field doesn't say which Android version.")

log_text = re.sub(r"^\s*(?:```|~~~).*$", "", debug_log, flags=re.M).strip()
log_is_prose = ("Error logs" in answer_fields and bool(log_text) and not report_attached and not has_image(log_text)
                and not is_placeholder(log_text))
log_unknown = (bool(log_text) and not report_attached and not has_image(log_text) and word_count(log_text) <= LOG_ANSWER_WORDS
               and bool(LOG_UNKNOWN.search(log_text)))
log_guide = f"To record a log, follow the [log guide]({LOG_GUIDE})." if log_unknown else ""

feature_text = "\n".join(filter(None, (description, debug_log)))
actual_behaviour = field(fields, "Actual behaviour")
described_runtime_failure = not logs_required and bool(actual_behaviour) and not is_placeholder(actual_behaviour)
if asks_for_feature(feature_text) and (not described_runtime_failure or asks_for_additional_feature(feature_text)):
    blockers.append(
        f"This reads as a feature request. Please open it with the [feature request form]({NEW_ISSUE}?template=feature_request.yml)."
    )

shows_media = has_media(evidence_text)
if fields and not report_attached and (
    description_words < MIN_WORDS or (description_words < CLEAR_WORDS and not shows_media)
):
    flags.append(
        f"The description has {description_words} {'word' if description_words == 1 else 'words'}, "
        "which doesn't show what happens. Please say what happens and where."
    )
    labels.append("needs info")

visual_description = "\n".join(filter(None, (description, title)))
if (fields and not what_happened and not shows_media and VISUAL_PROBLEM.search(visual_description)
        and not failure.startswith(OPTIONS_CRASH)):
    notes.append(
        "The report describes a problem on screen but has no screenshot or screen recording. "
        "Please add one."
    )

matched, prefix_length = matching_app(apps, shown_name)

contradicted = contradicting_app(matched[0], f"{title}\n{apk_source}", apps) if matched and shown_name else ""

if repackager_host:
    blockers.append(
        f"`{repackager_host}` repackages apps, which can break patching. "
        f"Download the original APK from {APK_SOURCES} and patch it again."
    )
elif repackager_named:
    flags.append(
        f"The APK source mentions `{repackager_named}`, which repackages apps and can break patching. "
        f"Please download the original APK from {APK_SOURCES} and patch it again."
    )
    labels.append("needs info")


reported_version = typed_version
if matched and typed_version == app_name:
    reported_version = re.sub(r"^[\W_]+", "", shown_name[prefix_length:])
elif matched and (prefix := app_prefix(typed_version, matched[0])):
    reported_version = re.sub(r"^[\W_]+", "", typed_version[prefix.end():])
if matched and (file_version := version_in_file_name(typed_version, matched[1])):
    reported_version = file_version
if manager_app and matched and manager_app[1] == matched[1] and (not reported_version or another_version):
    reported_version = manager_app[2].strip()
    another_version = False
version = version_text(reported_version)
if (fields or manager_app) and not matched:
    prerelease_match = None
    if shown_name and manifest_source == "current":
        prerelease_match, _ = matching_app(prerelease_apps(list_path), shown_name)
    if prerelease_match:
        flags.append(f"{prerelease_match[0]} is only in the pre-release patches. "
                     "Please confirm the patches version you used.")
    else:
        supported = ", ".join(sorted(name for name, _ in apps))
        lead = (
            f"{code_span(reported)} isn't supported by this bundle."
            if shown_name
            else "Please add the app name and version."
        )
        flags.append(f"{lead} {bundle(data['version'])} supports {supported}.")
    labels.append("needs info")
elif contradicted:
    blockers.append(
        f"The app field says {code_span(shown_name)}, but the title or the APK source names {contradicted}. "
        "Please pick the app you patched in that field."
    )
elif another_version:
    flags.append(
        "\"Another version\" is selected, but the Other version field is empty."
    )
    labels.append("needs info")
elif matched and matched[2] and re.search(r"\d(?:\.\d+)+\s*(?:[&/,]|or|and)\s*v?\d+\.\d", version):
    flags.append("Please confirm which app version you patched.")
    labels.append("needs info")
elif (matched and matched[2] and re.search(r"\d", BUILD_TAG.sub("", version))
      and not any(matches_target(version, v) for v in matched[2])):
    name, package, versions = matched
    typed = code_span(reported_version)
    prerelease_versions = prerelease_apps(list_path).get((name, package), set()) if manifest_source == "current" else set()
    if any(matches_target(version, v) for v in prerelease_versions):
        flags.append(f"{name} {typed} is only supported in the pre-release patches. "
                     "Please confirm the patches version you used.")
        labels.append("needs info")
        manifest_note = ""
    else:
        newer = newer_than_all(version, versions)
        lead = f"{bundle(data['version'])} supports {name} {code_list(versions)}, but not {typed}{' yet' if newer else ''}."
        if newer:
            compatibility.append(
                f"{lead} Please either:\n\n"
                f"- patch one of the supported versions\n- open an [app update request]({NEW_ISSUE}?template=app_update.yml) for {typed}"
            )
        else:
            compatibility.append(f"{lead} Please patch one of the supported versions.")
        if downloads := supported_downloads(data, name):
            compatibility.append(downloads)
        labels.append("untargeted version")

if manifest_note and not compatibility and (matched or not shown_name):
    flags.append(manifest_note)
    labels.append("needs info")

if normalize(what_happened).startswith(OPTIONS_INSTALL_FAILED) and not report_attached and not log_is_prose:
    flags.append("Installation failed, but the Error logs field has no installer error.")
    labels.append("needs info")

if normalize(what_happened).startswith(OPTIONS_PATCHING_FAILED) and not report_attached and not log_is_prose:
    flags.append(
        "Patching failed, but the Error logs field has no error report. "
        "Please tap Copy on Manager's error dialog and paste it there."
    )
    labels.append("needs info")

if (matched and matched[0] == "MovieBox" and not contradicted and not compatibility
        and os.environ.get("ACTION") == "opened" and not what_happened
        and not report_attached and not failure.startswith(OPTIONS_CRASH)):
    flags.append(MOVIEBOX_REPRODUCTION)
    labels.append("needs info")
elif log_is_prose:
    blockers.append(
        "The Error logs field has text instead of a log. Please attach the `adb logcat` file, the LogFox export "
        "or the text Manager's Copy button gives."
    )
elif failure and logs_required and not report_attached:
    flags.append(
        "The Error logs field has no log. Please attach the `adb logcat` file or the LogFox export."
    )
    labels.append("needs info")

patch_ineffective = failure.startswith(OPTIONS_PATCH_INEFFECTIVE)
stock = "" if patch_ineffective else normalize(field(fields, "Does the unpatched app do the same thing"))

if stock.startswith(OPTION_STOCK_FAILS_TOO):
    flags.append(
        "The unpatched app has the same problem. Please say whether the patched app behaves any differently."
    )
    labels.append("needs info")
elif stock.startswith(OPTION_NOT_TRIED):
    flags.append(
        "The unpatched app hasn't been tried yet. Please install it and say whether it does the same."
    )
    labels.append("needs info")

if log_guide:
    (flags if "Error logs" in answer_fields else notes).append(log_guide)

if (matched and matched[0] == "Airbrush" and not contradicted
        and ("Airbrush file is incomplete" in evidence_text
             or not report_attached and not failure.startswith(OPTIONS_CRASH)
             and any(h.endswith("apkmirror.com") for h in source_hosts))):
    blockers = [AIRBRUSH_INCOMPLETE]
    compatibility = []
    flags = []
    log_guide = ""

if blockers:
    verdict = "close"
    labels = []
    guide = [log_guide] if log_guide and log_guide not in flags else []
    sections = [closed(compatibility + blockers + flags + guide, CLOSED_FOOTER)]
elif compatibility or flags or notes:
    verdict = "flag"
    sections = compatibility + notes + ([missing(flags)] if flags else [])
else:
    verdict = "pass"
    sections = []

print(json.dumps({
    "verdict": verdict,
    "labels": list(dict.fromkeys(labels)),
    "app": contradicted or (matched[0] if matched else ""),
    "manifest": {"source": manifest_source, "version": data["version"]},
    "comment": MARKER + "\n" + "\n\n".join(sections) if sections else "",
}))
