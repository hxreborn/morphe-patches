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
package app.hxreborn.extension.proton;

import android.content.res.ColorStateList;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.RequiresApi;

@RequiresApi(Build.VERSION_CODES.O)
final class SliderRow {

    private final PatchesSettingsActivity activity;

    private final Runnable onRelease;

    SliderRow(PatchesSettingsActivity activity, Runnable onRelease) {
        this.activity = activity;
        this.onRelease = onRelease;
    }

    View create(String title, int min, int max, int value, boolean enabled, ValueChangeListener onChange) {
        final LinearLayout column = new LinearLayout(this.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        final int padding = this.activity.dp(PatchesSettingsActivity.CARD_PADDING_DP);
        column.setPadding(padding, padding, padding, padding);
        final LinearLayout heading = new LinearLayout(this.activity);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.addView(label(title, PatchesSettingsActivity.ROW_TITLE_SP, this.activity.textNormColor()),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView amount = label(amountLabel(value, max), PatchesSettingsActivity.ROW_SUMMARY_SP,
                this.activity.textWeakColor());
        heading.addView(amount);
        column.addView(heading);
        final SeekBar slider = new SeekBar(this.activity);
        slider.setMin(min);
        slider.setMax(max);
        slider.setProgress(value);
        slider.setMinimumHeight(this.activity.dp(PatchesSettingsActivity.BACK_TOUCH_TARGET_DP));
        slider.setContentDescription(title + ". " + amount.getText());
        final ColorStateList accent = ColorStateList.valueOf(AccentColor.getAccentColor(this.activity.isDarkTheme()));
        slider.setProgressTintList(accent);
        slider.setThumbTintList(accent);
        slider.setEnabled(enabled);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            private int touchStartProgress;

            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                amount.setText(amountLabel(progress, max));
                seekBar.setContentDescription(title + ". " + amount.getText());
                if (fromUser) {
                    onChange.onValueChanged(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                this.touchStartProgress = seekBar.getProgress();
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (SliderRow.this.onRelease != null && seekBar.getProgress() != this.touchStartProgress) {
                    SliderRow.this.onRelease.run();
                }
            }
        });
        column.addView(slider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                this.activity.dp(PatchesSettingsActivity.BACK_TOUCH_TARGET_DP)));
        column.setEnabled(enabled);
        if (!enabled) {
            column.setAlpha(PatchesSettingsActivity.DISABLED_ROW_ALPHA);
        }
        return column;
    }

    private TextView label(String text, int sizeSp, int color) {
        final TextView label = new TextView(this.activity);
        label.setText(text);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        label.setTextColor(color);
        return label;
    }

    private static String amountLabel(int value, int max) {
        return (value == 0) ? "Off" : value + " / " + max;
    }

}
