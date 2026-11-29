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
package app.hxreborn.extension.proton.navigationbar;

import java.util.ArrayList;
import java.util.List;

import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.RequiresApi;

import app.hxreborn.extension.proton.AccentColor;
import app.hxreborn.extension.proton.AppliedPatches;
import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.PatchesDialog;
import app.hxreborn.extension.proton.PatchesSettingsActivity;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class NavigationBarRows {

    private final PatchesSettingsActivity activity;

    private NavigationBarRows(PatchesSettingsActivity activity) {
        this.activity = activity;
    }

    public static void add(PatchesSettingsActivity activity, List<View> rows) {
        rows.addAll(new NavigationBarRows(activity).navigationRows());
    }

    private List<View> navigationRows() {
        final List<View> rows = new ArrayList<>();
        final boolean floating = FloatingNavigationBar.isEnabled();
        rows.add(navigationSwitchRow(AppliedPatches.floatingNavigationBarName(),
                "Uses Proton Mail's floating toolbar style.", FloatingNavigationBar.KEY, RestartPolicy.REQUIRED, true));
        if (!NavigationBarBackdrop.isSupported()) {
            rows.add(navigationSwitchRow("Glass navigation bar", "Requires Android 12 or later.",
                    NavigationBarBackdrop.GLASS_KEY, RestartPolicy.REQUIRED, false));
            final LinearLayout explanation = navigationColumn();
            explanation.addView(navigationLabel("Blur strength", PatchesSettingsActivity.ROW_TITLE_SP,
                    this.activity.textNormColor()));
            explanation.addView(navigationLabel("Requires Android 12 or later.", PatchesSettingsActivity.ROW_SUMMARY_SP,
                    this.activity.textWeakColor()));
            explanation.setEnabled(false);
            explanation.setAlpha(PatchesSettingsActivity.DISABLED_ROW_ALPHA);
            rows.add(explanation);
        } else {
            addNavigationAppearance(rows, floating);
        }
        return rows;
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private void addNavigationAppearance(List<View> rows, boolean floating) {
        rows.add(navigationSwitchRow("Glass navigation bar",
                floating ? "Shows the navigation bar as frosted glass, with the content behind it blurred."
                        : "Requires floating navigation bar.",
                NavigationBarBackdrop.GLASS_KEY, RestartPolicy.REQUIRED, floating));
        final NavigationBarPreview preview = new NavigationBarPreview(this.activity);
        rows.add(this.activity.sliderRow("Blur strength",
                PatchSettings.isEnabled(NavigationBarBackdrop.GLASS_KEY, false)
                        ? NavigationBarBackdrop.MIN_GLASS_BLUR_STRENGTH_DP : 0,
                NavigationBarBackdrop.MAX_BLUR_STRENGTH_DP, NavigationBarBackdrop.blurStrengthDp(), floating,
                this.activity.setting(NavigationBarBackdrop.BLUR_STRENGTH_KEY, RestartPolicy.REQUIRED,
                        NavigationBarBackdrop::blurStrengthDp),
                (strength) -> {
                    NavigationBarBackdrop.setBlurStrengthDp(strength);
                    preview.updateAppearance();
                }));
        final LinearLayout previewRow = navigationColumn();
        final LinearLayout previewHeading = new LinearLayout(this.activity);
        previewHeading.setGravity(Gravity.CENTER_VERTICAL);
        previewHeading.addView(
                navigationLabel("Preview", PatchesSettingsActivity.ROW_SUMMARY_SP, this.activity.textWeakColor()),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final View scroll = PatchesDialog.configureActionButton(this.activity, navigationLabel("Scroll content",
                PatchesSettingsActivity.ROW_SUMMARY_SP, AccentColor.getAccentColor(this.activity.isDarkTheme())),
                preview::scrollContent);
        scroll.setEnabled(floating);
        preview.setEnabled(floating);
        if (!floating) {
            previewRow.setAlpha(PatchesSettingsActivity.DISABLED_ROW_ALPHA);
        }
        previewHeading.addView(scroll);
        previewRow.addView(previewHeading);
        previewRow.addView(preview,
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, preview.getMinimumHeight()));
        rows.add(previewRow);
    }

    private LinearLayout navigationColumn() {
        final LinearLayout column = new LinearLayout(this.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(this.activity.dp(PatchesSettingsActivity.CARD_PADDING_DP),
                this.activity.dp(PatchesSettingsActivity.CARD_PADDING_DP),
                this.activity.dp(PatchesSettingsActivity.CARD_PADDING_DP),
                this.activity.dp(PatchesSettingsActivity.CARD_PADDING_DP));
        return column;
    }

    private TextView navigationLabel(String text, int sizeSp, int color) {
        final TextView label = new TextView(this.activity);
        label.setText(text);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        label.setTextColor(color);
        return label;
    }

    private View navigationSwitchRow(String title, String summary, String key, RestartPolicy policy, boolean enabled) {
        return this.activity.switchRow(title, summary, PatchSettings.isEnabled(key, false),
                this.activity.setting(key, policy, () -> PatchSettings.isEnabled(key, false)), (checked) -> {
                    PatchSettings.setEnabled(key, checked);
                    this.activity.recreateContent();
                }, enabled);
    }

}
