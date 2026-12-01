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
package app.hxreborn.extension.vpnsuper.settings;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.widget.Switch;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    static final int CARD_RADIUS_DP = 12;

    final Typeface regular;

    private final int switchOn;

    private final int switchOff;

    SettingsStyle(Context context) {
        super(context, false, context.getColor(screenBackgroundColor()), context.getColor(cardBackgroundColor()),
                context.getColor(screenBackgroundColor()), context.getColor(primaryTextColor()),
                context.getColor(secondaryTextColor()), context.getColor(switchOnColor()),
                context.getColor(screenBackgroundColor()), hostFont(context, mediumFont(), Typeface.DEFAULT_BOLD));
        this.switchOn = this.accent;
        this.switchOff = context.getColor(switchOffColor());
        this.regular = hostFont(context, regularFont(), Typeface.DEFAULT);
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

    static int switchOffColor() {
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

    Drawable icon(String name) {
        return hostIcon(name, this.primaryText);
    }

    Drawable backIcon() {
        return backIcon(this.primaryText);
    }

    void styleSwitch(Switch control) {
        control.setThumbTintList(checkedTint(this.switchOn, this.switchOff));
        control.setTrackTintList(checkedTint(this.switchOn, this.secondaryText));
    }

    private static Typeface hostFont(Context context, int identifier, Typeface fallback) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return fallback;
        }
        return font(context, identifier);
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
