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

import app.hxreborn.extension.shared.patchesmenu.SliderSetting;

public enum GlassSetting implements SliderSetting {

    BLUR_RADIUS("blur_radius", "blur", "Blur radius", "Sets how strongly the page behind the bar blurs.", 7, 25),

    OPACITY("surface_tint", "opacity", "Bar opacity", "Sets how solid the bar is. Lower values show more of the page.",
            60, 100);

    private static final String BLUR_UNSUPPORTED_DESCRIPTION = "Requires Android 12 or later.";

    private final String keySuffix;

    private final String iconSuffix;

    private final String title;

    private final String description;

    private final int defaultValue;

    private final int max;

    GlassSetting(String keySuffix, String iconSuffix, String title, String description, int defaultValue, int max) {
        this.keySuffix = keySuffix;
        this.iconSuffix = iconSuffix;
        this.title = title;
        this.description = description;
        this.defaultValue = defaultValue;
        this.max = max;
    }

    @Override
    public String key() {
        return FloatingBarSetting.keyPrefix() + this.keySuffix;
    }

    @Override
    public String iconName() {
        return FloatingBarSetting.iconPrefix() + this.iconSuffix;
    }

    @Override
    public String title() {
        return this.title;
    }

    @Override
    public String description() {
        return isSupported() ? this.description : BLUR_UNSUPPORTED_DESCRIPTION;
    }

    @Override
    public int max() {
        return this.max;
    }

    @Override
    public int defaultValue() {
        return this.defaultValue;
    }

    @Override
    public int read(Context context) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences == null) {
            return this.defaultValue;
        }
        return Math.max(0, Math.min(this.max, preferences.getInt(key(), this.defaultValue)));
    }

    @Override
    public void write(Context context, int value) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences != null) {
            preferences.edit().putInt(key(), value).apply();
        }
    }

    @Override
    public String label(int value) {
        switch (this) {
            case BLUR_RADIUS:
                return (value == 0) ? "Off" : value + " / " + this.max;
            case OPACITY:
                return value + "%";
            default:
                throw new IllegalStateException("Unknown glass setting " + this);
        }
    }

    @Override
    public boolean isSupported() {
        return this != BLUR_RADIUS || GlassBackdrop.isSupported();
    }

}
