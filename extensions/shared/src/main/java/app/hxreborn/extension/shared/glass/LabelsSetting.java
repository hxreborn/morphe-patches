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

public final class LabelsSetting {

    private static final String ICON_SUFFIX = "labels";

    private static final String KEY_SUFFIX = "labels_mode";

    private LabelsSetting() {
    }

    public static String key() {
        return FloatingBarSetting.keyPrefix() + KEY_SUFFIX;
    }

    public static String iconName() {
        return FloatingBarSetting.iconPrefix() + ICON_SUFFIX;
    }

    public static LabelsMode mode(Context context) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences == null) {
            return LabelsMode.ALWAYS;
        }
        return LabelsMode.fromKey(preferences.getString(key(), LabelsMode.ALWAYS.key()));
    }

    public static boolean isShown(Context context) {
        return mode(context).showsLabels();
    }

    public static void setShown(Context context, boolean shown) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences != null) {
            preferences.edit().putString(key(), (shown ? LabelsMode.ALWAYS : LabelsMode.NONE).key()).apply();
        }
    }

    public static void reset(Context context) {
        setShown(context, true);
    }

}
