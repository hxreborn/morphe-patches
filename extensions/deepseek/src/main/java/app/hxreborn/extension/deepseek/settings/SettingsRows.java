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
package app.hxreborn.extension.deepseek.settings;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private static final int CARD_RADIUS_DP = 20;

    private static final int PREVIEW_MIN_WIDTH_DP = 72;

    private static final float PREVIEW_MAX_WIDTH_FRACTION = 0.5f;

    private final SettingsStyle style;

    private final int pressed;

    SettingsRows(Context context, SettingsStyle style) {
        super(context, style);
        this.style = style;
        this.pressed = (style.primaryText & 0x00FFFFFF) | (SettingsStyle.PRESSED_ALPHA << 24);
    }

    @Override
    public LinearLayout card() {
        LinearLayout group = super.card();
        group.setBackground(this.style.rounded(this.style.cardSurface, CARD_RADIUS_DP));
        group.setClipToOutline(true);
        return group;
    }

    @Override
    public void addRow(LinearLayout group, View row) {
        group.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setBackground(
                new RippleDrawable(ColorStateList.valueOf(this.pressed), null, new ColorDrawable(Color.WHITE)));
    }

    @Override
    protected TextView addTrailingValue(LinearLayout row) {
        View labels = row.getChildAt(row.getChildCount() - 1);
        labels.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView value = super.addTrailingValue(row);
        value.setMinWidth(this.style.dp(PREVIEW_MIN_WIDTH_DP));
        int screenWidth = value.getResources().getDisplayMetrics().widthPixels;
        value.setMaxWidth(Math.round(screenWidth * PREVIEW_MAX_WIDTH_FRACTION));
        return value;
    }

    @Override
    protected int resetIconResource() {
        return this.style.iconResource("hx_deepseek_ic_restart_alt");
    }

}
