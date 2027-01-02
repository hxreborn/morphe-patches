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

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.ListView;
import android.widget.TextView;

public final class MaterialDialogStyle {

    private static final int CORNER_DP = 28;

    private static final int MAX_WIDTH_DP = 560;

    private static final float HEADLINE_SP = 24f;

    private static final float BODY_SP = 14f;

    private static final float LABEL_SP = 14f;

    private static final float LABEL_LETTER_SPACING = 0.00714f;

    private static final int DISABLED_ALPHA = 97;

    private MaterialDialogStyle() {
    }

    public static void apply(AlertDialog dialog, SettingsStyle style) {
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(style.rounded(style.cardSurface, CORNER_DP));
            int maxWidth = style.dp(MAX_WIDTH_DP);
            if (window.getDecorView().getResources().getDisplayMetrics().widthPixels > maxWidth) {
                window.setLayout(maxWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
        }
        View content = dialog.findViewById(systemId("contentPanel"));
        if (content != null) {
            content.setMinimumHeight(0);
        }
        TextView headline = dialog.findViewById(systemId("alertTitle"));
        if (headline != null) {
            headline.setSingleLine(false);
            headline.setTextSize(TypedValue.COMPLEX_UNIT_SP, HEADLINE_SP);
            headline.setTextColor(style.primaryText);
            headline.setTypeface(style.regularTypeface());
        }
        TextView body = dialog.findViewById(android.R.id.message);
        if (body != null) {
            body.setTextSize(TypedValue.COMPLEX_UNIT_SP, BODY_SP);
            body.setTextColor(style.secondaryText);
        }
        styleAction(dialog.getButton(AlertDialog.BUTTON_POSITIVE), style);
        styleAction(dialog.getButton(AlertDialog.BUTTON_NEGATIVE), style);
        styleAction(dialog.getButton(AlertDialog.BUTTON_NEUTRAL), style);
        tintChoices(dialog, style);
    }

    public static void tintChoices(AlertDialog dialog, SettingsStyle style) {
        ListView list = dialog.getListView();
        if (list != null) {
            tintChoices(list, style);
        }
    }

    public static void tintChoices(ListView list, SettingsStyle style) {
        ColorStateList tint = new ColorStateList(new int[][] { { android.R.attr.state_checked }, {} },
                new int[] { style.accent, style.secondaryText });
        for (int index = 0; index < list.getChildCount(); index++) {
            tintChoice(list.getChildAt(index), tint);
        }
        list.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
            @Override
            public void onChildViewAdded(View parent, View child) {
                tintChoice(child, tint);
            }

            @Override
            public void onChildViewRemoved(View parent, View child) {
            }
        });
    }

    private static void tintChoice(View child, ColorStateList tint) {
        if (child.findViewById(android.R.id.text1) instanceof CheckedTextView choice) {
            choice.setCompoundDrawableTintList(tint);
            choice.setCheckMarkTintList(tint);
        }
    }

    private static void styleAction(Button action, SettingsStyle style) {
        if (action == null) {
            return;
        }
        action.setAllCaps(false);
        action.setTextColor(actionColors(style.accentText));
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_SP);
        action.setLetterSpacing(LABEL_LETTER_SPACING);
        action.setTypeface(style.medium);
    }

    private static ColorStateList actionColors(int enabled) {
        return new ColorStateList(new int[][] { { -android.R.attr.state_enabled }, {} },
                new int[] { SettingsStyle.colorWithAlpha(enabled, DISABLED_ALPHA), enabled });
    }

    @SuppressLint("DiscouragedApi")
    private static int systemId(String name) {
        return Resources.getSystem().getIdentifier(name, "id", "android");
    }

}
