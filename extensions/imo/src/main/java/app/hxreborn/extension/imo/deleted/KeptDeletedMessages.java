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
package app.hxreborn.extension.imo.deleted;

import java.util.Map;
import java.util.WeakHashMap;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

@SuppressWarnings("unused")
public final class KeptDeletedMessages {

    private static final String PREFERENCES = "hx_kept_deleted_messages";

    private static final String RECEIVED = "RECEIVED";

    private static final String DELETED_FOR_EVERYONE = "REVOKE";

    private static final String LABEL_SEPARATOR = " | ";

    private static final Map<TextView, String> SHOWN_TIMES = new WeakHashMap<>();

    private KeptDeletedMessages() {

    }

    public static boolean keep(Object message, Object direction, Object deleteType) {
        if (message == null) {
            return false;
        }
        final String key = keyOf(message);
        if (!isDeletedBySender(direction, deleteType)) {
            preferences().edit().remove(key).apply();
            return false;
        }
        if (!preferences().contains(key)) {
            preferences().edit().putBoolean(key, true).apply();
            new Handler(Looper.getMainLooper()).post(() -> markShownTimes(key));
        }
        return true;
    }

    public static boolean isKept(Object message) {
        return message != null && preferences().contains(keyOf(message));
    }

    public static void showTime(TextView label, String time, Object message) {
        final String key = keyOf(message);
        SHOWN_TIMES.put(label, key);
        label.setText(preferences().contains(key) ? withDeletedLabel(label, time) : time);
    }

    static boolean isDeletedBySender(Object direction, Object deleteType) {
        return RECEIVED.equals(String.valueOf(direction)) && DELETED_FOR_EVERYONE.equals(String.valueOf(deleteType));
    }

    private static void markShownTimes(String key) {
        for (Map.Entry<TextView, String> shown : SHOWN_TIMES.entrySet()) {
            if (key.equals(shown.getValue())) {
                final TextView label = shown.getKey();
                label.setText(withDeletedLabel(label, label.getText()));
            }
        }
    }

    private static String withDeletedLabel(TextView label, CharSequence time) {
        return label.getResources().getString(deletedLabelId()) + LABEL_SEPARATOR + time;
    }

    private static String keyOf(Object message) {
        return chatIdOf(message) + ":" + timestampOf(message);
    }

    private static SharedPreferences preferences() {
        return context().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    static Context context() {
        return null;
    }

    static String chatIdOf(Object message) {
        return null;
    }

    static long timestampOf(Object message) {
        return 0;
    }

    static int deletedLabelId() {
        return 0;
    }

}
