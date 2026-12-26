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
package app.hxreborn.extension.deepseek.settings;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private static final int PREVIEW_MIN_WIDTH_DP = 72;

    private static final float PREVIEW_MAX_WIDTH_FRACTION = 0.5f;

    private final SettingsStyle style;

    SettingsRows(Context context, SettingsStyle style) {
        super(context, style);
        this.style = style;
    }

    @Override
    protected TextView addTrailingValue(LinearLayout row) {
        if (stacksValues()) {
            return super.addTrailingValue(row);
        }
        View labels = row.getChildAt(row.getChildCount() - 1);
        labels.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView value = super.addTrailingValue(row);
        value.setMinWidth(this.style.dp(PREVIEW_MIN_WIDTH_DP));
        int screenWidth = value.getResources().getDisplayMetrics().widthPixels;
        value.setMaxWidth(Math.round(screenWidth * PREVIEW_MAX_WIDTH_FRACTION));
        return value;
    }

}
