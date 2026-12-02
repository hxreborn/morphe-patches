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

import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

final class CacheJson {

    private static final String STATUS = "status";

    private static final String LIVE_VERSION = "live";

    private static final String CHANGES = "changes";

    private static final String BASE_VERSION = "b";

    private static final String DATE = "d";

    private static final String HEADINGS = "h";

    private static final String RELEASE_CHANGES = "c";

    private static final String CHANGE_TYPE = "k";

    private static final String CHANGE_SCOPE = "p";

    private static final String CHANGE_TEXT = "t";

    private static final String CHANGE_SHA = "s";

    private CacheJson() {
    }

    static String encodeResult(CheckResult result) {
        try {
            JSONObject encoded = new JSONObject().put(STATUS, result.status.name())
                .put(CHANGES, encodeChanges(result.changes));
            if (result.liveVersion != null) {
                encoded.put(LIVE_VERSION, result.liveVersion);
            }
            return encoded.toString();
        } catch (JSONException ex) {
            Log.w(SettingsRows.LOG_TAG, "Update result could not be encoded");
            return null;
        }
    }

    static CheckResult decodeResult(String encoded) {
        if (encoded == null) {
            return null;
        }
        try {
            JSONObject object = new JSONObject(encoded);
            return new CheckResult(UpdateStatus.valueOf(object.getString(STATUS)), object.optString(LIVE_VERSION, null),
                    decodeChanges(object.getJSONArray(CHANGES)), false);
        } catch (JSONException | IllegalArgumentException ex) {
            Log.w(SettingsRows.LOG_TAG, "Stored update result is unreadable");
            return null;
        }
    }

    static String encodeReleases(List<ChangelogRelease> releases) {
        JSONArray array = new JSONArray();
        try {
            for (ChangelogRelease release : releases) {
                JSONArray headings = new JSONArray();
                for (String heading : release.headingVersions) {
                    headings.put(heading);
                }
                array.put(new JSONObject().put(BASE_VERSION, release.baseVersion)
                    .put(DATE, release.date)
                    .put(HEADINGS, headings)
                    .put(RELEASE_CHANGES, encodeChanges(release.changes)));
            }
        } catch (JSONException ex) {
            Log.w(SettingsRows.LOG_TAG, "Changelog could not be encoded");
            return null;
        }
        return array.toString();
    }

    static List<ChangelogRelease> decodeReleases(String encoded) {
        if (encoded == null) {
            return null;
        }
        try {
            JSONArray array = new JSONArray(encoded);
            List<ChangelogRelease> releases = new ArrayList<>();
            for (int index = 0; index < array.length(); index++) {
                releases.add(decodeRelease(array.getJSONObject(index)));
            }
            return releases;
        } catch (JSONException | IllegalArgumentException ex) {
            Log.w(SettingsRows.LOG_TAG, "Stored changelog is unreadable");
            return null;
        }
    }

    private static ChangelogRelease decodeRelease(JSONObject item) throws JSONException {
        List<String> headings = new ArrayList<>();
        JSONArray headingArray = item.getJSONArray(HEADINGS);
        for (int heading = 0; heading < headingArray.length(); heading++) {
            headings.add(headingArray.getString(heading));
        }
        return new ChangelogRelease(item.getString(BASE_VERSION), item.optString(DATE, null), false,
                decodeChanges(item.getJSONArray(RELEASE_CHANGES)), headings);
    }

    private static JSONArray encodeChanges(List<ChangeEntry> changes) throws JSONException {
        JSONArray array = new JSONArray();
        for (ChangeEntry change : changes) {
            JSONObject encoded = new JSONObject().put(CHANGE_TYPE, change.type.name()).put(CHANGE_TEXT, change.text);
            if (change.scope != null) {
                encoded.put(CHANGE_SCOPE, change.scope);
            }
            if (change.sha != null) {
                encoded.put(CHANGE_SHA, change.sha);
            }
            array.put(encoded);
        }
        return array;
    }

    private static List<ChangeEntry> decodeChanges(JSONArray array) throws JSONException {
        List<ChangeEntry> changes = new ArrayList<>();
        for (int index = 0; index < array.length(); index++) {
            JSONObject entry = array.getJSONObject(index);
            changes.add(new ChangeEntry(ChangeType.valueOf(entry.getString(CHANGE_TYPE)),
                    entry.has(CHANGE_SCOPE) ? entry.getString(CHANGE_SCOPE) : null, entry.getString(CHANGE_TEXT),
                    entry.has(CHANGE_SHA) ? entry.getString(CHANGE_SHA) : null));
        }
        return changes;
    }

}
