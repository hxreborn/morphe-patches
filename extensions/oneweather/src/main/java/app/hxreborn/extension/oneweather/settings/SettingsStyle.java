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
package app.hxreborn.extension.oneweather.settings;

import android.content.Context;

import app.hxreborn.extension.shared.nightmode.NightMode;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private static final int LIGHT_ACCENT = 0xFF026FD4;

    private static final int DARK_ACCENT = 0xFF1E91FD;

    private static final int LIGHT_BACKGROUND = 0xFFF2F4F8;

    private static final int DARK_BACKGROUND = 0xFF161C26;

    private static final int LIGHT_CARD_SURFACE = 0xFFFFFFFF;

    private static final int DARK_CARD_SURFACE = 0xFF0B0E13;

    private static final int LIGHT_DIVIDER = 0xFFE5E9F0;

    private static final int DARK_DIVIDER = 0xFF393E46;

    private static final int LIGHT_PRIMARY_TEXT = 0xFF161C26;

    private static final int DARK_PRIMARY_TEXT = 0xFFFFFFFF;

    private static final int LIGHT_SECONDARY_TEXT = 0xFF5C6067;

    private static final int DARK_SECONDARY_TEXT = 0xFFB9BBBE;

    SettingsStyle(Context context) {
        this(context, NightMode.isActive(context));
    }

    private SettingsStyle(Context context, boolean dark) {
        super(context, dark, dark ? DARK_BACKGROUND : LIGHT_BACKGROUND, dark ? DARK_CARD_SURFACE : LIGHT_CARD_SURFACE,
                dark ? DARK_DIVIDER : LIGHT_DIVIDER, dark ? DARK_PRIMARY_TEXT : LIGHT_PRIMARY_TEXT,
                dark ? DARK_SECONDARY_TEXT : LIGHT_SECONDARY_TEXT, dark ? DARK_ACCENT : LIGHT_ACCENT);
    }

    private static int backIconDrawable() {
        return 0;
    }

    @Override
    protected int backIconResource() {
        return backIconDrawable();
    }

}
