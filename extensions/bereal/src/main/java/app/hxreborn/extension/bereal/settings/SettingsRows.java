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
package app.hxreborn.extension.bereal.settings;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.LinearLayout;
import android.widget.Switch;

import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private static final int TOGGLE_START_MARGIN_DP = 16;

    private final Context context;

    private final SettingsStyle style;

    private final Runnable onSwitched;

    SettingsRows(Context context, SettingsStyle style, Runnable onSwitched) {
        super(context, style);
        this.context = context;
        this.style = style;
        this.onSwitched = onSwitched;
    }

    @Override
    public LinearLayout card() {
        final LinearLayout card = new ColumnLayout(this.context,
                this.style.dp(SettingsStyle.CONTENT_MAX_DP - 2 * SettingsStyle.SCREEN_INSET_DP));
        final LinearLayout.LayoutParams params = fullWidth();
        params.gravity = Gravity.CENTER_HORIZONTAL;
        card.setLayoutParams(params);
        return card;
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        final HostToggle toggle = displayToggle(checked);
        toggle.setOnCheckedChangeListener((button, enabled) -> {
            listener.onChanged(enabled);
            this.onSwitched.run();
        });
        row.addView(toggle, params);
        row.setOnClickListener((view) -> toggle.toggle());
    }

    @Override
    protected boolean showMissingIcons() {
        return false;
    }

    void alwaysOnRow(LinearLayout card, String key, String iconName, String title, String description) {
        patchStates().report(title, true);
        final LinearLayout row = patchRow(card, key, iconName, title, description);
        final HostToggle toggle = displayToggle(true);
        toggle.setEnabled(false);
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginStart(this.style.dp(TOGGLE_START_MARGIN_DP));
        row.addView(toggle, params);
        row.setContentDescription(title + ", always on, " + description);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            @SuppressWarnings({ "NullableProblems", "deprecation" })
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Switch.class.getName());
                info.setCheckable(true);
                info.setChecked(true);
                info.setEnabled(false);
            }
        });
    }

    LinearLayout addPanel(LinearLayout card, View row, View panel) {
        card.removeView(row);
        row.setBackground(this.style.ripple(SettingsStyle.CARD_RADIUS_DP));
        final LinearLayout group = new LinearLayout(this.context);
        group.setOrientation(LinearLayout.VERTICAL);
        group.addView(row, fullWidth());
        group.addView(panel, fullWidth());
        addRow(card, group);
        return group;
    }

    private static LinearLayout.LayoutParams fullWidth() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private HostToggle displayToggle(boolean checked) {
        final HostToggle toggle = new HostToggle(this.context);
        toggle.setChecked(checked);
        toggle.setClickable(false);
        toggle.setFocusable(false);
        toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return toggle;
    }

}
