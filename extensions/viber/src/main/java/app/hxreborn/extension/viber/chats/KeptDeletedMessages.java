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
package app.hxreborn.extension.viber.chats;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.TextView;

import app.hxreborn.extension.viber.PatchSettings;

@SuppressWarnings("unused")
public final class KeptDeletedMessages {

    private static final String PREFERENCES_NAME = "hx_viber_kept_deleted_messages";

    private static final String KEY_PREFIX = "kept_";

    private static CharSequence editedLabel;

    private KeptDeletedMessages() {
    }

    static int deletedLabelId() {
        return 0;
    }

    public static boolean keep(boolean incoming, long token) {
        if (!incoming || !PatchSettings.keepDeletedMessages()) {
            return false;
        }
        remember(token);
        return true;
    }

    public static boolean updateLabel(TextView label, boolean edited, long token) {
        CharSequence current = label.getText();
        if (isKept(token)) {
            String deleted = label.getContext().getString(deletedLabelId());
            if (!deleted.contentEquals(current)) {
                editedLabel = current;
                label.setText(deleted);
            }
            return true;
        }
        if (editedLabel != null && label.getContext().getString(deletedLabelId()).contentEquals(current)) {
            label.setText(editedLabel);
        }
        return edited;
    }

    private static void remember(long token) {
        SharedPreferences preferences = preferences();
        if (preferences != null) {
            preferences.edit().putBoolean(KEY_PREFIX + token, true).apply();
        }
    }

    private static boolean isKept(long token) {
        SharedPreferences preferences = preferences();
        return preferences != null && preferences.getBoolean(KEY_PREFIX + token, false);
    }

    private static SharedPreferences preferences() {
        Context context = PatchSettings.applicationContext();
        return (context != null) ? context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE) : null;
    }

}
