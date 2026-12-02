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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

final class CheckCache {

    static final String FILE_NAME = "hx_patches_about";

    private static final String KEY = "key";

    private static final String ETAG = "etag";

    private static final String STATUS = "status";

    private static final String LIVE_VERSION = "live";

    private static final String CHANGES = "changes_v2";

    private static final String LEGACY_CHANGES = "changes";

    private static final String CHANGE_TYPE = "k";

    private static final String CHANGE_SCOPE = "p";

    private static final String CHANGE_TEXT = "t";

    private static final String CHECKED_WALL = "checked_wall";

    private static final String ATTEMPT_ELAPSED = "attempt_elapsed";

    private static final String FAILURES = "failures";

    private static final String BLOCKED_UNTIL = "blocked_until";

    private static final String SERVER_BLOCKED_UNTIL = "server_blocked_until";

    private static final List<String> CHECK_KEYS = Collections.unmodifiableList(Arrays.asList(KEY, ETAG, STATUS,
            LIVE_VERSION, CHANGES, LEGACY_CHANGES, CHECKED_WALL, ATTEMPT_ELAPSED, FAILURES, BLOCKED_UNTIL,
            SERVER_BLOCKED_UNTIL));

    private final SharedPreferences preferences;

    private volatile boolean unreadableLogged;

    CheckCache(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    static CheckCache of(Context context) {
        return new CheckCache(context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE));
    }

    CachedCheck read(String key) {
        if (!key.equals(this.preferences.getString(KEY, null))) {
            return CachedCheck.empty();
        }
        CheckAttempts record = new CheckAttempts(this.preferences.getLong(CHECKED_WALL, CheckAttempts.NEVER_MS),
                this.preferences.getLong(ATTEMPT_ELAPSED, CheckAttempts.NEVER_MS), this.preferences.getInt(FAILURES, 0),
                this.preferences.getLong(BLOCKED_UNTIL, CheckAttempts.NEVER_MS));
        return new CachedCheck(this.preferences.getString(ETAG, null), readState(), record,
                this.preferences.getLong(SERVER_BLOCKED_UNTIL, CheckAttempts.NEVER_MS));
    }

    boolean writeSuccess(String key, String etag, CheckResult result, long wallMs, long elapsedMs) {
        SharedPreferences.Editor editor = removeCheckKeys(this.preferences.edit());
        editor.putString(KEY, key);
        editor.putString(STATUS, result.status.name());
        editor.putString(LIVE_VERSION, result.liveVersion);
        editor.putString(CHANGES, encode(result.changes));
        if (etag != null) {
            editor.putString(ETAG, etag);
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
            removeCheckKeys(editor);
        }
        editor.putString(KEY, key);
        editor.putInt(FAILURES, failures);
        editor.putLong(BLOCKED_UNTIL, blockedUntilWallMs);
        editor.putLong(SERVER_BLOCKED_UNTIL, serverBlockedUntilWallMs);
        editor.putLong(ATTEMPT_ELAPSED, elapsedMs);
        return editor.commit();
    }

    private static SharedPreferences.Editor removeCheckKeys(SharedPreferences.Editor editor) {
        for (String key : CHECK_KEYS) {
            editor.remove(key);
        }
        return editor;
    }

    private CheckResult readState() {
        String status = this.preferences.getString(STATUS, null);
        String changes = this.preferences.getString(CHANGES, null);
        if (status == null || changes == null) {
            return null;
        }
        try {
            return new CheckResult(UpdateStatus.valueOf(status), this.preferences.getString(LIVE_VERSION, null),
                    decode(changes), false);
        } catch (IllegalArgumentException | JSONException ex) {
            logUnreadableOnce();
            return null;
        }
    }

    private void logUnreadableOnce() {
        if (this.unreadableLogged) {
            return;
        }
        this.unreadableLogged = true;
        Log.w(SettingsRows.LOG_TAG, "Stored update result is unreadable");
    }

    private static String encode(List<ChangeEntry> changes) {
        JSONArray array = new JSONArray();
        try {
            for (ChangeEntry change : changes) {
                JSONObject encoded = new JSONObject().put(CHANGE_TYPE, change.type.name())
                    .put(CHANGE_TEXT, change.text);
                if (change.scope != null) {
                    encoded.put(CHANGE_SCOPE, change.scope);
                }
                array.put(encoded);
            }
        } catch (JSONException ex) {
            Log.w(SettingsRows.LOG_TAG, "Update result could not be encoded");
        }
        return array.toString();
    }

    private static List<ChangeEntry> decode(String encoded) throws JSONException {
        JSONArray array = new JSONArray(encoded);
        List<ChangeEntry> changes = new ArrayList<>();
        for (int index = 0; index < array.length(); index++) {
            JSONObject item = array.getJSONObject(index);
            changes.add(new ChangeEntry(ChangeType.valueOf(item.getString(CHANGE_TYPE)),
                    item.has(CHANGE_SCOPE) ? item.getString(CHANGE_SCOPE) : null, item.getString(CHANGE_TEXT), null));
        }
        return changes;
    }

}
