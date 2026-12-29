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
package app.hxreborn.extension.kick;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;

public final class PatchSettings {

    public static final String LOG_TAG = "hxKick";

    public static final String AMOLED_THEME = "amoled_theme";

    public static final String KEEP_PLAYING = "keep_playing";

    public static final String REMEMBER_VIDEO_QUALITY = "remember_video_quality";

    public static final String VIDEO_QUALITY = "video_quality";

    private static final String PREFERENCES_NAME = "hx_kick_patches";

    private PatchSettings() {
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context context, String key) {
        return preferences(context).getBoolean(key, true);
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setEnabled(Context context, String key, boolean enabled) {
        return preferences(context).edit().putBoolean(key, enabled).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static boolean resetToDefaults(Context context) {
        SharedPreferences preferences = preferences(context);
        SharedPreferences.Editor editor = preferences.edit().clear();
        if (preferences.contains(VIDEO_QUALITY)) {
            editor.putInt(VIDEO_QUALITY, preferences.getInt(VIDEO_QUALITY, 0));
        }
        return editor.commit();
    }

}
