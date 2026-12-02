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
package app.hxreborn.extension.proton.settings;

import android.content.Context;
import android.graphics.Typeface;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.theme.PatchesTheme;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private static final int DARK_RIPPLE = 0x33FFFFFF;

    private static final int LIGHT_RIPPLE = 0x1F000000;

    SettingsStyle(Context context, int background, int surface, int primary, int secondary) {
        super(context, PatchesTheme.isDark(background), background, surface, background, primary, secondary,
                AccentColor.getAccentColor(PatchesTheme.isDark(background)),
                PatchesTheme.isDark(background) ? DARK_RIPPLE : LIGHT_RIPPLE,
                Typeface.create("sans-serif-medium", Typeface.NORMAL));
    }

    @Override
    protected int backIconResource() {
        return PatchesTheme.backArrowDrawable();
    }

}
