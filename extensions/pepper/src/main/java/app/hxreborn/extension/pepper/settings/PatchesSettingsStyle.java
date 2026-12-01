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
package app.hxreborn.extension.pepper.settings;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Typeface;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class PatchesSettingsStyle extends SettingsStyle {

    private static final int DARK_RIPPLE = 0x33FFFFFF;

    private static final int LIGHT_RIPPLE = 0x1F000000;

    public PatchesSettingsStyle(Context context) {
        super(context, isDark(context), context.getColor(pageColorId()), context.getColor(cardColorId()),
                context.getColor(dividerColorId()), context.getColor(textColorId()), context.getColor(summaryColorId()),
                context.getColor(accentColorId()), isDark(context) ? DARK_RIPPLE : LIGHT_RIPPLE,
                Typeface.create("sans-serif-medium", Typeface.NORMAL));
    }

    private static boolean isDark(Context context) {
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    @Override
    protected int backIconResource() {
        return backIconId();
    }

    private static int pageColorId() {
        return 0;
    }

    private static int cardColorId() {
        return 0;
    }

    private static int dividerColorId() {
        return 0;
    }

    private static int textColorId() {
        return 0;
    }

    private static int summaryColorId() {
        return 0;
    }

    private static int accentColorId() {
        return 0;
    }

    private static int backIconId() {
        return 0;
    }

}
