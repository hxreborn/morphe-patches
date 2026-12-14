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
package app.hxreborn.extension.deepseek.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.nightmode.NightMode;

final class HostTheme {

    static final String DARK_THEME_KEY = "key_dark_theme";

    static final int FOLLOW_SYSTEM = 1;

    static final int DARK = 2;

    static final int LIGHT = 3;

    private HostTheme() {
    }

    static boolean isDark(Context context) {
        return isDark(savedChoice(), NightMode.isActive(context));
    }

    static boolean isDark(int choice, boolean systemDark) {
        switch (choice) {
            case DARK:
                return true;
            case LIGHT:
                return false;
            default:
                return systemDark;
        }
    }

    private static int savedChoice() {
        try {
            SharedPreferences store = store();
            return (store != null) ? store.getInt(DARK_THEME_KEY, FOLLOW_SYSTEM) : FOLLOW_SYSTEM;
        } catch (IllegalStateException ex) {
            Log.w(PatchSettings.LOG_TAG, "Default MMKV store is not ready, following the system theme", ex);
            return FOLLOW_SYSTEM;
        }
    }

    private static SharedPreferences store() {
        return null;
    }

}
