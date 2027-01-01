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
package hx.subtitles;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import hx.laboratory.Laboratory;
import hx.platform.PatchSwitches;
import hx.util.Logs;

public final class DefaultSubtitleLanguage {

    public static final String KEY = "default_subtitle_language";

    public static final String MOVIEBOX_CHOICE = "";

    public static final String OFF = "off";

    static final String SELECTED_NAME = "k_subtitle_language";

    static final String DOWNLOAD_STORE = "kv_subtitle";

    static final String DOWNLOADED_CODE = "k_subtitle_select_lan";

    private static final SubtitleLanguage NO_SUBTITLES = new SubtitleLanguage(OFF, OFF, OFF);

    private DefaultSubtitleLanguage() {
    }

    public static String code(Context context) {
        return PatchSwitches.preferences(context).getString(KEY, MOVIEBOX_CHOICE);
    }

    public static boolean save(Context context, String code) {
        SubtitleLanguage language = storedAs(code);
        SubtitleLanguage previous = storedAs(code(context));
        try {
            ClassLoader loader = context.getClassLoader();
            SharedPreferences download = Laboratory.openStore(loader, DOWNLOAD_STORE);
            SharedPreferences selection = Laboratory.openStore(loader, Laboratory.MMKV_APP_ID);
            if (language != null) {
                download.edit().putString(DOWNLOADED_CODE, language.shortCode()).apply();
                selection.edit().putString(SELECTED_NAME, language.name).apply();
            } else if (previous != null) {
                removeIfEqual(download, DOWNLOADED_CODE, previous.shortCode());
                removeIfEqual(selection, SELECTED_NAME, previous.name);
            }
        } catch (ReflectiveOperationException | RuntimeException ex) {
            Log.e(Logs.TAG, "default subtitle language not saved", ex);
            return false;
        }
        return PatchSwitches.preferences(context).edit().putString(KEY, code).commit();
    }

    private static SubtitleLanguage storedAs(String code) {
        return OFF.equals(code) ? NO_SUBTITLES : SubtitleLanguage.withCode(code);
    }

    private static void removeIfEqual(SharedPreferences store, String key, String value) {
        if (value.equals(store.getString(key, null))) {
            store.edit().remove(key).apply();
        }
    }

}
