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
package app.hxreborn.extension.deepseek.theme;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class AccentTheme {

    private static final int ARGB_SHIFT = 32;

    private static final long COLOR_SPACE_MASK = 0xFFFFFFFFL;

    private static volatile AccentPreset selected;

    private AccentTheme() {
    }

    public static long accentPacked(long packed) {
        if ((packed & COLOR_SPACE_MASK) != 0) {
            return packed;
        }
        return accent(packed >>> ARGB_SHIFT) << ARGB_SHIFT;
    }

    public static long accent(long argb) {
        if (!AccentColors.isStock(argb)) {
            return argb;
        }
        AccentPreset preset = selected;
        if (preset == null) {
            if (PatchSettings.applicationContext() == null) {
                return argb;
            }
            preset = AccentPreset.active();
            selected = preset;
        }
        return preset.recolor(argb);
    }

}
