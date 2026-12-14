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
package app.hxreborn.extension.deepseek.whale;

import java.util.Locale;

import app.hxreborn.extension.deepseek.PatchSettings;

public enum WhaleSpeed {

    SLOW(20000, "Slow"), MEDIUM(10000, "Medium"), FAST(4000, "Fast");

    private final int periodMillis;

    private final String label;

    WhaleSpeed(int periodMillis, String label) {
        this.periodMillis = periodMillis;
        this.label = label;
    }

    public String label() {
        return this.label;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    static WhaleSpeed fromKey(String key) {
        for (WhaleSpeed speed : values()) {
            if (speed.key().equals(key)) {
                return speed;
            }
        }
        return MEDIUM;
    }

    static int periodMillis(boolean active, String savedKey) {
        return active ? fromKey(savedKey).periodMillis : 0;
    }

    public static WhaleSpeed saved() {
        return fromKey(PatchSettings.text(PatchSettings.WHALE_SPIN_SPEED));
    }

    public static boolean save(WhaleSpeed speed) {
        return PatchSettings.setText(PatchSettings.WHALE_SPIN_SPEED, speed.key());
    }

}
