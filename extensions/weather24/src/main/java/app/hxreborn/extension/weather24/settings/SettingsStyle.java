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
package app.hxreborn.extension.weather24.settings;

import android.content.Context;

import app.hxreborn.extension.shared.nightmode.NightMode;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private static final int ACCENT = 0xFF398FF9;

    private static final int LIGHT_BACKGROUND = 0xFFEFF3F9;

    private static final int DARK_BACKGROUND = 0xFF1E252F;

    private static final int LIGHT_CARD_SURFACE = 0xFFFBFCFE;

    private static final int DARK_CARD_SURFACE = 0xFF14181F;

    private static final int LIGHT_DIVIDER = 0xFFE3E7ED;

    private static final int DARK_DIVIDER = 0xFF404A59;

    private static final int LIGHT_PRIMARY_TEXT = 0xFF27313F;

    private static final int DARK_PRIMARY_TEXT = 0xFFEFF2F5;

    private static final int LIGHT_SECONDARY_TEXT = 0xFF5A6472;

    private static final int DARK_SECONDARY_TEXT = 0xFFA9B1BC;

    SettingsStyle(Context context) {
        this(context, NightMode.isActive(context));
    }

    private SettingsStyle(Context context, boolean dark) {
        super(context, dark, dark ? DARK_BACKGROUND : LIGHT_BACKGROUND, dark ? DARK_CARD_SURFACE : LIGHT_CARD_SURFACE,
                dark ? DARK_DIVIDER : LIGHT_DIVIDER, dark ? DARK_PRIMARY_TEXT : LIGHT_PRIMARY_TEXT,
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
