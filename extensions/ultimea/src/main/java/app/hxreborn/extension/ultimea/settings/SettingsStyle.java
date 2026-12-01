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
package app.hxreborn.extension.ultimea.settings;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;

import app.hxreborn.extension.ultimea.theme.AccentColor;

public final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private static final int DARK_SCREEN_BACKGROUND = 0xFF121212;

    private static final int DARK_CARD_SURFACE = 0xFF1E1E1E;

    private static final int LIGHT_CARD_SURFACE = 0xFFEBEBEE;

    private static final int DARK_DIVIDER = 0xFF2C2C2C;

    private static final int LIGHT_DIVIDER = 0xFFE2E2E2;

    private static final int LIGHT_PRIMARY_TEXT = 0xFF121212;

    private static final int DARK_SECONDARY_TEXT = 0xFFBFBFBF;

    private static final int LIGHT_SECONDARY_TEXT = 0xFF5C5C5C;

    private static final int DARK_RIPPLE = 0x33FFFFFF;

    private static final int LIGHT_RIPPLE = 0x1F000000;

    private static final int LIGHT_SCREEN_BACKGROUND = 0xFFF6F6F6;

    private final Context context;

    public SettingsStyle(Context context) {
        this(context, isDark(context));
    }

    private SettingsStyle(Context context, boolean dark) {
        super(context, dark, pageBackground(dark), dark ? DARK_CARD_SURFACE : LIGHT_CARD_SURFACE,
                dark ? DARK_DIVIDER : LIGHT_DIVIDER, dark ? Color.WHITE : LIGHT_PRIMARY_TEXT,
                dark ? DARK_SECONDARY_TEXT : LIGHT_SECONDARY_TEXT, AccentColor.primary(context, dark),
                dark ? DARK_RIPPLE : LIGHT_RIPPLE, Typeface.create("sans-serif-medium", Typeface.NORMAL));
        this.context = context;
    }

    private static boolean isDark(Context context) {
        return darkThemeApplied() || (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int pageBackground(boolean dark) {
        if (darkThemeApplied()) {
            return themedPageBackground();
        }
        return dark ? DARK_SCREEN_BACKGROUND : LIGHT_SCREEN_BACKGROUND;
    }

    private static boolean darkThemeApplied() {
        return false;
    }

    private static int themedPageBackground() {
        return DARK_SCREEN_BACKGROUND;
    }

    @Override
    protected int backIconResource() {
        return this.context.getResources()
            .getIdentifier("hx_ultimea_ic_back", "drawable", this.context.getPackageName());
    }

}
