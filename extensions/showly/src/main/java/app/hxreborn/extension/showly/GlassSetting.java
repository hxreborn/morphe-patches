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
package app.hxreborn.extension.showly;

import android.content.Context;
import android.os.Build;

enum GlassSetting {

    BLUR_STRENGTH("hx_showly_ic_blur", "Blur strength", "Sets how strongly the content behind the bar blurs.",
            "glass_navigation_bar_blur_strength", 7, 25),

    OPACITY("hx_showly_ic_opacity", "Bar opacity", "Sets how much of the bar color covers the blur.",
            "glass_navigation_bar_opacity", 59, 100);

    private static final String BLUR_UNSUPPORTED_DESCRIPTION = "Requires Android 12 or later.";

    final String iconName;

    final String title;

    final String key;

    final int max;

    private final String description;

    private final int defaultValue;

    GlassSetting(String iconName, String title, String description, String key, int defaultValue, int max) {
        this.iconName = iconName;
        this.title = title;
        this.description = description;
        this.key = key;
        this.defaultValue = defaultValue;
        this.max = max;
    }

    int read(Context context) {
        int value = PatchSettings.preferences(context).getInt(this.key, this.defaultValue);
        return Math.max(0, Math.min(this.max, value));
    }

    void write(Context context, int value) {
        PatchSettings.preferences(context).edit().putInt(this.key, value).apply();
    }

    boolean isSupported() {
        return this != BLUR_STRENGTH || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    String description() {
        return isSupported() ? this.description : BLUR_UNSUPPORTED_DESCRIPTION;
    }

    String label(int value) {
        switch (this) {
            case BLUR_STRENGTH:
                return (value == 0) ? "Off" : value + " / " + this.max;
            case OPACITY:
                return value + "%";
            default:
                throw new IllegalStateException("Unknown glass setting " + this);
        }
    }

}
