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
package app.hxreborn.extension.deepseek.textwave;

import android.content.Context;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

enum WaveSpeed {

    SLOW("slow", 4000L, "Slow"), NORMAL("normal", 2500L, "Normal"), FAST("fast", 1600L, "Fast");

    private static final String LABEL_PREFIX = "hx_deepseek_wave_speed_";

    private final String key;

    private final long periodMs;

    private final String english;

    WaveSpeed(String key, long periodMs, String english) {
        this.key = key;
        this.periodMs = periodMs;
        this.english = english;
    }

    static WaveSpeed fromKey(String key) {
        for (WaveSpeed speed : values()) {
            if (speed.key.equals(key)) {
                return speed;
            }
        }
        return NORMAL;
    }

    static WaveSpeed saved() {
        return fromKey(PatchSettings.text(PatchSettings.TEXT_WAVE_SPEED));
    }

    String key() {
        return this.key;
    }

    long periodMs() {
        return this.periodMs;
    }

    boolean save() {
        return PatchSettings.setText(PatchSettings.TEXT_WAVE_SPEED, this.key);
    }

    String label(Context context) {
        return MenuStrings.text(context, LABEL_PREFIX + this.key, this.english);
    }

}
