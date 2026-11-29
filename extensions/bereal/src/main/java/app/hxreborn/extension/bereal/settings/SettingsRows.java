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
package app.hxreborn.extension.bereal.settings;

import android.content.Context;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import app.morphe.extension.shared.settings.BooleanSetting;

import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

@SuppressWarnings("UnusedReturnValue")
final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private static final int ROW_MIN_HEIGHT_DP = 56;

    private static final int ICON_END_MARGIN_DP = 16;

    private final Context context;

    private final SettingsStyle style;

    SettingsRows(Context context, SettingsStyle style) {
        super(context, style);
        this.context = context;
        this.style = style;
    }

    @Override
    public TextView sectionHeader(String title) {
        final TextView header = this.style.text(title, SettingsStyle.SECTION_SP, SettingsStyle.SECONDARY_TEXT,
                this.style.fonts.medium);
        header.setAllCaps(true);
        header.setLetterSpacing(0.08f);
        header.setPadding(this.style.dp(4), this.style.dp(20), 0, this.style.dp(8));
        SettingsStyle.markHeading(header);
        return header;
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        HostToggle toggle = displayToggle(checked);
        toggle.setOnCheckedChangeListener((button, enabled) -> listener.onChanged(enabled));
        row.addView(toggle, params);
        pressable(row, toggle::toggle);
    }

    @Override
    protected int minimumRowHeightDp() {
        return ROW_MIN_HEIGHT_DP;
    }

    @Override
    protected boolean showMissingIcons() {
        return false;
    }

    @Override
    protected void configureRowIconParams(LinearLayout.LayoutParams params) {
        params.rightMargin = this.style.dp(ICON_END_MARGIN_DP);
    }

    void divider(LinearLayout card) {
        final View divider = new View(this.context);
        divider.setBackgroundColor(SettingsStyle.DIVIDER);
        final LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        params.leftMargin = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        card.addView(divider, params);
    }

    Row switchRow(LinearLayout card, String iconName, String title, String description, String chip,
            BooleanSetting setting, RestartSetting change, Runnable onChanged) {
        final HostToggle toggle = displayToggle(setting.get());
        final Row row = baseRow(card, iconName, title, description, chip, chip, toggle);
        toggle.setOnCheckedChangeListener((button, checked) -> {
            setting.save(checked);
            onChanged.run();
            change.changed();
            row.view.sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
        });
        row.view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            @SuppressWarnings({ "NullableProblems", "deprecation" })
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Switch.class.getName());
                info.setCheckable(true);
                info.setChecked(toggle.isChecked());
            }
        });
        pressable(row.view, toggle::toggle);
        return row;
    }

    Row alwaysOnRow(LinearLayout card, String iconName, String title, String description) {
        final HostToggle toggle = displayToggle(true);
        toggle.setEnabled(false);
        final Row row = baseRow(card, iconName, title, description, "always on", null, toggle);
        row.view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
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
        return row;
    }

    Row action(LinearLayout card, String iconName, String title, String description, Runnable action) {
        final Row row = baseRow(card, iconName, title, description, null, null, null);
        row.view.setAccessibilityDelegate(buttonDelegate());
        pressable(row.view, action);
        return row;
    }

    Row textRow(LinearLayout card, String iconName, String title, String description) {
        return baseRow(card, iconName, title, description, null, null, null);
    }

    Row value(LinearLayout card, String iconName, String title, String value) {
        final Row row = baseRow(card, iconName, title, "", null, null, null);
        row.setValue(value);
        return row;
    }

    private Row baseRow(LinearLayout card, String iconName, String title, String description, String spokenState,
            String chip, View trailing) {
        if (card.getChildCount() > 0) {
            divider(card);
        }
        final LinearLayout row = createRowContainer(this.style.iconResource(iconName));

        final LinearLayout labels = new LinearLayout(this.context);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.addView(this.style.text(title, SettingsStyle.ROW_TITLE_SP, SettingsStyle.PRIMARY_TEXT,
                this.style.fonts.medium));
        if (chip != null) {
            final LinearLayout.LayoutParams chipParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            chipParams.topMargin = this.style.dp(4);
            labels.addView(this.style.chip(chip), chipParams);
        }
        final TextView value = this.style.text("", SettingsStyle.BODY_SP, SettingsStyle.PRIMARY_TEXT,
                this.style.fonts.regular);
        value.setPadding(0, this.style.dp(2), 0, 0);
        value.setSingleLine(true);
        value.setEllipsize(TextUtils.TruncateAt.END);
        value.setVisibility(View.GONE);
        labels.addView(value);
        if (!description.isEmpty()) {
            final TextView body = this.style.text(description, SettingsStyle.BODY_SP, SettingsStyle.SECONDARY_TEXT,
                    this.style.fonts.regular);
            body.setPadding(0, this.style.dp(2), 0, 0);
            labels.addView(body);
        }
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (trailing != null) {
            row.addView(trailing);
        }
        card.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return new Row(row, value, title, description, spokenState);
    }

    private HostToggle displayToggle(boolean checked) {
        final HostToggle toggle = new HostToggle(this.context);
        toggle.setChecked(checked);
        toggle.setPadding(this.style.dp(16), 0, 0, 0);
        toggle.setClickable(false);
        toggle.setFocusable(false);
        toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return toggle;
    }

    private void pressable(View row, Runnable action) {
        row.setBackground(this.style.ripple(Color.TRANSPARENT, 0));
        row.setClickable(true);
        row.setOnClickListener((view) -> action.run());
    }

    private static View.AccessibilityDelegate buttonDelegate() {
        return new View.AccessibilityDelegate() {
            @Override
            @SuppressWarnings("NullableProblems")
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        };
    }

    static final class Row {

        final LinearLayout view;

        private final TextView valueView;

        private final String title;

        private final String description;

        private final String spokenState;

        private Row(LinearLayout view, TextView valueView, String title, String description, String spokenState) {
            this.view = view;
            this.valueView = valueView;
            this.title = title;
            this.description = description;
            this.spokenState = spokenState;
            describe();
        }

        void setValue(String value) {
            this.valueView.setText(value);
            this.valueView.setVisibility(value.isEmpty() ? View.GONE : View.VISIBLE);
            describe();
        }

        private void describe() {
            final StringBuilder spoken = new StringBuilder(this.title);
            if (this.valueView.getVisibility() == View.VISIBLE) {
                spoken.append(", ").append(this.valueView.getText());
            }
            if (this.spokenState != null) {
                spoken.append(", ").append(this.spokenState);
            }
            if (!this.description.isEmpty()) {
                spoken.append(", ").append(this.description);
            }
            this.view.setContentDescription(spoken);
        }

    }

}
