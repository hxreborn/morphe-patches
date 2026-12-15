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

    HEIGHT("height", "Height", "Sets the bar height relative to the app's own bar", 40, 40, 100, 60),

    WIDTH("width", "Width", "Sets the bar width, from the narrowest fit for its buttons to the full width", 0, 0, 50,
            0),

    BUTTON_SPACING("spacing", "Button spacing", "Sets the space each button takes. Auto fills the width", 0, 0, 96, 0),

    BOTTOM_MARGIN("margin", "Bottom margin", "Lifts the bar above the bottom edge", 0, 0, 48, 0),

    EDGE("edge", "Border", "Sets how visible the thin edge around the bar is", 100, 0, 100, 0);

    public static final String STYLED_SWITCH_DESCRIPTION = "Shows the bottom tabs in a floating bar over the page, "
            + "as Liquid glass or Material 3. Glass blur requires Android 12 or later, "
            + "and the glass lens requires Android 13 or later";

    private static final int FULL_PERCENT = 100;

    private static final String AUTO_LABEL = "Auto";

    private final String suffix;

    private final String title;

    private final String description;

    private final int defaultValue;

    private final int min;

    private final int max;

    private final int offset;

    FloatingBarSetting(String suffix, String title, String description, int defaultValue, int min, int max,
            int offset) {
        this.suffix = suffix;
        this.title = title;
        this.description = description;
        this.defaultValue = defaultValue;
        this.min = min;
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

    static boolean offersStyle() {
        return false;
    }

    @Override
    public String key() {
        return keyPrefix() + this.suffix;
    }

    public int value(Context context) {
        return ((isEnabled()) ? read(context) : defaultValue()) + this.min + this.offset;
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
    public String title(Context context) {
        return NavigationBarText.text(context, this.suffix, this.title);
    }

    @Override
    public String description(Context context) {
        return NavigationBarText.description(context, this.suffix, this.description);
    }

    @Override
    public String label(Context context, int value) {
        if (this == BUTTON_SPACING && value + this.min + this.offset == 0) {
            return NavigationBarText.text(context, "auto", AUTO_LABEL);
        }
        return label(value);
    }

    @Override
    public int max() {
        return this.max - this.min;
    }

    @Override
    public int defaultValue() {
        return this.defaultValue - this.min;
    }

    @Override
    public int read(Context context) {
        final SharedPreferences preferences = preferences(context);
        if (preferences == null) {
            return defaultValue();
        }
        return Math.max(this.min, Math.min(this.max, preferences.getInt(key(), this.defaultValue))) - this.min;
    }

    @Override
    public void write(Context context, int value) {
        final SharedPreferences preferences = preferences(context);
        if (preferences != null) {
            preferences.edit().putInt(key(), value + this.min).apply();
        }
    }

    @Override
    public String label(int value) {
        final int shown = value + this.min + this.offset;
        switch (this) {
            case HEIGHT:
            case EDGE:
                return shown + "%";
            case WIDTH:
                return Math.round(fractionOfRange(shown) * FULL_PERCENT) + "%";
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

    float fractionOfRange(int value) {
        return value / (float) max();
    }

    static float fraction(int percent) {
        return percent / (float) FULL_PERCENT;
    }

}
