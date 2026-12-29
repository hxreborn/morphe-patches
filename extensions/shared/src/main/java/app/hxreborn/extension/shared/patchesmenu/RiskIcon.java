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
package app.hxreborn.extension.shared.patchesmenu;

import android.content.Context;
import android.view.Gravity;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;

final class RiskIcon extends FrameLayout {

    static final int MIN_WIDTH_DP = 48;

    private static final int LIGHT_MARK = 0xFFB45309;

    private static final int DARK_MARK = 0xFFFFB95C;

    private static final int MARK_DP = 19;

    private static final int MARK_RING_DP = 2;

    private static final int MARK_OVERHANG_END_DP = 9;

    private static final int MARK_OVERHANG_BOTTOM_DP = 8;

    private static final int RIPPLE_RADIUS_DP = 28;

    private static final String EXCLAMATION_IN_CIRCLE = "M 12 0 C 18.63 0 24 5.37 24 12 C 24 18.63 18.63 24 12 24 "
            + "C 5.37 24 0 18.63 0 12 C 0 5.37 5.37 0 12 0 Z M 10.6 5 L 13.4 5 L 13.4 13.6 L 10.6 13.6 Z "
            + "M 10.6 16.2 L 13.4 16.2 L 13.4 19 L 10.6 19 Z";

    RiskIcon(Context context, SettingsStyle style, ImageView icon, int iconStart) {
        super(context);
        int iconSize = style.dp(SettingsStyle.ICON_DP);
        LayoutParams iconParams = new LayoutParams(iconSize, iconSize, Gravity.START | Gravity.CENTER_VERTICAL);
        iconParams.setMarginStart(iconStart);
        addView(icon, iconParams);
        int markSize = style.dp(MARK_DP);
        LayoutParams markParams = new LayoutParams(markSize, markSize, Gravity.START | Gravity.CENTER_VERTICAL);
        markParams.setMarginStart(iconStart + iconSize + style.dp(MARK_OVERHANG_END_DP) - markSize);
        markParams.topMargin = iconSize / 2 + style.dp(MARK_OVERHANG_BOTTOM_DP) - markSize / 2;
        addView(mark(context, style), markParams);
        setBackground(style.ripple(RIPPLE_RADIUS_DP));
    }

    private static ImageView mark(Context context, SettingsStyle style) {
        ImageView mark = new ImageView(context);
        mark.setImageDrawable(new PathIcon(markColor(style.dark), null, EXCLAMATION_IN_CIRCLE, false));
        int ring = style.dp(MARK_RING_DP);
        mark.setPadding(ring, ring, ring, ring);
        mark.setBackground(style.rounded(style.cardSurface, MARK_DP));
        mark.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        return mark;
    }

    static int markColor(boolean dark) {
        return dark ? DARK_MARK : LIGHT_MARK;
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return Button.class.getName();
    }

}
