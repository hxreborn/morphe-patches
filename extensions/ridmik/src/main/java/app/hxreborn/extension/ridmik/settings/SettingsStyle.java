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
package app.hxreborn.extension.ridmik.settings;

import android.content.Context;
import android.graphics.Color;

import app.hxreborn.extension.shared.nightmode.NightMode;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private static final int ACCENT = 0xFF43A047;

    private static final int DARK_BACKGROUND = 0xFF121212;

    private static final int LIGHT_CARD_SURFACE = 0xFFF4F4F6;

    private static final int DARK_CARD_SURFACE = 0xFF212121;

    private static final int LIGHT_DIVIDER = 0xFFE0E0E0;

    private static final int DARK_DIVIDER = 0xFF4D4D4D;

    private static final int LIGHT_SECONDARY_TEXT = 0xFF75757A;

    private static final int DARK_SECONDARY_TEXT = 0xFFA6A6A6;

    SettingsStyle(Context context) {
        this(context, NightMode.isActive(context));
    }

    private SettingsStyle(Context context, boolean dark) {
        super(context, dark, dark ? DARK_BACKGROUND : Color.WHITE, dark ? DARK_CARD_SURFACE : LIGHT_CARD_SURFACE,
                dark ? DARK_DIVIDER : LIGHT_DIVIDER, dark ? Color.WHITE : Color.BLACK,
                dark ? DARK_SECONDARY_TEXT : LIGHT_SECONDARY_TEXT, ACCENT);
    }

    private static int backIconDrawable() {
        return 0;
    }

    @Override
    protected int backIconResource() {
        return backIconDrawable();
    }

}
