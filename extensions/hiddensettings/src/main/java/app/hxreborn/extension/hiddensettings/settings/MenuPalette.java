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
package app.hxreborn.extension.hiddensettings.settings;

import android.content.Context;
import android.content.res.Configuration;

import app.hxreborn.extension.hiddensettings.PatchSettings;

final class MenuPalette {

    private static final int DARK_BACKGROUND = 0xFF1E1F25;

    private static final int AMOLED_BACKGROUND = 0xFF000000;

    private static final int LIGHT_BACKGROUND = 0xFFF5F5F7;

    private static final int DARK_CARD = 0xFF2A2D35;

    private static final int AMOLED_CARD = 0xFF1E2128;

    private static final int LIGHT_CARD = 0xFFFFFFFF;

    private static final int DARK_DIVIDER = 0xFF3A3F52;

    private static final int LIGHT_DIVIDER = 0xFFE8EAF0;

    private static final int DARK_PRIMARY_TEXT = 0xFFE8E9F3;

    private static final int LIGHT_PRIMARY_TEXT = 0xFF3A3F52;

    private static final int DARK_SECONDARY_TEXT = 0xFFA8B0C9;

    private static final int LIGHT_SECONDARY_TEXT = 0xFF5C6275;

    private static final int DARK_ACCENT = 0xFF7B8FB8;

    private static final int LIGHT_ACCENT = 0xFF3A3F52;

    final boolean dark;

    final int screenBackground;

    final int cardSurface;

    final int divider;

    final int primaryText;

    final int secondaryText;

    final int accent;

    private MenuPalette(boolean dark, int screenBackground, int cardSurface) {
        this.dark = dark;
        this.screenBackground = screenBackground;
        this.cardSurface = cardSurface;
        this.divider = dark ? DARK_DIVIDER : LIGHT_DIVIDER;
        this.primaryText = dark ? DARK_PRIMARY_TEXT : LIGHT_PRIMARY_TEXT;
        this.secondaryText = dark ? DARK_SECONDARY_TEXT : LIGHT_SECONDARY_TEXT;
        this.accent = dark ? DARK_ACCENT : LIGHT_ACCENT;
    }

    static MenuPalette read(Context context) {
        if (!isDark(context)) {
            return new MenuPalette(false, LIGHT_BACKGROUND, LIGHT_CARD);
        }
        if (PatchSettings.amoledTheme(context)) {
            return new MenuPalette(true, AMOLED_BACKGROUND, AMOLED_CARD);
        }
        return new MenuPalette(true, DARK_BACKGROUND, DARK_CARD);
    }

    private static boolean isDark(Context context) {
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

}
