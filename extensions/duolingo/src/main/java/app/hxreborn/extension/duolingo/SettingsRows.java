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
package app.hxreborn.extension.duolingo;

import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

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
    protected LinearLayout.LayoutParams switchLayoutParams() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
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

    void switchRow(LinearLayout card, String iconName, String key, String patchName, String description,
            RestartSetting setting) {
        boolean enabled = PatchSettings.isEnabled(key, PatchSettings.defaultEnabled(key));
        LinearLayout row = super.switchRow(card, iconName, patchName, description, enabled, setting,
                (checked) -> PatchSettings.setEnabled(key, checked));
        row.setContentDescription(null);
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
    }

    @Override
    public void actionRow(LinearLayout card, String iconName, String title, String description, Runnable action) {
        super.actionRow(card, iconName, title, description, action);
        View row = card.getChildAt(card.getChildCount() - 1);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            @SuppressWarnings("NullableProblems")
            public void onInitializeAccessibilityNodeInfo(View view, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(view, info);
                info.setClassName(Button.class.getName());
            }
        });
    }

    @Override
    public void valueRow(LinearLayout card, String iconName, String label, String value) {
        super.valueRow(card, iconName, label, value);
        card.getChildAt(card.getChildCount() - 1).setContentDescription(label + ", " + value);
    }

}
