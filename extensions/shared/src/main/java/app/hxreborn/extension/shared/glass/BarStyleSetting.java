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
package app.hxreborn.extension.shared.glass;

import android.content.Context;
import android.content.SharedPreferences;

public final class BarStyleSetting {

    private static final String SUFFIX = "style";

    private BarStyleSetting() {
    }

    public static String key() {
        return FloatingBarSetting.keyPrefix() + SUFFIX;
    }

    public static String iconName() {
        return FloatingBarSetting.iconPrefix() + SUFFIX;
    }

    public static BarStyle style(Context context) {
        return style(FloatingBarSetting.preferences(context), FloatingBarSetting.offersStyle());
    }

    static BarStyle style(SharedPreferences preferences, boolean offered) {
        if (!offered || preferences == null) {
            return BarStyle.LIQUID_GLASS;
        }
        return BarStyle.fromKey(preferences.getString(key(), BarStyle.LIQUID_GLASS.key()));
    }

    static void setStyle(SharedPreferences preferences, BarStyle style) {
        if (preferences != null) {
            preferences.edit().putString(key(), style.key()).apply();
        }
    }

    static void reset(SharedPreferences preferences) {
        setStyle(preferences, BarStyle.LIQUID_GLASS);
    }

}
