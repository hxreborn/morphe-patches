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
package app.hxreborn.extension.keepa.settings;

import android.content.Context;
import android.graphics.Typeface;

import app.hxreborn.extension.keepa.theme.KeepaColors;
import app.hxreborn.extension.keepa.theme.ScreenBackground;
import app.hxreborn.extension.shared.nightmode.NightMode;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private static final String BACK_ICON = "hx_keepa_ic_back";

    private static final int DARK_RIPPLE = 0x4060A5FA;

    private static final int LIGHT_RIPPLE = 0x403B82F6;

    SettingsStyle(Context context) {
        this(context, NightMode.isActive(context));
    }

    private SettingsStyle(Context context, boolean dark) {
        this(context, dark, new KeepaColors(dark));
    }

    private SettingsStyle(Context context, boolean dark, KeepaColors colors) {
        super(context, dark, ScreenBackground.color(context), colors.card, colors.border, colors.text, colors.muted,
                colors.accent, dark ? DARK_RIPPLE : LIGHT_RIPPLE,
                Typeface.create("sans-serif-medium", Typeface.NORMAL));
    }

    @Override
    protected int backIconResource() {
        return iconResource(BACK_ICON);
    }

}
