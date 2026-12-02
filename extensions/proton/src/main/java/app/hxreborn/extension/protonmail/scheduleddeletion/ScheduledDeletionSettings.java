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
package app.hxreborn.extension.protonmail.scheduleddeletion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.protonmail.settings.MailSettings;

final class ScheduledDeletionSettings {

    static final int OFF = 0;
    static final int MINIMUM_SECONDS = 60;
    static final int MAXIMUM_SECONDS = 365 * 86400;

    private static final String INTERVAL_SECONDS = "interval_seconds";

    private static final String LAST_EMPTIED_MS = "last_emptied_ms";

    private static final String SHOW_TOAST = "show_toast";

    private static final String DELETED_IN_BACKGROUND = "deleted_in_background";

    private static final String LABEL_SEPARATOR = ",";

    private ScheduledDeletionSettings() {

    }

    static boolean isActive(Context context) {
        for (String label : ScheduledDeletion.EMPTIED_LABELS) {
            if (isActive(context, label)) {
                return true;
            }
        }
        return false;
    }

    static boolean isActive(Context context, String label) {
        return MailSettings.scheduledDeletion() && intervalSeconds(context, label) > OFF;
    }

    static int intervalSeconds(Context context, String label) {
        final SharedPreferences preferences = preferences(context);
        if (preferences == null) {
            return OFF;
        }

        final String key = intervalKey(label);
        return clamp(
                (preferences.contains(key)) ? preferences.getInt(key, OFF) : preferences.getInt(INTERVAL_SECONDS, OFF));
    }

    static boolean saveIntervalSeconds(Context context, String label, int seconds) {
        if (seconds != OFF && (seconds < MINIMUM_SECONDS || seconds > MAXIMUM_SECONDS)) {
            return false;
        }
        final SharedPreferences preferences = preferences(context);
        if (preferences == null) {
            return false;
        }

        final int previousSeconds = intervalSeconds(context, label);
        final SharedPreferences.Editor editor = preferences.edit().putInt(intervalKey(label), seconds);

        if (seconds != previousSeconds) {
            final long now = System.currentTimeMillis();
            final String emptiedPrefix = key(label, "");
            for (String seen : preferences.getAll().keySet()) {
                if (seen.startsWith(emptiedPrefix)) {
                    editor.putLong(seen, now);
                }
            }
        }
        editor.apply();
        return true;
    }

    static boolean due(Context context, String accountId, String label, long intervalMs) {
        final SharedPreferences preferences = preferences(context);
        if (preferences == null || accountId == null) {
            return false;
        }

        final long lastEmptiedMs = preferences.getLong(key(label, accountId), 0L);
        final long elapsed = System.currentTimeMillis() - lastEmptiedMs;
        if (lastEmptiedMs <= 0L || elapsed < 0L) {
            recordEmptied(context, accountId, label);
            return false;
        }
        return elapsed >= intervalMs;
    }

    static boolean anyLabelDue(Context context, String accountId) {
        for (String label : ScheduledDeletion.EMPTIED_LABELS) {
            final long intervalMs = intervalSeconds(context, label) * 1000L;
            if (intervalMs > 0L && due(context, accountId, label, intervalMs)) {
                return true;
            }
        }
        return false;
    }

    static void recordEmptied(Context context, String accountId, String label) {
        final SharedPreferences preferences = preferences(context);
        if (preferences == null || accountId == null) {
            return;
        }

        preferences.edit().putLong(key(label, accountId), System.currentTimeMillis()).apply();
    }

    static synchronized void addDeletedInBackground(Context context, String accountId, List<String> labels) {
        final SharedPreferences preferences = preferences(context);
        if (preferences == null || accountId == null || labels.isEmpty()) {
            return;
        }

        final List<String> deleted = ScheduledDeletion.combinedLabels(deletedInBackground(preferences, accountId),
                labels);
        preferences.edit()
            .putString(deletedInBackgroundKey(accountId), TextUtils.join(LABEL_SEPARATOR, deleted))
            .apply();
    }

    static synchronized List<String> takeDeletedInBackground(Context context, String accountId) {
        final SharedPreferences preferences = preferences(context);
        if (preferences == null || accountId == null) {
            return new ArrayList<>();
        }

        final List<String> deleted = deletedInBackground(preferences, accountId);
        if (!deleted.isEmpty()) {
            preferences.edit().remove(deletedInBackgroundKey(accountId)).apply();
        }
        return deleted;
    }

    private static List<String> deletedInBackground(SharedPreferences preferences, String accountId) {
        final List<String> stored = Arrays
            .asList(preferences.getString(deletedInBackgroundKey(accountId), "").split(LABEL_SEPARATOR));
        final List<String> deleted = new ArrayList<>();
        for (String label : ScheduledDeletion.EMPTIED_LABELS) {
            if (stored.contains(label)) {
                deleted.add(label);
            }
        }
        return deleted;
    }

    static boolean showsToast(Context context) {
        final SharedPreferences preferences = preferences(context);
        return preferences == null || preferences.getBoolean(SHOW_TOAST, true);
    }

    static void saveShowsToast(Context context, boolean show) {
        final SharedPreferences preferences = preferences(context);
        if (preferences == null) {
            return;
        }

        preferences.edit().putBoolean(SHOW_TOAST, show).apply();
    }

    private static String intervalKey(String label) {
        return INTERVAL_SECONDS + "_" + label;
    }

    private static String deletedInBackgroundKey(String accountId) {
        return DELETED_IN_BACKGROUND + "_" + accountId;
    }

    private static String key(String label, String accountId) {
        return LAST_EMPTIED_MS + "_" + label + "_" + accountId;
    }

    private static int clamp(int seconds) {
        if (seconds <= OFF) {
            return OFF;
        }
        if (seconds < MINIMUM_SECONDS) {
            return MINIMUM_SECONDS;
        }
        return Math.min(seconds, MAXIMUM_SECONDS);
    }

    private static SharedPreferences preferences(Context context) {
        return (context != null) ? context.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
                : null;
    }

}
