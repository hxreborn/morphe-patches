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
package app.hxreborn.extension.ultimea.settings;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

public final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private static final int ROW_VERTICAL_PADDING_DP = 14;

    private final Context context;

    private final SettingsStyle style;

    SettingsRows(Context context, SettingsStyle style) {
        super(context, style);
        this.context = context;
        this.style = style;
    }

    void textRow(LinearLayout card, String title) {
        if (card.getChildCount() > 0) {
            View divider = new View(this.context);
            divider.setBackgroundColor(this.style.divider);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
            params.setMarginStart(this.style.dp(SettingsStyle.SCREEN_INSET_DP));
            card.addView(divider, params);
        }
        TextView text = this.style.text(title, SettingsStyle.BODY_SP, this.style.primaryText, null);
        text.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), this.style.dp(ROW_VERTICAL_PADDING_DP),
                this.style.dp(SettingsStyle.SCREEN_INSET_DP), this.style.dp(ROW_VERTICAL_PADDING_DP));
        card.addView(text);
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        Switch toggle = new Switch(this.context);
        toggle.setChecked(checked);
        this.style.styleSwitch(toggle);
        toggle.setOnCheckedChangeListener((button, enabled) -> listener.onChanged(enabled));
        row.addView(toggle, params);
        row.setOnClickListener((view) -> toggle.toggle());
    }

    @Override
    protected LinearLayout createSwitchRow(LinearLayout card, String iconName, String title, String description,
            boolean checked, SwitchChangeListener listener) {
        LinearLayout row = super.createSwitchRow(card, iconName, title, description, checked, listener);
        row.setContentDescription(null);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        ((Switch) row.getChildAt(row.getChildCount() - 1)).setContentDescription(title);
        return row;
    }

    @Override
    protected LinearLayout.LayoutParams switchLayoutParams() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

}
