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
package app.hxreborn.extension.terabox.settings;

import android.content.Context;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private static final int CONTROL_TOUCH_TARGET_DP = 48;

    private final Context context;

    private final SettingsStyle style;

    SettingsRows(Context context, SettingsStyle style) {
        super(context, style);
        this.context = context;
        this.style = style;
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        CheckBox toggle = new CheckBox(this.context);
        this.style.styleSwitch(toggle);
        toggle.setMinWidth(this.style.dp(CONTROL_TOUCH_TARGET_DP));
        toggle.setMinHeight(this.style.dp(CONTROL_TOUCH_TARGET_DP));
        toggle.setChecked(checked);
        toggle.setOnCheckedChangeListener((button, enabled) -> listener.onChanged(enabled));
        row.addView(toggle, params);
        row.setOnClickListener((view) -> toggle.toggle());
    }

    @Override
    protected LinearLayout createSwitchRow(LinearLayout card, String key, String icon, String title, String description,
            boolean checked, SwitchChangeListener listener) {
        LinearLayout row = super.createSwitchRow(card, key, icon, title, description, checked, listener);
        describeRow(row, title, description);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.getChildAt(row.getChildCount() - 1).setContentDescription(title + ". " + description);
        return row;
    }

    private void describeRow(LinearLayout row, String title, String description) {
        row.setContentDescription(title + ". " + description);
        row.getChildAt(1).setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
    }

}
