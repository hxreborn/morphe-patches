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
package hx.settings;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    static final int SCREEN_BACKGROUND = 0xFF101114;

    static final int CARD_SURFACE = 0xFF1E1F22;

    static final int FIELD_SURFACE = 0xFF2B2C30;

    static final int DIVIDER = 0xFF353638;

    static final int SECONDARY_TEXT = 0xFFA5A5A7;

    static final int ACCENT = 0xFF1FB6FF;

    static final int ERROR_TEXT = 0xFFF2B8B5;

    private static final int RIPPLE = 0x33FFFFFF;

    private static final String BACK_ICON = "hx_moviebox_ic_back";

    SettingsStyle(Context context) {
        super(context, true, SCREEN_BACKGROUND, CARD_SURFACE, DIVIDER, Color.WHITE, SECONDARY_TEXT, ACCENT, RIPPLE,
                Typeface.create("sans-serif-medium", Typeface.NORMAL));
    }

    @Override
    protected int backIconResource() {
        return iconResource(BACK_ICON);
    }

}
