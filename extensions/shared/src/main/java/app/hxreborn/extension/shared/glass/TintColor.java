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
import android.graphics.Color;

enum TintColor {

    AUTO("auto", "Auto", 0xFF808080), APP_ACCENT("app_accent", "App accent", 0), BLACK("black", "Black", 0xFF101010),
    WHITE("white", "White", 0xFFFFFFFF), BLUE("blue", "Blue", 0xFF9DB8FF), GREEN("green", "Green", 0xFF9FD8B4),
    PINK("pink", "Pink", 0xFFF2B3CF);

    private static final String LABEL_PREFIX = "tint_";

    private static final float ACCENT_TONE = 0.45f;

    private final String key;

    private final String english;

    private final int color;

    TintColor(String key, String english, int color) {
        this.key = key;
        this.english = english;
        this.color = color;
    }

    String key() {
        return this.key;
    }

    String label(Context context) {
        return NavigationBarText.text(context, (this == AUTO) ? this.key : LABEL_PREFIX + this.key, this.english);
    }

    int swatch(int accent) {
        return (this == APP_ACCENT) ? accent : this.color;
    }

    int fill(int accent, int surface) {
        if (this != APP_ACCENT) {
            return this.color;
        }
        return Color.rgb(blend(Color.red(surface), Color.red(accent)), blend(Color.green(surface), Color.green(accent)),
                blend(Color.blue(surface), Color.blue(accent)));
    }

    static TintColor fromKey(String key) {
        for (TintColor tint : values()) {
            if (tint.key.equals(key)) {
                return tint;
            }
        }
        return AUTO;
    }

    private static int blend(int from, int to) {
        return Math.round(from + (to - from) * ACCENT_TONE);
    }

}
