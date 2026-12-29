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
package app.hxreborn.extension.kick.settings;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private static final int BACKGROUND = 0xFF090A0B;

    private static final int CARD_SURFACE = 0xFF141517;

    private static final int DIVIDER = 0xFF2F3237;

    private static final int SECONDARY_TEXT = 0xFFA8ADB3;

    private static final int ACCENT = 0xFF53FC18;

    private static final int RIPPLE = 0x1FFFFFFF;

    private static final String FONT = "fonts/Inter.ttf";

    private static final String MEDIUM_WEIGHT = "'wght' 500";

    private final Typeface regular;

    SettingsStyle(Context context) {
        super(context, true, background(context), CARD_SURFACE, DIVIDER, Color.WHITE, SECONDARY_TEXT, ACCENT, RIPPLE,
                medium(context.getAssets()));
        this.regular = regular(context.getAssets());
    }

    private static int background(Context context) {
        PatchToggle amoledTheme = PatchToggle.AMOLED_THEME;
        return (amoledTheme.isApplied() && amoledTheme.isEnabled(context)) ? Color.BLACK : BACKGROUND;
    }

    @Override
    protected Typeface regularTypeface() {
        return this.regular;
    }

    @Override
    protected int backIconResource() {
        return iconResource("hx_kick_ic_back");
    }

    private static Typeface regular(AssetManager assets) {
        return Typeface.createFromAsset(assets, FONT);
    }

    private static Typeface medium(AssetManager assets) {
        return (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) ? regular(assets) : mediumVariation(assets);
    }

    @TargetApi(Build.VERSION_CODES.O)
    @SuppressLint("UseRequiresApi")
    private static Typeface mediumVariation(AssetManager assets) {
        return new Typeface.Builder(assets, FONT).setFontVariationSettings(MEDIUM_WEIGHT).build();
    }

}
