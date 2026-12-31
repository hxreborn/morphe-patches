#!/usr/bin/env python3
"""python3 replies.py <reply> [name=value ...]"""

import os
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parents[2] / "scripts"))
from versions import APK_DOWNLOAD_WARNING, APK_VERSION_URLS, form_factor

REPO = os.environ.get("GITHUB_REPOSITORY") or os.environ.get("REPO") or "hxreborn/morphe-patches"
NEW_ISSUE = f"https://github.com/{REPO}/issues/new?template="
FORMS = {
    "bug_report": ("Patching failed", "patching won't start, stops with an error or the APK won't install"),
    "not_working": ("Patch misbehaves or app crashes", "a patch does nothing or the wrong thing, or the app crashes"),
    "feature_request": ("Feature request", "another patch for this app"),
    "app_update": ("App update request", "a newer app version"),
}


def form_list(*templates):
    return "\n".join(f"- [{FORMS[t][0]}]({NEW_ISSUE}{t}.yml): {FORMS[t][1]}" for t in templates)


LOG_GUIDE = f"https://github.com/{REPO}/blob/main/.github/SUPPORT.md#recording-a-log"
BROKEN_FORMS = form_list("bug_report", "not_working")
ALL_FORMS = form_list(*FORMS)
APK_SOURCES = ("[APKMirror](https://www.apkmirror.com/), [APKPure](https://apkpure.com/), "
               "[Uptodown](https://www.uptodown.com/), [APKCombo](https://apkcombo.com/) "
               "or [APKCube](https://apkcube.com/)")
AIRBRUSH_INCOMPLETE = ("This Airbrush file is incomplete. APKMirror's download has no photo editor files. "
                       "Download the version Manager suggests from "
                       "[APKPure](https://apkpure.com/search?q=com.magicv.airbrush) and patch that file.")
MOVIEBOX_REPRODUCTION = "\n  - ".join((
    "After the problem happens, tap **Debug info** at the top of the player, or open **Downloads → Save to phone → "
    "Copy debug info**, and paste the report here. Both need the Copy debug info patch. If the button is missing or "
    "the report's `\"titles\"` is empty, record a LogFox log filtered on `hxreborn/moviebox` from launch until "
    "the problem occurs. Please include any missing details below.",
    "MovieBox version and the APK filename or Manager's `Source` line showing the patches version",
    "exact title including tags like [Hindi] or [CAM], plus season and episode if applicable",
    "streaming or downloading, which qualities appear, which one plays and what goes wrong",
    "your country, Wi-Fi or mobile data, VPN on or off and its exit country if on",
    "for slow downloads, speeds at 480P and 1080P on the same title and network",
    "one screenshot of the quality picker or Downloads row",
    "whether it works with a VPN connected. Any VPN location works for comparison",
))
MISSING_HEADER = "This report is missing information:"
MISSING_FOOTER = "Please edit the issue to add it. It closes automatically after 3 days without activity."
CLOSED_FOOTER = "Please edit the issue to correct it, and it reopens automatically."


def release_notes(repo=REPO):
    return f"Release notes are available on the [releases page](https://github.com/{repo}/releases)."


def release_link(tag):
    return f"[{tag}](https://github.com/{REPO}/releases/tag/{tag})"


def bundle(version):
    return f"Bundle {release_link(f'v{version}')}"


def version_order(version):
    return [int(part) if part.isdigit() else part for part in re.split(r"(\d+)", version)]


def code_list(versions):
    items = [f"`{v}`" for v in sorted(versions, key=version_order)]
    return " and ".join([", ".join(items[:-1]), items[-1]]) if len(items) > 1 else "".join(items)


def supported_downloads(patches_list, app, variant=None):
    links = {}
    for patch in patches_list["patches"]:
        for package in patch.get("compatiblePackages") or []:
            if package.get("name") != app:
                continue
            if variant and (package["packageName"], form_factor(package)) != variant:
                continue
            for target in package.get("targets") or []:
                version = target.get("version")
                url = APK_VERSION_URLS.get((package["packageName"], version))
                if url:
                    links[version] = f"[{app} {version}]({url})"
    if not links:
        return ""
    return "Supported stock APK downloads: " + ", ".join(links.values()) + ".\n\n" + APK_DOWNLOAD_WARNING


def prerelease_request(app, link):
    return f"{app} has been added in the pre-release {link}. Please try it and reply whether it works. " \
           "This discussion closes when it reaches a stable release."


def updated(thing, consequence=""):
    return f"Thanks for the update, this {thing} has everything it needs now. The earlier note no longer applies{consequence}."


def missing(lines):
    return "\n\n".join([MISSING_HEADER, "\n".join(f"- {line}" for line in lines), MISSING_FOOTER])


def closed(lines, footer):
    return "\n\n".join(["This issue is now closed:", "\n".join(f"- {line}" for line in lines), footer])


REPLIES = {
    "releases": release_notes,
    "request-passes": lambda: updated("request", ", and the request is open for votes"),
    "report-passes": lambda: updated("report"),
    "report-reopened": lambda: updated("report", ", and the issue is open again"),
    "update-passes": lambda: updated("request"),
    "request-stale": lambda: ("This discussion is now closed because the missing details weren't added within 1 day. "
                              "Feel free to open a new request with them."),
    "issue-stale": lambda: "This issue has had no activity for 30 days. It closes automatically in 7 days unless someone comments.",
    "issue-stale-closed": lambda: ("This issue is now closed after 37 days without activity. "
                                   f"If it still happens, please open a new issue:\n\n{ALL_FORMS}"),
    "issue-needs-info-closed": lambda: ("This issue is now closed because the missing information wasn't added within 3 days. "
                                        f"Feel free to open a new issue with it:\n\n{ALL_FORMS}"),
    "related": lambda issues: ("These issues may be about the same problem:\n\n"
                               f"{issues}\n\nIf one of them matches, please comment there and close this one. Thanks!"),
    "shipped": lambda app, tag: (f"{app} has been added in {release_link(tag)}. This discussion is now closed. "
                                 f"For anything else about {app}, open an issue:\n\n{ALL_FORMS}\n\n{release_notes()}"),
}


if __name__ == "__main__":
    values = dict(arg.split("=", 1) for arg in sys.argv[2:])
    print(REPLIES[sys.argv[1]](**values))
