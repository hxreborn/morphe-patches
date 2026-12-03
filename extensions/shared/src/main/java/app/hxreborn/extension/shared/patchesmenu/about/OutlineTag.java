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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class OutlineTag {

    private static final float LABEL_SP = 11f;

    private static final int RADIUS_DP = 8;

    private static final int STROKE_DP = 1;

    private static final int HORIZONTAL_PADDING_DP = 8;

    private static final int VERTICAL_PADDING_DP = 2;

    private static final int OUTLINE_ALPHA = 0x80;

    private OutlineTag() {
    }

    static TextView create(SettingsStyle style, String label) {
        TextView tag = style.text(label, LABEL_SP, style.secondaryText, style.medium);
        GradientDrawable outline = new GradientDrawable();
        outline.setCornerRadius(style.dp(RADIUS_DP));
        outline.setStroke(style.dp(STROKE_DP), SettingsStyle.colorWithAlpha(style.secondaryText, OUTLINE_ALPHA));
        tag.setBackground(outline);
        tag.setPadding(style.dp(HORIZONTAL_PADDING_DP), style.dp(VERTICAL_PADDING_DP), style.dp(HORIZONTAL_PADDING_DP),
                style.dp(VERTICAL_PADDING_DP));
        return tag;
    }

}
