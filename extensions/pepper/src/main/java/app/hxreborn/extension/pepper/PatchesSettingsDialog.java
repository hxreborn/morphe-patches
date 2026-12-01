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
package app.hxreborn.extension.pepper;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

final class PatchesSettingsDialog extends PatchesSettingsDialogBase {

    private static final String ACCENT_TITLE = "Accent colour";

    private static final String APP_DEFAULT = "App default";

    private static final String MATERIAL_YOU = "Material You";

    private static final int SCREEN_INSET_DP = 16;

    private static final int BAR_HEIGHT_DP = 64;

    private static final int BACK_TARGET_DP = 48;

    private static final int ROW_HEIGHT_DP = 64;

    private static final int CARD_RADIUS_DP = 8;

    private static final int TITLE_SP = 20;

    private static final int LABEL_SP = 16;

    private static final float SUMMARY_SCALE = 0.875f;

    private final Activity activity;

    PatchesSettingsDialog(Activity activity) {
        super(activity, createMenuDialog(activity, menuTheme(activity)));
        this.activity = activity;
        configureRestart(null, PatchSettings.LOG_TAG, null);
    }

    private static int menuTheme(Activity activity) {
        return isNight(activity) ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar;
    }

    private static boolean isNight(Activity activity) {
        return (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    void show() {
        Dialog dialog = dialog();
        ScrollView scroll = new ScrollView(this.activity);
        refreshContent(scroll);
        View screen = createScreen(toolbar(), scroll);
        int pageColor = color(pageColorId());
        screen.setBackgroundColor(pageColor);
        screen.setOnApplyWindowInsetsListener(PatchesSettingsDialog::applyInsets);
        dialog.setContentView(screen);
        Window window = dialog.getWindow();
        window.setStatusBarColor(pageColor);
        window.setNavigationBarColor(pageColor);
        if (!isNight(this.activity)) {
            int flags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            window.getDecorView().setSystemUiVisibility(flags);
        }
        dialog.show();
    }

    private static WindowInsets applyInsets(View screen, WindowInsets insets) {
        screen.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets;
    }

    private LinearLayout toolbar() {
        LinearLayout bar = new LinearLayout(this.activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(dp(BAR_HEIGHT_DP));
        ImageButton back = new ImageButton(this.activity);
        back.setImageResource(backIconId());
        back.setColorFilter(color(textColorId()));
        back.setContentDescription(this.activity.getString(navigateUpId()));
        back.setBackgroundResource(selectableBackground());
        back.setOnClickListener((view) -> dialog().dismiss());
        bar.addView(back, new LinearLayout.LayoutParams(dp(BACK_TARGET_DP), dp(BACK_TARGET_DP)));
        TextView title = new TextView(this.activity);
        title.setText(PatchesMenu.TITLE);
        title.setTextColor(color(textColorId()));
        title.setTextSize(TITLE_SP);
        SettingsStyle.markHeading(title);
        bar.addView(title);
        return bar;
    }

    @Override
    protected View createContent() {
        LinearLayout column = new LinearLayout(this.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        int inset = dp(SCREEN_INSET_DP);
        column.setPaddingRelative(inset, 0, inset, inset);
        Switch accent = accentSwitch();
        accent.setShowText(false);
        accent.setTextSize(LABEL_SP);
        accent.setTextColor(color(textColorId()));
        accent.setGravity(Gravity.CENTER_VERTICAL);
        accent.setMinimumHeight(dp(ROW_HEIGHT_DP));
        accent.setPaddingRelative(inset, 0, inset, 0);
        GradientDrawable card = new GradientDrawable();
        card.setColor(color(cardColorId()));
        card.setCornerRadius(dp(CARD_RADIUS_DP));
        accent.setBackground(card);
        accent.setForeground(this.activity.getDrawable(selectableBackground()));
        boolean supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
        accent.setEnabled(supported);
        accent.setChecked(supported && PatchSettings.materialYou(this.activity));
        setAccentLabel(accent);
        RestartSetting restart = setting(PatchSettings.MATERIAL_YOU, RestartPolicy.REQUIRED,
                () -> PatchSettings.materialYou(this.activity));
        accent.setOnCheckedChangeListener((control, checked) -> {
            if (PatchSettings.setMaterialYou(this.activity, checked)) {
                setAccentLabel(accent);
                restart.changed();
            } else {
                accent.setChecked(!checked);
                Toast.makeText(this.activity, "Couldn't save settings. Try again.", Toast.LENGTH_SHORT).show();
            }
        });
        column.addView(accent, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return column;
    }

    private Switch accentSwitch() {
        int style = switchStyleId();
        TypedArray attributes = this.activity.obtainStyledAttributes(style, new int[] { android.R.attr.track });
        try {
            if (attributes.hasValue(0)) {
                return new Switch(this.activity, null, 0, style);
            }
        } finally {
            attributes.recycle();
        }
        return new Switch(this.activity);
    }

    private void setAccentLabel(Switch accent) {
        String value = accent.isEnabled() ? (accent.isChecked() ? MATERIAL_YOU : APP_DEFAULT)
                : "Requires Android 12 or later";
        String label = ACCENT_TITLE + "\n" + value;
        SpannableString text = new SpannableString(label);
        int start = ACCENT_TITLE.length() + 1;
        text.setSpan(new ForegroundColorSpan(color(summaryColorId())), start, label.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new RelativeSizeSpan(SUMMARY_SCALE), start, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        accent.setText(text);
    }

    private int selectableBackground() {
        TypedValue value = new TypedValue();
        this.activity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, value, true);
        return value.resourceId;
    }

    private int dp(int value) {
        return Math.round(value * this.activity.getResources().getDisplayMetrics().density);
    }

    private int color(int resourceId) {
        return this.activity.getColor(resourceId);
    }

    private static int pageColorId() {
        return 0;
    }

    private static int cardColorId() {
        return 0;
    }

    private static int textColorId() {
        return 0;
    }

    private static int summaryColorId() {
        return 0;
    }

    private static int backIconId() {
        return 0;
    }

    private static int navigateUpId() {
        return 0;
    }

    private static int switchStyleId() {
        return 0;
    }

}
