/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */

package app.hxreborn.extension.shared.patchesmenu.update;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

final class ChangelogHistoryCache {

    private static final String KEY = "changelog_key";

    private static final String ETAG = "changelog_etag";

    private static final String RELEASES = "changelog_releases_v2";

    private static final String LEGACY_RELEASES = "changelog_releases";

    private static final String CHECKED_WALL = "changelog_checked_wall";

    private static final String ATTEMPT_ELAPSED = "changelog_attempt_elapsed";

    private static final String FAILURES = "changelog_failures";

    private static final String BLOCKED_UNTIL = "changelog_blocked_until";

    private static final String SERVER_BLOCKED_UNTIL = "changelog_server_blocked_until";

    private static final String BASE_VERSION = "b";

    private static final String DATE = "d";

    private static final String HEADINGS = "h";

    private static final String CHANGES = "c";

    private static final String CHANGE_TYPE = "k";

    private static final String CHANGE_SCOPE = "p";

    private static final String CHANGE_TEXT = "t";

    private static final String CHANGE_SHA = "s";

    private final SharedPreferences preferences;

    private volatile boolean unreadableLogged;

    ChangelogHistoryCache(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    static ChangelogHistoryCache of(Context context) {
        return new ChangelogHistoryCache(context.getSharedPreferences(CheckCache.FILE_NAME, Context.MODE_PRIVATE));
    }

    StoredChangelog read(String key) {
        if (!key.equals(this.preferences.getString(KEY, null))) {
            return StoredChangelog.empty();
        }
        CheckAttempts record = new CheckAttempts(this.preferences.getLong(CHECKED_WALL, CheckAttempts.NEVER_MS),
                this.preferences.getLong(ATTEMPT_ELAPSED, CheckAttempts.NEVER_MS), this.preferences.getInt(FAILURES, 0),
                this.preferences.getLong(BLOCKED_UNTIL, CheckAttempts.NEVER_MS));
        return new StoredChangelog(this.preferences.getString(ETAG, null), readReleases(), record,
                this.preferences.getLong(SERVER_BLOCKED_UNTIL, CheckAttempts.NEVER_MS));
    }

    boolean writeSuccess(String key, String etag, List<ChangelogRelease> releases, long wallMs, long elapsedMs) {
        SharedPreferences.Editor editor = this.preferences.edit();
        editor.putString(KEY, key);
        editor.remove(LEGACY_RELEASES);
        editor.putString(RELEASES, encode(releases));
        if (etag != null) {
            editor.putString(ETAG, etag);
        } else {
            editor.remove(ETAG);
        }
        editor.putLong(CHECKED_WALL, wallMs);
        editor.putLong(ATTEMPT_ELAPSED, elapsedMs);
        editor.putInt(FAILURES, 0);
        editor.putLong(BLOCKED_UNTIL, CheckAttempts.NEVER_MS);
        editor.putLong(SERVER_BLOCKED_UNTIL, CheckAttempts.NEVER_MS);
        return editor.commit();
    }

    boolean writeFailure(String key, int failures, long blockedUntilWallMs, long serverBlockedUntilWallMs,
            long elapsedMs) {
        SharedPreferences.Editor editor = this.preferences.edit();
        if (!key.equals(this.preferences.getString(KEY, null))) {
            editor.remove(ETAG).remove(RELEASES).remove(LEGACY_RELEASES).remove(CHECKED_WALL);
        }
        editor.putString(KEY, key);
        editor.putInt(FAILURES, failures);
        editor.putLong(BLOCKED_UNTIL, blockedUntilWallMs);
        editor.putLong(SERVER_BLOCKED_UNTIL, serverBlockedUntilWallMs);
        editor.putLong(ATTEMPT_ELAPSED, elapsedMs);
        return editor.commit();
    }

    private List<ChangelogRelease> readReleases() {
        String encoded = this.preferences.getString(RELEASES, null);
        if (encoded == null) {
            return null;
        }
        try {
            return decode(encoded);
        } catch (JSONException | IllegalArgumentException ex) {
            logUnreadableOnce();
            return null;
        }
    }

    private void logUnreadableOnce() {
        if (this.unreadableLogged) {
            return;
        }
        this.unreadableLogged = true;
        Log.w(SettingsRows.LOG_TAG, "Stored changelog is unreadable");
    }

    private static String encode(List<ChangelogRelease> releases) {
        JSONArray array = new JSONArray();
        try {
            for (ChangelogRelease release : releases) {
                JSONArray headings = new JSONArray();
                for (String heading : release.headingVersions) {
                    headings.put(heading);
                }
                JSONArray changes = new JSONArray();
                for (ChangeEntry change : release.changes) {
                    JSONObject encoded = new JSONObject().put(CHANGE_TYPE, change.type.name())
                        .put(CHANGE_TEXT, change.text);
                    if (change.scope != null) {
                        encoded.put(CHANGE_SCOPE, change.scope);
                    }
                    if (change.sha != null) {
                        encoded.put(CHANGE_SHA, change.sha);
                    }
                    changes.put(encoded);
                }
                array.put(new JSONObject().put(BASE_VERSION, release.baseVersion)
                    .put(DATE, release.date)
                    .put(HEADINGS, headings)
                    .put(CHANGES, changes));
            }
        } catch (JSONException ex) {
            Log.w(SettingsRows.LOG_TAG, "Changelog could not be encoded");
        }
        return array.toString();
    }

    private static List<ChangelogRelease> decode(String encoded) throws JSONException {
        JSONArray array = new JSONArray(encoded);
        List<ChangelogRelease> releases = new ArrayList<>();
        for (int index = 0; index < array.length(); index++) {
            JSONObject item = array.getJSONObject(index);
            List<String> headings = new ArrayList<>();
            JSONArray headingArray = item.getJSONArray(HEADINGS);
            for (int heading = 0; heading < headingArray.length(); heading++) {
                headings.add(headingArray.getString(heading));
            }
            List<ChangeEntry> changes = new ArrayList<>();
            JSONArray changeArray = item.getJSONArray(CHANGES);
            for (int change = 0; change < changeArray.length(); change++) {
                JSONObject entry = changeArray.getJSONObject(change);
                changes.add(new ChangeEntry(ChangeType.valueOf(entry.getString(CHANGE_TYPE)),
                        entry.has(CHANGE_SCOPE) ? entry.getString(CHANGE_SCOPE) : null, entry.getString(CHANGE_TEXT),
                        entry.has(CHANGE_SHA) ? entry.getString(CHANGE_SHA) : null));
            }
            releases.add(new ChangelogRelease(item.getString(BASE_VERSION), item.optString(DATE, null), false, changes,
                    headings));
        }
        return releases;
    }

}
