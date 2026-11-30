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
package app.hxreborn.extension.showly;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;

final class SettingsRows extends app.hxreborn.extension.shared.patchesmenu.SettingsRows {

    private static final int ICON_END_MARGIN_DP = 16;

    private static final int DESCRIPTION_TOP_PADDING_DP = 2;

    private static final int AMOUNT_START_MARGIN_DP = 16;

    private static final float DISABLED_ROW_ALPHA = 0.5f;

    private final Context context;

    private final SettingsStyle style;

    SettingsRows(Context context, SettingsStyle style) {
        super(context, style);
        this.context = context;
        this.style = style;
    }

    void sliderRow(LinearLayout card, GlassSetting glassSetting, RestartSetting setting, Runnable onChange) {
        if (card.getChildCount() > 0) {
            View divider = new View(this.context);
            divider.setBackgroundColor(this.style.divider);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
            params.setMarginStart(
                    this.style.dp(SettingsStyle.SCREEN_INSET_DP + SettingsStyle.ICON_DP + ICON_END_MARGIN_DP));
            card.addView(divider, params);
        }
        LinearLayout row = createRowContainer(this.style.iconResource(glassSetting.iconName));
        LinearLayout column = new LinearLayout(this.context);
        column.setOrientation(LinearLayout.VERTICAL);
        row.addView(column, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        int value = glassSetting.read(this.context);
        LinearLayout heading = new LinearLayout(this.context);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.addView(this.style.text(glassSetting.title, SettingsStyle.ROW_TITLE_SP, this.style.primaryText,
                this.style.medium), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView amount = this.style.text("", SettingsStyle.BODY_SP, this.style.secondaryText, null);
        LinearLayout.LayoutParams amountParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        amountParams.setMarginStart(this.style.dp(AMOUNT_START_MARGIN_DP));
        heading.addView(amount, amountParams);
        column.addView(heading);

        TextView description = this.style.text(glassSetting.description(), SettingsStyle.BODY_SP,
                this.style.secondaryText, null);
        description.setPadding(0, this.style.dp(DESCRIPTION_TOP_PADDING_DP), 0, 0);
        column.addView(description);

        SeekBar slider = new SeekBar(this.context);
        slider.setMax(glassSetting.max);
        slider.setProgress(value);
        showAmount(glassSetting, slider, amount, value);
        ColorStateList accent = ColorStateList.valueOf(this.style.accent);
        slider.setProgressTintList(accent);
        slider.setThumbTintList(accent);
        slider.setOnSeekBarChangeListener(sliderListener(setting, new SeekBar.OnSeekBarChangeListener() {

            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                showAmount(glassSetting, bar, amount, progress);
                if (fromUser) {
                    glassSetting.write(SettingsRows.this.context, progress);
                    onChange.run();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
            }

        }));
        column.addView(slider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                this.style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP)));

        boolean supported = glassSetting.isSupported();
        slider.setEnabled(supported);
        if (!supported) {
            row.setAlpha(DISABLED_ROW_ALPHA);
        }
        card.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private static void showAmount(GlassSetting glassSetting, SeekBar slider, TextView amount, int value) {
        amount.setText(glassSetting.label(value));
        slider.setContentDescription(glassSetting.title + ". " + amount.getText());
    }

    @Override
    protected void attachSwitch(LinearLayout row, boolean checked, int accent, SwitchChangeListener listener,
            LinearLayout.LayoutParams params) {
        Switch toggle = new Switch(this.context);
        toggle.setChecked(checked);
        toggle.setOnCheckedChangeListener((button, enabled) -> listener.onChanged(enabled));
        row.addView(toggle, params);
        row.setOnClickListener((view) -> toggle.toggle());
    }

}
