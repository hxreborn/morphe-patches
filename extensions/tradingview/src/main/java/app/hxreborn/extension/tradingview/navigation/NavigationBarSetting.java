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
package app.hxreborn.extension.tradingview.navigation;

import android.content.Context;

import app.hxreborn.extension.shared.glass.GlassBackdrop;
import app.hxreborn.extension.shared.patchesmenu.SliderSetting;
import app.hxreborn.extension.tradingview.PatchSettings;

public enum NavigationBarSetting implements SliderSetting {

    BLUR_RADIUS("hx_tradingview_ic_blur", "Blur radius", "Sets how strongly the page behind the bar blurs.",
            "floating_navigation_bar_blur_radius", 4, 25),

    OPACITY("hx_tradingview_ic_opacity", "Bar opacity",
            "Sets how solid the bar is. Lower values show more of the page.", "floating_navigation_bar_surface_tint",
            40, 100);

    private static final String BLUR_UNSUPPORTED_DESCRIPTION = "Requires Android 12 or later.";

    private final String key;

    private final String iconName;

    private final String title;

    private final String description;

    private final int defaultValue;

    private final int max;

    NavigationBarSetting(String iconName, String title, String description, String key, int defaultValue, int max) {
        this.iconName = iconName;
        this.title = title;
        this.description = description;
        this.key = key;
        this.defaultValue = defaultValue;
        this.max = max;
    }

    @Override
    public String key() {
        return this.key;
    }

    @Override
    public String iconName() {
        return this.iconName;
    }

    @Override
    public String title() {
        return this.title;
    }

    @Override
    public String title(Context context) {
        return title();
    }

    @Override
    public String description() {
        return isSupported() ? this.description : BLUR_UNSUPPORTED_DESCRIPTION;
    }

    @Override
    public String description(Context context) {
        return description();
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
        return Math.max(0, Math.min(this.max, PatchSettings.preferences(context).getInt(this.key, this.defaultValue)));
    }

    @Override
    public void write(Context context, int value) {
        PatchSettings.preferences(context).edit().putInt(this.key, value).apply();
    }

    @Override
    public String label(int value) {
        switch (this) {
            case BLUR_RADIUS:
                return (value == 0) ? "Off" : value + " / " + this.max;
            case OPACITY:
                return value + "%";
            default:
                throw new IllegalStateException("Unknown navigation bar setting " + this);
        }
    }

    @Override
    public String label(Context context, int value) {
        return label(value);
    }

    @Override
    public boolean isSupported() {
        return this != BLUR_RADIUS || GlassBackdrop.isSupported();
    }

}
