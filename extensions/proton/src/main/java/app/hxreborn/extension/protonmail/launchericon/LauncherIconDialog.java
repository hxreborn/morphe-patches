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
package app.hxreborn.extension.protonmail.launchericon;

import java.util.EnumMap;
import java.util.Map;

import android.app.Dialog;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.settings.PatchesDialog;
import app.hxreborn.extension.proton.settings.PatchesSettingsActivity;
import app.hxreborn.extension.proton.theme.PatchesTheme;
import app.hxreborn.extension.protonmail.settings.MailSettings;

final class LauncherIconDialog {

    private static final String SWITCH_FAILED = "Couldn't change the icon. Try again";

    private static final int PREVIEW_DP = 40;

    private static final int ROW_MIN_HEIGHT_DP = 56;

    private static final int GAP_DP = 12;

    private static final int LABEL_SP = 16;

    private static final int BUTTON_SP = 14;

    private final PatchesSettingsActivity activity;

    private final Runnable onChanged;

    private final LauncherIcon current;

    private final int accentColor;

    private final Map<LauncherIcon, RadioButton> radios = new EnumMap<>(LauncherIcon.class);

    private LauncherIcon pending;

    LauncherIconDialog(PatchesSettingsActivity activity, Runnable onChanged) {
        this.activity = activity;
        this.onChanged = onChanged;
        this.current = LauncherIcons.current(activity);
        this.pending = this.current;
        this.accentColor = AccentColor.getAccentColor(activity.isDarkTheme());
    }

    void show() {
        LinearLayout surface = PatchesDialog.createContentLayout(this.activity);
        surface.addView(PatchesDialog.createTitle(this.activity, MailSettings.chooseLauncherIconName()));

        LinearLayout options = new LinearLayout(this.activity);
        options.setOrientation(LinearLayout.VERTICAL);
        for (LauncherIcon icon : LauncherIcon.values()) {
            options.addView(optionRow(icon));
        }
        ScrollView scroll = new ScrollView(this.activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(options);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0,
                1f);
        scrollParams.topMargin = this.activity.dp(GAP_DP);
        surface.addView(scroll, scrollParams);

        Dialog dialog = PatchesDialog.createDialog(this.activity, surface);
        LinearLayout actions = PatchesDialog.createButtonRow(this.activity);
        actions.addView(button("Cancel", PatchesTheme.textWeak(this.activity), dialog::dismiss));
        actions.addView(button("Apply", this.accentColor, () -> {
            dialog.dismiss();
            apply();
        }));
        surface.addView(actions);
        dialog.show();
    }

    private View button(String label, int color, Runnable onClick) {
        return PatchesDialog.configureActionButton(this.activity,
                PatchesDialog.createTextView(this.activity, label, BUTTON_SP, color), onClick);
    }

    private void apply() {
        if (this.pending == this.current) {
            return;
        }
        if (!LauncherIcons.select(this.activity, this.pending)) {
            Toast.makeText(this.activity, SWITCH_FAILED, Toast.LENGTH_SHORT).show();
        }
        this.onChanged.run();
    }

    private View optionRow(LauncherIcon icon) {
        LinearLayout row = new LinearLayout(this.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(this.activity.dp(ROW_MIN_HEIGHT_DP));

        RadioButton radio = new RadioButton(this.activity);
        radio.setChecked(icon == this.pending);
        radio.setClickable(false);
        radio.setFocusable(false);
        radio.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        radio.setButtonTintList(ColorStateList.valueOf(this.accentColor));
        this.radios.put(icon, radio);
        row.addView(radio);

        ImageView preview = LauncherIconRow.preview(this.activity, icon, PREVIEW_DP);
        if (preview != null) {
            LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(preview.getLayoutParams());
            previewParams.setMarginStart(this.activity.dp(GAP_DP));
            row.addView(preview, previewParams);
        }

        TextView label = PatchesDialog.createTextView(this.activity, icon.label, LABEL_SP,
                PatchesTheme.textNorm(this.activity));
        label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT,
                1f);
        labelParams.setMarginStart(this.activity.dp(GAP_DP));
        row.addView(label, labelParams);

        row.setContentDescription(icon.label);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            @SuppressWarnings("deprecation")
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(RadioButton.class.getName());
                info.setCheckable(true);
                info.setChecked(radio.isChecked());
            }
        });
        PatchesTheme.makeClickable(row);
        row.setOnClickListener((view) -> choose(icon));
        return row;
    }

    private void choose(LauncherIcon icon) {
        this.pending = icon;
        for (Map.Entry<LauncherIcon, RadioButton> option : this.radios.entrySet()) {
            option.getValue().setChecked(option.getKey() == icon);
        }
    }

}
