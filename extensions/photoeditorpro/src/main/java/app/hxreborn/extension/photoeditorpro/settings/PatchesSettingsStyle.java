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
package app.hxreborn.extension.photoeditorpro.settings;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

public final class PatchesSettingsStyle extends SettingsStyle {

    public static final int PAGE = Color.parseColor("#111111");

    private static final int CARD = Color.parseColor("#1E1E22");

    private static final int DIVIDER = Color.parseColor("#323232");

    private static final int PRIMARY_TEXT = Color.parseColor("#F3F3F3");

    private static final int SECONDARY_TEXT = Color.parseColor("#86888D");

    private static final int RIPPLE = 0x33FFFFFF;

    private static final String BACK_ICON = "hx_photoeditorpro_ic_back";

    public PatchesSettingsStyle(Context context) {
        super(context, true, PAGE, CARD, DIVIDER, PRIMARY_TEXT, SECONDARY_TEXT, context.getColor(accentColorId()),
                RIPPLE, Typeface.create("sans-serif-medium", Typeface.NORMAL));
    }

    @Override
    protected int backIconResource() {
        return iconResource(BACK_ICON);
    }

    private static int accentColorId() {
        return 0;
    }

}
