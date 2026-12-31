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
package app.hxreborn.extension.readera.settings;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.Switch;

import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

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
        actionRow(card, change.key(), iconName, title, description,
                () -> action.show(card.getChildAt(position), change));
        addTrailingValue((LinearLayout) card.getChildAt(position)).setText(value);
    }

    void patchChoiceRow(LinearLayout card, String iconName, String patchName, String description, String value,
            RestartSetting change, ChoiceSelection action) {
        patchStates().trackSwitch(patchName, change);
        patchStates().report(patchName, true);
        choiceRow(card, iconName, patchName, description, value, change, action);
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        Switch toggle = new Switch(this.context);
        this.style.styleSwitch(toggle);
        attachHostSwitch(row, toggle, checked, listener, params);
    }

}
