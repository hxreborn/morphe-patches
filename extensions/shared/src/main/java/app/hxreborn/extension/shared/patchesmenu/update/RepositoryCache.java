/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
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
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */
package app.hxreborn.extension.shared.patchesmenu.update;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

public final class RepositoryCache {

    public static final String FILE_NAME = "hx_patches_about";

    private static final String KEY = "key";

    private static final String ETAG = "etag";

    private static final String PAYLOAD = "payload";

    private static final String CHECKED_WALL = "checked_wall";

    private static final String ATTEMPT_ELAPSED = "attempt_elapsed";

    private static final String FAILURES = "failures";

    private static final String BLOCKED_UNTIL = "blocked_until";

    private static final String SERVER_BLOCKED_UNTIL = "server_blocked_until";

    private static final List<String> FIELDS = Collections.unmodifiableList(Arrays.asList(KEY, ETAG, PAYLOAD,
            CHECKED_WALL, ATTEMPT_ELAPSED, FAILURES, BLOCKED_UNTIL, SERVER_BLOCKED_UNTIL));

    private static final List<String> OLD_LAYOUT_KEYS = Collections
        .unmodifiableList(Arrays.asList("key", "etag", "status", "live", "changes", "changes_v2", "checked_wall",
                "attempt_elapsed", "failures", "blocked_until", "changelog_key", "changelog_etag", "changelog_releases",
                "changelog_releases_v2", "changelog_checked_wall", "changelog_attempt_elapsed", "changelog_failures",
                "changelog_blocked_until", "changelog_server_blocked_until"));

    private final SharedPreferences preferences;

    RepositoryCache(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    static RepositoryCache of(Context context) {
        return new RepositoryCache(preferences(context));
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE);
    }

    CachedFile read(PublishedFile file, String key) {
        try {
            if (!key.equals(this.preferences.getString(name(file, KEY), null))) {
                return CachedFile.empty();
            }
            CheckAttempts record = new CheckAttempts(readLong(file, CHECKED_WALL), readLong(file, ATTEMPT_ELAPSED),
                    this.preferences.getInt(name(file, FAILURES), 0), readLong(file, BLOCKED_UNTIL));
            return new CachedFile(this.preferences.getString(name(file, ETAG), null),
                    this.preferences.getString(name(file, PAYLOAD), null), record,
                    readLong(file, SERVER_BLOCKED_UNTIL));
        } catch (ClassCastException ex) {
            Log.w(SettingsRows.LOG_TAG, file.name + " cache holds a value of the wrong type");
            return CachedFile.empty();
        }
    }

    boolean writeSuccess(PublishedFile file, String key, String etag, String payload, long wallMs, long elapsedMs) {
        SharedPreferences.Editor editor = removeOldLayoutKeys(this.preferences.edit());
        removeFields(editor, file);
        editor.putString(name(file, KEY), key);
        editor.putString(name(file, PAYLOAD), payload);
        if (etag != null) {
            editor.putString(name(file, ETAG), etag);
        }
        editor.putLong(name(file, CHECKED_WALL), wallMs);
        editor.putLong(name(file, ATTEMPT_ELAPSED), elapsedMs);
        return editor.commit();
    }

    boolean writeFailure(PublishedFile file, String key, int failures, long blockedUntilWallMs,
            long serverBlockedUntilWallMs, long elapsedMs) {
        SharedPreferences.Editor editor = removeOldLayoutKeys(this.preferences.edit());
        if (!key.equals(storedKey(file))) {
            removeFields(editor, file);
        }
        editor.putString(name(file, KEY), key);
        editor.putInt(name(file, FAILURES), failures);
        editor.putLong(name(file, BLOCKED_UNTIL), blockedUntilWallMs);
        editor.putLong(name(file, SERVER_BLOCKED_UNTIL), serverBlockedUntilWallMs);
        editor.putLong(name(file, ATTEMPT_ELAPSED), elapsedMs);
        return editor.commit();
    }

    private String storedKey(PublishedFile file) {
        try {
            return this.preferences.getString(name(file, KEY), null);
        } catch (ClassCastException ex) {
            Log.w(SettingsRows.LOG_TAG, file.name + " cache holds a value of the wrong type");
            return null;
        }
    }

    private long readLong(PublishedFile file, String field) {
        return this.preferences.getLong(name(file, field), CheckAttempts.NEVER_MS);
    }

    private static SharedPreferences.Editor removeOldLayoutKeys(SharedPreferences.Editor editor) {
        for (String key : OLD_LAYOUT_KEYS) {
            editor.remove(key);
        }
        return editor;
    }

    private static void removeFields(SharedPreferences.Editor editor, PublishedFile file) {
        for (String field : FIELDS) {
            editor.remove(name(file, field));
        }
    }

    private static String name(PublishedFile file, String field) {
        return file.keyPrefix + field;
    }

}
