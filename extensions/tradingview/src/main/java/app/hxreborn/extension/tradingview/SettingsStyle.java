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
package app.hxreborn.extension.tradingview;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.TypedValue;
import android.widget.Switch;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    static final int CARD_RADIUS_DP = 12;

    final Typeface regular;

    SettingsStyle(Context context) {
        super(context, isDark(context), themeColor(context, backgroundAttr()), themeColor(context, cardAttr()),
                themeColor(context, backgroundAttr()), themeColor(context, textAttr()),
                themeColor(context, secondaryTextAttr()), themeColor(context, accentAttr()),
                themeColor(context, rippleAttr()), themeFont(context, mediumFontAttr(), Typeface.DEFAULT_BOLD));
        this.regular = themeFont(context, regularFontAttr(), Typeface.DEFAULT);
    }

    @Override
    protected Typeface regularTypeface() {
        return this.regular;
    }

    @Override
    public int cardRadiusDp() {
        return CARD_RADIUS_DP;
    }

    @Override
    protected int rippleMaskColor() {
        return this.cardSurface;
    }

    @Override
    protected int backIconResource() {
        return backIconDrawable();
    }

    static int backgroundAttr() {
        return 0;
    }

    static int cardAttr() {
        return 0;
    }

    static int textAttr() {
        return 0;
    }

    static int secondaryTextAttr() {
        return 0;
    }

    static int accentAttr() {
        return 0;
    }

    static int rippleAttr() {
        return 0;
    }

    static int regularFontAttr() {
        return 0;
    }

    static int mediumFontAttr() {
        return 0;
    }

    static int backIconDrawable() {
        return 0;
    }

    Drawable icon(String name) {
        return hostIcon(name, this.primaryText);
    }

    Drawable backIcon() {
        return backIcon(this.primaryText);
    }

    void styleSwitch(Switch control) {
        control.setThumbTintList(checkedTint(this.accent, this.secondaryText));
        control.setTrackTintList(checkedTint(this.accent, this.secondaryText));
    }

    private static boolean isDark(Context context) {
        return brightness(themeColor(context, backgroundAttr())) < brightness(themeColor(context, textAttr()));
    }

    private static int brightness(int color) {
        return Color.red(color) + Color.green(color) + Color.blue(color);
    }

    private static int themeColor(Context context, int attribute) {
        TypedValue value = new TypedValue();
        context.getTheme().resolveAttribute(attribute, value, true);
        if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
            return value.data;
        }
        return context.getColor(value.resourceId);
    }

    private static Typeface themeFont(Context context, int attribute, Typeface fallback) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return fallback;
        }
        TypedValue value = new TypedValue();
        if (!context.getTheme().resolveAttribute(attribute, value, true) || value.resourceId == 0) {
            return fallback;
        }
        return font(context, value.resourceId);
    }

    @TargetApi(Build.VERSION_CODES.O)
    @SuppressLint("UseRequiresApi")
    private static Typeface font(Context context, int identifier) {
        return context.getResources().getFont(identifier);
    }

    private static ColorStateList checkedTint(int checked, int unchecked) {
        return new ColorStateList(new int[][] { { android.R.attr.state_checked }, {} },
                new int[] { checked, unchecked });
    }

}
