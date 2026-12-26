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
package app.hxreborn.extension.shared.glass;

import java.util.List;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.SliderSetting;

enum GlassPreset {

    DEFAULT("default", "Default", List.of()), CLEAR("clear", "Clear", List.of(2, 15, 80, 100, 100)),
    FROSTED("frosted", "Frosted", List.of(16, 60, 25, 40, 60)), SOLID("solid", "Solid", List.of(0, 100, 0, 0, 30));

    static final int SETTING_COUNT = 5;

    private static final String LABEL_PREFIX = "preset_";

    private final String key;

    private final String english;

    private final List<Integer> values;

    GlassPreset(String key, String english, List<Integer> values) {
        this.key = key;
        this.english = english;
        this.values = values;
    }

    String label(Context context) {
        return NavigationBarText.text(context, LABEL_PREFIX + this.key, this.english);
    }

    static GlassPreset matching(Context context, List<? extends SliderSetting> settings) {
        for (GlassPreset preset : values()) {
            if (preset.matches(context, settings)) {
                return preset;
            }
        }
        return null;
    }

    void apply(Context context, List<? extends SliderSetting> settings) {
        for (int index = 0; index < settings.size(); index++) {
            final SliderSetting setting = settings.get(index);
            setting.write(context, value(index, setting));
        }
    }

    private boolean matches(Context context, List<? extends SliderSetting> settings) {
        for (int index = 0; index < settings.size(); index++) {
            final SliderSetting setting = settings.get(index);
            if (setting.read(context) != value(index, setting)) {
                return false;
            }
        }
        return true;
    }

    private int value(int index, SliderSetting setting) {
        return this.values.isEmpty() ? setting.defaultValue() : this.values.get(index);
    }

}
