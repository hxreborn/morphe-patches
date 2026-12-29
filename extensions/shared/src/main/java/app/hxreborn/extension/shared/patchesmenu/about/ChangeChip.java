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
package app.hxreborn.extension.shared.patchesmenu.about;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeEntry;
import app.hxreborn.extension.shared.patchesmenu.update.ChangeType;

final class ChangeChip {

    private static final String NEW = "New";

    private static final String FIX = "Fix";

    private static final String BUMP = "Bump";

    private static final float LABEL_SP = 12f;

    private static final int HEIGHT_DP = 24;

    private static final int MIN_WIDTH_DP = 64;

    private static final int START_PADDING_DP = 6;

    private static final int END_PADDING_DP = 8;

    private static final int ICON_DP = 14;

    private static final int ICON_GAP_DP = 4;

    private static final int RADIUS_DP = 8;

    private static final float SCOPE_SP = 13f;

    private static final int TEXT_GAP_DP = 10;

    private ChangeChip() {
    }

    static LinearLayout row(Context context, SettingsStyle style, int chipColor, ChangeEntry change) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(create(context, style, chipColor, change.type));
        LinearLayout block = new LinearLayout(context);
        block.setOrientation(LinearLayout.VERTICAL);
        if (change.scope != null) {
            block.addView(style.text(change.scope, SCOPE_SP, style.secondaryText, null));
        }
        block.addView(style.text(change.text, SettingsStyle.BODY_SP, style.primaryText, null));
        LinearLayout.LayoutParams blockParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT,
                1f);
        blockParams.setMarginStart(style.dp(TEXT_GAP_DP));
        row.addView(block, blockParams);
        return row;
    }

    static void setTexts(LinearLayout row, ChangeEntry change, int accent) {
        LinearLayout block = (LinearLayout) row.getChildAt(1);
        TextView text = (TextView) block.getChildAt(block.getChildCount() - 1);
        TextView scope = (change.scope != null) ? (TextView) block.getChildAt(0) : null;
        if (change.text.contentEquals(text.getText())
                && (scope == null || change.scope.contentEquals(scope.getText()))) {
            return;
        }
        TextWave.change(row, block, accent, () -> {
            text.setText(change.text);
            if (scope != null) {
                scope.setText(change.scope);
            }
        });
    }

    private static View create(Context context, SettingsStyle style, int chipColor, ChangeType type) {
        Drawable icon;
        String label;
        switch (type) {
            case NEW:
                icon = AboutIcons.sparkle(style.primaryText);
                label = MenuStrings.text(context, "hx_menu_change_new", NEW);
                break;
            case FIX:
                icon = AboutIcons.wrench(style.primaryText);
                label = MenuStrings.text(context, "hx_menu_change_fix", FIX);
                break;
            default:
                icon = AboutIcons.upArrow(style.primaryText);
                label = MenuStrings.text(context, "hx_menu_change_bump", BUMP);
                break;
        }
        LinearLayout chip = new LinearLayout(context);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setMinimumWidth(style.dp(MIN_WIDTH_DP));
        chip.setMinimumHeight(style.dp(HEIGHT_DP));
        chip.setPadding(style.dp(START_PADDING_DP), 0, style.dp(END_PADDING_DP), 0);
        chip.setBackground(style.rounded(chipColor, RADIUS_DP));
        ImageView image = new ImageView(context);
        image.setImageDrawable(icon);
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        chip.addView(image, new LinearLayout.LayoutParams(style.dp(ICON_DP), style.dp(ICON_DP)));
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.setMarginStart(style.dp(ICON_GAP_DP));
        chip.addView(style.text(label, LABEL_SP, style.primaryText, style.medium), labelParams);
        chip.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return chip;
    }

}
