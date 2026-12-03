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

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class ActionButton extends TextView {

    private static final int HEIGHT_DP = 48;

    private static final int RADIUS_DP = 24;

    private static final int HORIZONTAL_PADDING_DP = 24;

    private static final int ICON_DP = 18;

    private static final int ICON_GAP_DP = 8;

    private ActionButton(Context context) {
        super(context);
    }

    static ActionButton create(SettingsStyle style, Context context, String label, Drawable icon, Runnable onClick) {
        int contentColor = SettingsStyle.contentColorOn(style.accent);
        ActionButton button = new ActionButton(context);
        button.setText(label);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, SettingsStyle.BODY_SP);
        button.setTextColor(contentColor);
        button.setTypeface(style.medium);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(style.dp(HEIGHT_DP));
        button.setPadding(style.dp(HORIZONTAL_PADDING_DP), 0, style.dp(HORIZONTAL_PADDING_DP), 0);
        button.setBackground(new RippleDrawable(
                ColorStateList.valueOf(SettingsStyle.colorWithAlpha(contentColor, SettingsStyle.PRESSED_ALPHA)),
                style.rounded(style.accent, RADIUS_DP), null));
        if (icon != null) {
            icon.setBounds(0, 0, style.dp(ICON_DP), style.dp(ICON_DP));
            button.setCompoundDrawablesRelative(icon, null, null, null);
            button.setCompoundDrawablePadding(style.dp(ICON_GAP_DP));
        }
        button.setOnClickListener((view) -> onClick.run());
        return button;
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return Button.class.getName();
    }

}
