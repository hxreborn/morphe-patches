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

import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;

import app.hxreborn.extension.shared.patchesmenu.SliderSetting;

public enum FloatingBarSetting implements SliderSetting {

    HEIGHT("height", "Height", "Sets the bar height relative to the app's own bar.", 40, 100, 60),

    WIDTH("width", "Width", "Sets how much of the screen width the bar spans.", 50, 50, 50),

    BUTTON_SPACING("spacing", "Button spacing", "Sets the space each button takes. Auto fills the width.", 0, 96, 0),

    BOTTOM_MARGIN("margin", "Bottom margin", "Lifts the bar above the bottom edge.", 0, 48, 0),

    EDGE("edge", "Border", "Sets how visible the thin edge around the bar is.", 100, 100, 0);

    private static final int FULL_PERCENT = 100;

    private final String suffix;

    private final String title;

    private final String description;

    private final int defaultValue;

    private final int max;

    private final int offset;

    FloatingBarSetting(String suffix, String title, String description, int defaultValue, int max, int offset) {
        this.suffix = suffix;
        this.title = title;
        this.description = description;
        this.defaultValue = defaultValue;
        this.max = max;
        this.offset = offset;
    }

    static SharedPreferences preferences(Context context) {
        return null;
    }

    static String keyPrefix() {
        return "";
    }

    static String iconPrefix() {
        return "";
    }

    private static boolean isEnabled() {
        return true;
    }

    @Override
    public String key() {
        return keyPrefix() + this.suffix;
    }

    public int value(Context context) {
        return ((isEnabled()) ? read(context) : this.defaultValue) + this.offset;
    }

    @Override
    public String iconName() {
        return iconPrefix() + this.suffix;
    }

    @Override
    public String title() {
        return this.title;
    }

    @Override
    public String description() {
        return this.description;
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
        final SharedPreferences preferences = preferences(context);
        if (preferences == null) {
            return this.defaultValue;
        }
        return Math.max(0, Math.min(this.max, preferences.getInt(key(), this.defaultValue)));
    }

    @Override
    public void write(Context context, int value) {
        final SharedPreferences preferences = preferences(context);
        if (preferences != null) {
            preferences.edit().putInt(key(), value).apply();
        }
    }

    @Override
    public String label(int value) {
        final int shown = value + this.offset;
        switch (this) {
            case HEIGHT:
            case WIDTH:
            case EDGE:
                return shown + "%";
            case BUTTON_SPACING:
                return (shown == 0) ? "Auto" : shown + " dp";
            case BOTTOM_MARGIN:
                return shown + " dp";
            default:
                throw new IllegalStateException("Unknown floating bar setting " + this);
        }
    }

    @Override
    public boolean isSupported() {
        return true;
    }

    public static List<FloatingBarSetting> sizeSettings() {
        return List.of(HEIGHT, WIDTH, BUTTON_SPACING, BOTTOM_MARGIN);
    }

    static float fraction(int percent) {
        return percent / (float) FULL_PERCENT;
    }

}
