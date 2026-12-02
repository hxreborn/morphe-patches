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
package app.hxreborn.extension.readera.settings;

import android.content.Context;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Switch;

import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private static final String RESET_ICON = "restart_alt";

    private final Context context;

    private final SettingsStyle style;

    SettingsRows(Context context, SettingsStyle style) {
        super(context, style);
        this.context = context;
        this.style = style;
    }

    void choiceRow(LinearLayout card, String iconName, String title, String description, String value,
            RestartSetting change, ChoiceSelection action) {
        int position = card.getChildCount();
        actionRow(card, iconName, title, description, () -> action.show(card.getChildAt(position), change));
        addTrailingValue((LinearLayout) card.getChildAt(position)).setText(value);
    }

    void patchChoiceRow(LinearLayout card, String iconName, String patchName, String description, String value,
            RestartSetting change, ChoiceSelection action) {
        patchStates().trackSwitch(patchName, change);
        patchStates().report(patchName, true);
        choiceRow(card, iconName, patchName, description, value, change, action);
    }

    @Override
    protected int resetIconResource() {
        return this.style.iconResource(RESET_ICON);
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        Switch toggle = new Switch(this.context);
        toggle.setChecked(checked);
        this.style.styleSwitch(toggle);
        toggle.setOnCheckedChangeListener((button, enabled) -> listener.onChanged(enabled));
        toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(toggle, params);
        row.setOnClickListener((view) -> toggle.performClick());
    }

}
