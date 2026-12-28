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
package app.hxreborn.extension.botim.settings;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    private static final int DARK_RIPPLE = 0x1FFFFFFF;

    private static final int LIGHT_RIPPLE = 0x1F000000;

    private final Typeface regular;

    SettingsStyle(Context context) {
        this(context, isDarkColor(context.getColor(screenBackgroundColor())));
    }

    private SettingsStyle(Context context, boolean dark) {
        super(context, dark, context.getColor(screenBackgroundColor()), context.getColor(cardBackgroundColor()),
                context.getColor(screenBackgroundColor()), context.getColor(primaryTextColor()),
                context.getColor(secondaryTextColor()), context.getColor(switchOnColor()),
                dark ? DARK_RIPPLE : LIGHT_RIPPLE, hostFont(context, mediumFont(), Typeface.DEFAULT_BOLD));
        this.regular = hostFont(context, regularFont(), Typeface.DEFAULT);
    }

    @Override
    protected Typeface regularTypeface() {
        return this.regular;
    }

    @Override
    protected int backIconResource() {
        return backIconDrawable();
    }

    static int screenBackgroundColor() {
        return 0;
    }

    static int cardBackgroundColor() {
        return 0;
    }

    static int primaryTextColor() {
        return 0;
    }

    static int secondaryTextColor() {
        return 0;
    }

    static int switchOnColor() {
        return 0;
    }

    static int regularFont() {
        return 0;
    }

    static int mediumFont() {
        return 0;
    }

    static int backIconDrawable() {
        return 0;
    }

    private static Typeface hostFont(Context context, int identifier, Typeface fallback) {
        return (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) ? fallback : font(context, identifier);
    }

    @TargetApi(Build.VERSION_CODES.O)
    @SuppressLint("UseRequiresApi")
    private static Typeface font(Context context, int identifier) {
        return context.getResources().getFont(identifier);
    }

}
