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
package app.hxreborn.extension.showly.settings;

import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;

import app.hxreborn.extension.shared.nightmode.NightMode;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private static final int DARK_CARD_SURFACE = 0xFF1C1C1E;

    private static final int LIGHT_CARD_SURFACE = 0xFFE9ECF0;

    private static final int DARK_RIPPLE = 0x33FFFFFF;

    private static final int LIGHT_RIPPLE = 0x1F000000;

    private static final int DIVIDER_ALPHA_MASK = 0x33FFFFFF;

    SettingsStyle(Context context) {
        this(context, NightMode.isActive(context), themeColor(context, android.R.attr.textColorSecondary));
    }

    private SettingsStyle(Context context, boolean dark, int secondaryText) {
        super(context, dark, themeColor(context, android.R.attr.windowBackground),
                dark ? DARK_CARD_SURFACE : LIGHT_CARD_SURFACE, secondaryText & DIVIDER_ALPHA_MASK,
                themeColor(context, android.R.attr.textColorPrimary), secondaryText, context.getColor(accentColor()),
                dark ? DARK_RIPPLE : LIGHT_RIPPLE, Typeface.create("sans-serif-medium", Typeface.NORMAL));
    }

    private static int accentColor() {
        return 0;
    }

    private static int backIconDrawable() {
        return 0;
    }

    @Override
    protected int backIconResource() {
        return backIconDrawable();
    }

    private static int themeColor(Context context, int attribute) {
        TypedValue value = new TypedValue();
        context.getTheme().resolveAttribute(attribute, value, true);
        return (value.resourceId != 0) ? context.getColor(value.resourceId) : value.data;
    }

}
