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

import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class AccentSwatch {

    static final int ROW_DP = 20;

    static final int CHOICE_DP = 28;

    private static final int STROKE_DP = 1;

    private AccentSwatch() {
    }

    static Drawable create(SettingsStyle style, AccentPreset preset) {
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(preset.swatchColor());
        circle.setStroke(style.dp(STROKE_DP), style.divider);
        return circle;
    }

}
