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
package app.hxreborn.extension.duolingo.settings;

import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private static final String ALWAYS_ON = "Always on";

    private static final String REPATCH_NOTE = "To turn it off, patch again without it";

    private final SettingsStyle style;

    SettingsRows(SettingsStyle style) {
        super(style.context, style);
        this.style = style;
    }

    @Override
    protected float rowDescriptionSizeSp() {
        return SettingsStyle.SUMMARY_SP;
    }

    @Override
    protected float valueSizeSp() {
        return SettingsStyle.VALUE_SP;
    }

    @Override
    protected boolean showMissingIcons() {
        return false;
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        SettingsStyle.Toggle toggle = new SettingsStyle.Toggle(this.style, checked);
        row.addView(toggle, params);
        SettingsStyle.Toggle.describeAsSwitch(row, toggle);
        row.setOnClickListener((view) -> {
            toggle.toggle();
            listener.onChanged(toggle.isChecked());
        });
    }

    @Override
    protected LinearLayout createSwitchRow(LinearLayout card, int iconId, String title, String description,
            boolean checked, SwitchChangeListener listener) {
        LinearLayout row = super.createSwitchRow(card, iconId, title, description, checked, listener);
        row.setContentDescription(null);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        return row;
    }

    void alwaysOnRow(LinearLayout card, String iconName, String patchName, String description) {
        patchStates().report(patchName, true);
        LinearLayout row = patchRow(card, iconName, patchName, description + "\n" + REPATCH_NOTE);
        TextView value = addTrailingValue(row);
        value.setText(ALWAYS_ON);
        showAsDefault(value, true);
    }

    @Override
    public LinearLayout actionRow(LinearLayout card, String iconName, String title, String description,
            Runnable action) {
        LinearLayout row = super.actionRow(card, iconName, title, description, action);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            @SuppressWarnings("NullableProblems")
            public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(view, info);
                info.setClassName(Button.class.getName());
            }
        });
        return row;
    }

}
