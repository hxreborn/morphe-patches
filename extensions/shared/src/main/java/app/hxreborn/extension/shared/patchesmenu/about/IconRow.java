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

import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class IconRow {

    private static final float TITLE_SP = 16f;

    private static final float DETAIL_SP = 14f;

    private static final int MIN_HEIGHT_DP = 56;

    private static final int PADDING_DP = 16;

    private static final int GAP_DP = 16;

    private IconRow() {
    }

    static LinearLayout create(AboutHost host, Drawable icon, String title, String... details) {
        SettingsStyle style = host.style();
        LinearLayout row = new LinearLayout(host.activity());
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(style.dp(MIN_HEIGHT_DP));
        row.setPadding(style.dp(PADDING_DP), style.dp(PADDING_DP), style.dp(PADDING_DP), style.dp(PADDING_DP));
        row.addView(icon(host, icon), iconParams(style, 0));
        LinearLayout labels = new LinearLayout(host.activity());
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(style.text(title, TITLE_SP, style.primaryText, null));
        for (String detail : details) {
            labels.addView(style.text(detail, DETAIL_SP, style.secondaryText, null));
        }
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT,
                1f);
        labelParams.setMarginStart(style.dp(GAP_DP));
        row.addView(labels, labelParams);
        return row;
    }

    static TextView detail(LinearLayout row) {
        return (TextView) ((LinearLayout) row.getChildAt(1)).getChildAt(1);
    }

    static ImageView addTrailingIcon(AboutHost host, LinearLayout row, Drawable icon) {
        ImageView view = icon(host, icon);
        row.addView(view, iconParams(host.style(), GAP_DP));
        return view;
    }

    private static ImageView icon(AboutHost host, Drawable icon) {
        ImageView view = new ImageView(host.activity());
        view.setImageDrawable(icon);
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return view;
    }

    private static LinearLayout.LayoutParams iconParams(SettingsStyle style, int startMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(style.dp(SettingsStyle.ICON_DP),
                style.dp(SettingsStyle.ICON_DP));
        params.setMarginStart(style.dp(startMarginDp));
        return params;
    }

}
