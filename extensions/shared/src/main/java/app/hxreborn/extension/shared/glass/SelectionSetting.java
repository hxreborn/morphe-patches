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

enum SelectionSetting {

    LENS("glass_lens", "Glass lens", "Grows the selection into a magnifying lens while you press or switch tabs.",
            FloatingBarSetting.EDGE, true),

    SWIPE("swipe_between_tabs", "Swipe between tabs", "Lets you drag the selection across the tabs to switch.",
            FloatingBarSetting.WIDTH, true),

    SWITCH_WHILE_DRAGGING("switch_while_dragging", "Switch tabs while dragging",
            "Opens each tab as you drag over it, before you lift your finger. Some apps may feel jumpy.",
            FloatingBarSetting.HEIGHT, false, SWIPE),

    HAPTICS("haptic_feedback", "Haptic feedback", "Ticks when a swipe crosses a tab.",
            FloatingBarSetting.BUTTON_SPACING, true);

    private static final String LENS_UNSUPPORTED_DESCRIPTION = "Requires Android 13 or later.";

    private static final String REQUIREMENT_PREFIX = "Requires ";

    private static final String REQUIREMENT_SUFFIX = ".";

    private final String keySuffix;

    private final String title;

    private final String description;

    private final FloatingBarSetting iconSetting;

    private final boolean defaultEnabled;

    private final SelectionSetting requiredSetting;

    SelectionSetting(String keySuffix, String title, String description, FloatingBarSetting iconSetting,
            boolean defaultEnabled) {
        this(keySuffix, title, description, iconSetting, defaultEnabled, null);
    }

    SelectionSetting(String keySuffix, String title, String description, FloatingBarSetting iconSetting,
            boolean defaultEnabled, SelectionSetting requiredSetting) {
        this.keySuffix = keySuffix;
        this.title = title;
        this.description = description;
        this.iconSetting = iconSetting;
        this.defaultEnabled = defaultEnabled;
        this.requiredSetting = requiredSetting;
    }

    String key() {
        return FloatingBarSetting.keyPrefix() + this.keySuffix;
    }

    String title() {
        return this.title;
    }

    String description() {
        return isSupported() ? this.description : LENS_UNSUPPORTED_DESCRIPTION;
    }

    String requirement() {
        return (this.requiredSetting != null)
                ? REQUIREMENT_PREFIX + this.requiredSetting.title + REQUIREMENT_SUFFIX : null;
    }

    String title(Context context) {
        return NavigationBarText.text(context, this.keySuffix, this.title);
    }

    String description(Context context) {
        if (!isSupported()) {
            return NavigationBarText.text(context, "requires_android_13", LENS_UNSUPPORTED_DESCRIPTION);
        }
        return NavigationBarText.description(context, this.keySuffix, this.description);
    }

    SelectionSetting requiredSetting() {
        return this.requiredSetting;
    }

    String requirement(Context context) {
        return (this.requiredSetting != null) ? NavigationBarText.text(context, "requires",
                REQUIREMENT_PREFIX + "%1$s" + REQUIREMENT_SUFFIX, this.requiredSetting.title(context)) : null;
    }

    String iconName() {
        return this.iconSetting.iconName();
    }

    boolean isEnabledByDefault() {
        return this.defaultEnabled;
    }

    boolean isSupported() {
        return this != LENS || GlassShaders.isSupported();
    }

    boolean isEnabled(Context context) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences == null) {
            return this.defaultEnabled;
        }
        return preferences.getBoolean(key(), this.defaultEnabled);
    }

    boolean isActive(Context context) {
        if (this.requiredSetting != null && !this.requiredSetting.isActive(context)) {
            return false;
        }
        return isSupported() && isEnabled(context);
    }

    void setEnabled(Context context, boolean enabled) {
        final SharedPreferences preferences = FloatingBarSetting.preferences(context);
        if (preferences != null) {
            preferences.edit().putBoolean(key(), enabled).apply();
        }
    }

}
