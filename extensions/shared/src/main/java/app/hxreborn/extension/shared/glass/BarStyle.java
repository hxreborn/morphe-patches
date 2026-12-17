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

import android.content.Context;

public enum BarStyle {

    LIQUID_GLASS("liquid_glass", "Liquid glass"), MATERIAL_3("material_3", "Material 3");

    private static final String LABEL_PREFIX = "style_";

    private final String key;

    private final String english;

    BarStyle(String key, String english) {
        this.key = key;
        this.english = english;
    }

    public String key() {
        return this.key;
    }

    public String label(Context context) {
        return NavigationBarText.text(context, LABEL_PREFIX + this.key, this.english);
    }

    public static BarStyle fromKey(String key) {
        for (BarStyle style : values()) {
            if (style.key.equals(key)) {
                return style;
            }
        }
        return LIQUID_GLASS;
    }

}
