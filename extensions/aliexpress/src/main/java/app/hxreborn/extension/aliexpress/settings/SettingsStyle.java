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
package app.hxreborn.extension.aliexpress.settings;

import android.content.Context;
import android.graphics.Typeface;
import android.widget.CompoundButton;
import android.widget.TextView;

final class SettingsStyle extends app.hxreborn.extension.shared.patchesmenu.SettingsStyle {

    final boolean lightScreen;

    private final Typeface regular;

    SettingsStyle(Context context, TextView nativeTitle) {
        this(context, new SettingsColors(context, nativeTitle, whiteColor(), lightGrayColor(), brandColor()));
    }

    private SettingsStyle(Context context, SettingsColors colors) {
        super(context, !colors.lightScreen, colors.screenBackground, colors.cardSurface, colors.divider,
                colors.primaryText, colors.secondaryText, colors.accent, colors.rippleColor, colors.medium);
        this.lightScreen = colors.lightScreen;
        this.regular = colors.regular;
    }

    @Override
    protected Typeface regularTypeface() {
        return this.regular;
    }

    @Override
    protected int rippleMaskColor() {
        return this.primaryText;
    }

    @Override
    protected int backIconResource() {
        return iconResource("hx_aliexpress_ic_back");
    }

    static int whiteColor() {
        return 0;
    }

    static int lightGrayColor() {
        return 0;
    }

    static int brandColor() {
        return 0;
    }

    static CompoundButton createSwitch(Context context) {
        return null;
    }

}
