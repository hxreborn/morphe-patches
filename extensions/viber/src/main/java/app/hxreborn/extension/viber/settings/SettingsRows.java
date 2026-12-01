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
package app.hxreborn.extension.viber.settings;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.viber.PatchSetting;

final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private static final int HALF_TURN_DEGREES = 180;

    private static final int DESCRIPTION_TOP_PADDING_DP = 2;

    private static final int ROW_MIN_HEIGHT_DP = 64;

    private static final int ROW_VERTICAL_PADDING_DP = 14;

    private static final int ICON_END_MARGIN_DP = 16;

    private static final int SWITCH_TOUCH_TARGET_DP = 48;

    private static final int SWITCH_START_MARGIN_DP = 16;

    private static final int FIELD_LABEL_WIDTH_DP = 112;

    private final Context context;

    private final SettingsStyle style;

    SettingsRows(Context context, SettingsStyle style) {
        super(context, style);
        this.context = context;
        this.style = style;
    }

    void switchRow(LinearLayout card, PatchSetting setting, boolean checked, RestartSetting change,
            CompoundButton.OnCheckedChangeListener listener) {
        Switch toggle = new Switch(this.context);
        toggle.setChecked(checked);
        toggle.setMinWidth(this.style.dp(SWITCH_TOUCH_TARGET_DP));
        toggle.setMinHeight(this.style.dp(SWITCH_TOUCH_TARGET_DP));
        toggle.setContentDescription(setting.title());

        toggle.setOnCheckedChangeListener((button, enabled) -> {
            listener.onCheckedChanged(button, enabled);
            change.changed();
        });
        LinearLayout row = baseRow(card, setting.icon());
        row.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        addTitleAndDescription(row, setting.title(), setting.description());
        LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        toggleParams.setMarginStart(this.style.dp(SWITCH_START_MARGIN_DP));
        row.addView(toggle, toggleParams);
        row.setBackground(this.style.ripple(0));
        row.setOnClickListener((view) -> toggle.toggle());
    }

    @Override
    public void actionRow(LinearLayout card, String iconName, String title, String description, Runnable action) {
        LinearLayout row = baseRow(card, iconName);
        addTitleAndDescription(row, title, description);
        row.setBackground(this.style.ripple(0));
        row.setOnClickListener((view) -> action.run());
    }

    @Override
    public void valueRow(LinearLayout card, String iconName, String label, String value) {
        LinearLayout row = baseRow(card, iconName);
        TextView labelView = this.style.text(label, SettingsStyle.BODY_SP, this.style.secondaryText, null);
        row.addView(labelView, new LinearLayout.LayoutParams(this.style.dp(FIELD_LABEL_WIDTH_DP),
                ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView valueView = this.style.text(value, SettingsStyle.BODY_SP, this.style.primaryText, null);
        row.addView(valueView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
    }

    void plainRow(LinearLayout card, String title, String description) {
        LinearLayout column = new LinearLayout(this.context);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), this.style.dp(ROW_VERTICAL_PADDING_DP),
                this.style.dp(SettingsStyle.SCREEN_INSET_DP), this.style.dp(ROW_VERTICAL_PADDING_DP));
        LinearLayout header = new LinearLayout(this.context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView label = this.style.text(title, SettingsStyle.ROW_TITLE_SP, this.style.primaryText, null);
        header.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageView chevron = new ImageView(this.context);
        chevron.setImageDrawable(this.style.hostIcon("hx_viber_ic_expand", this.style.secondaryText));
        header.addView(chevron, new LinearLayout.LayoutParams(this.style.dp(SettingsStyle.ICON_DP),
                this.style.dp(SettingsStyle.ICON_DP)));
        column.addView(header);
        TextView body = this.style.text(description, SettingsStyle.BODY_SP, this.style.secondaryText, null);
        body.setSingleLine(false);
        body.setEllipsize(null);
        body.setVisibility(View.GONE);
        column.addView(body);
        column.setBackground(this.style.ripple(0));
        boolean hasDescription = description != null && !description.isEmpty();
        chevron.setVisibility(hasDescription ? View.VISIBLE : View.GONE);
        column.setContentDescription(hasDescription ? title + ". Collapsed." : title);
        header.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        body.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        column.setFocusable(hasDescription);
        if (hasDescription) {
            column.setOnClickListener((view) -> {
                boolean expanded = body.getVisibility() == View.VISIBLE;
                body.setVisibility(expanded ? View.GONE : View.VISIBLE);
                chevron.setRotation(expanded ? 0 : HALF_TURN_DEGREES);
                column.setContentDescription(expanded ? title + ". Collapsed." : title + ". Expanded. " + description);
            });
        }
        if (card.getChildCount() > 0) {
            View divider = new View(this.context);
            divider.setBackgroundColor(this.style.divider);
            LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    1);
            dividerParams.setMarginStart(this.style.dp(SettingsStyle.SCREEN_INSET_DP));
            card.addView(divider, dividerParams);
        }
        card.addView(column);
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent,
            app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener listener, LinearLayout.LayoutParams params) {
        Switch toggle = new Switch(this.context);
        toggle.setChecked(checked);
        toggle.setOnCheckedChangeListener((button, enabled) -> listener.onChanged(enabled));
        row.addView(toggle, params);
    }

    private LinearLayout baseRow(LinearLayout card, String iconName) {
        if (card.getChildCount() > 0) {
            divider(card);
        }
        LinearLayout row = new LinearLayout(this.context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(this.style.dp(ROW_MIN_HEIGHT_DP));
        row.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), this.style.dp(ROW_VERTICAL_PADDING_DP),
                this.style.dp(SettingsStyle.SCREEN_INSET_DP), this.style.dp(ROW_VERTICAL_PADDING_DP));
        ImageView icon = new ImageView(this.context);
        icon.setImageDrawable(this.style.hostIcon(iconName, this.style.primaryText));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(this.style.dp(SettingsStyle.ICON_DP),
                this.style.dp(SettingsStyle.ICON_DP));
        iconParams.setMarginEnd(this.style.dp(ICON_END_MARGIN_DP));
        row.addView(icon, iconParams);
        card.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    private void addTitleAndDescription(LinearLayout row, String title, String description) {
        LinearLayout labels = new LinearLayout(this.context);
        labels.setOrientation(LinearLayout.VERTICAL);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        labels.addView(this.style.text(title, SettingsStyle.ROW_TITLE_SP, this.style.primaryText, this.style.medium));
        TextView body = this.style.text(description, SettingsStyle.BODY_SP, this.style.secondaryText, null);
        body.setSingleLine(false);
        body.setEllipsize(null);
        body.setPadding(0, this.style.dp(DESCRIPTION_TOP_PADDING_DP), 0, 0);
        labels.addView(body);
    }

    private void divider(LinearLayout card) {
        View divider = new View(this.context);
        divider.setBackgroundColor(this.style.divider);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        params
            .setMarginStart(this.style.dp(SettingsStyle.SCREEN_INSET_DP + SettingsStyle.ICON_DP + ICON_END_MARGIN_DP));
        card.addView(divider, params);
    }

}
