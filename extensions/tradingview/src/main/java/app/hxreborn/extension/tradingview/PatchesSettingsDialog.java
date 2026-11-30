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
package app.hxreborn.extension.tradingview;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.pm.PackageManager;
import android.graphics.drawable.ColorDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuText;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

final class PatchesSettingsDialog extends PatchesSettingsDialogBase {

    private static final int APP_BAR_HEIGHT_DP = 64;

    private static final int APP_BAR_START_PADDING_DP = 4;

    private static final int BACK_TOUCH_TARGET_DP = 48;

    private static final int BACK_ICON_INSET_DP = 12;

    private static final int TITLE_START_PADDING_DP = 12;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final int CONFIRMATION_MAX_WIDTH_DP = 360;

    private static final int CONFIRMATION_SIDE_MARGIN_DP = 24;

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final Dialog dialog;

    private final ScrollView scroll;

    private final String appVersion;

    PatchesSettingsDialog(Activity activity) {
        this(activity, new SettingsStyle(activity));
    }

    private PatchesSettingsDialog(Activity activity, SettingsStyle style) {
        this(activity, style, new SettingsRows(activity, style));
    }

    private PatchesSettingsDialog(Activity activity, SettingsStyle style, SettingsRows rows) {
        super(activity, createMenuDialog(activity, 0));
        this.activity = activity;
        configureRestart(activity.getApplicationInfo().loadLabel(activity.getPackageManager())
                + " must restart to apply the change.", PatchSettings.LOG_TAG, this::restartApp);
        this.style = style;
        this.rows = rows;
        this.dialog = dialog();
        this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.scroll = new ScrollView(activity);
        this.appVersion = appVersion(activity);
    }

    void show() {
        LinearLayout screen = new LinearLayout(this.activity);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setBackgroundColor(this.style.screenBackground);
        screen.setOnApplyWindowInsetsListener(PatchesSettingsDialog::applySystemBarInsets);
        screen.addView(appBar());
        refreshContent(this.scroll);
        screen.addView(this.scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        this.dialog.setContentView(screen);
        Window window = this.dialog.getWindow();
        if (window != null) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            styleWindow(window);
        }
        this.dialog.show();
    }

    private View appBar() {
        LinearLayout bar = new LinearLayout(this.activity);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(this.style.dp(APP_BAR_START_PADDING_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0);
        bar.setMinimumHeight(this.style.dp(APP_BAR_HEIGHT_DP));
        ImageView back = new ImageView(this.activity);
        back.setImageDrawable(this.style.backIcon());
        back.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int inset = this.style.dp(BACK_ICON_INSET_DP);
        back.setPadding(inset, inset, inset, inset);
        back.setContentDescription("Back");
        back.setBackground(this.style.ripple(BACK_TOUCH_TARGET_DP / 2));
        back.setOnClickListener((view) -> this.dialog.dismiss());
        bar.addView(back, new LinearLayout.LayoutParams(this.style.dp(BACK_TOUCH_TARGET_DP),
                this.style.dp(BACK_TOUCH_TARGET_DP)));
        TextView title = this.style.text(PatchesMenu.SETTINGS_ROW_TITLE, SettingsStyle.BAR_TITLE_SP,
                this.style.primaryText, this.style.medium);
        title.setPadding(this.style.dp(TITLE_START_PADDING_DP), 0, 0, 0);
        SettingsStyle.markHeading(title);
        bar.addView(title);
        return bar;
    }

    @Override
    protected View createContent() {
        LinearLayout column = new LinearLayout(this.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        LinearLayout interfaceCard = this.rows.card();
        addSwitch(interfaceCard, "hx_tradingview_ic_community", AppliedPatches.HIDE_COMMUNITY_TAB,
                PatchSettings.HIDE_COMMUNITY_TAB);
        addSwitch(interfaceCard, "hx_tradingview_ic_brokers", AppliedPatches.HIDE_BROKER_UI,
                PatchSettings.HIDE_BROKER_UI);
        addSwitch(interfaceCard, "hx_tradingview_ic_ideas", AppliedPatches.HIDE_MINDS_IDEAS_TABS,
                PatchSettings.HIDE_MINDS_IDEAS_TABS);
        addSection(column, "Interface", interfaceCard);
        LinearLayout menuCard = this.rows.card();
        if (AppliedPatches.isApplied(AppliedPatches.HIDE_MENU_ROWS)) {
            addSwitch(menuCard, "hx_tradingview_ic_refer", "Hide Refer a friend", "Removes the Refer a friend row.",
                    PatchSettings.HIDE_REFER_FRIEND);
            addSwitch(menuCard, "hx_tradingview_ic_rate", "Hide Rate us", "Removes the Rate us row.",
                    PatchSettings.HIDE_RATE_US);
        }
        addSection(column, "Menu tab", menuCard);
        LinearLayout about = this.rows.card();
        this.rows.actionRow(about, "hx_tradingview_ic_reset", "Reset to defaults", PatchesMenuText.RESET_DESCRIPTION,
                () -> confirmReset(() -> PatchSettings.resetToDefaults(this.activity),
                        () -> refreshContent(this.scroll), this::requestRestart));
        this.rows.valueRow(about, "hx_tradingview_ic_info", "App version", this.appVersion);
        this.rows.valueRow(about, "hx_tradingview_ic_patches", "Patch bundle", BuildConfig.BUNDLE_VERSION);
        addSection(column, "About", about);
        LinearLayout applied = this.rows.card();
        for (String key : AppliedPatches.keys()) {
            if (AppliedPatches.isApplied(key)) {
                this.rows.patchRow(applied, AppliedPatches.name(key), AppliedPatches.description(key));
            }
        }
        addSection(column, "Applied patches", applied);
        return column;
    }

    private void addSwitch(LinearLayout card, String icon, String patchKey, String settingKey) {
        if (AppliedPatches.isApplied(patchKey)) {
            addSwitch(card, icon, AppliedPatches.name(patchKey), AppliedPatches.description(patchKey), settingKey);
        }
    }

    private void addSwitch(LinearLayout card, String icon, String title, String description, String settingKey) {
        this.rows.switchRow(card, icon, title, description, PatchSettings.isEnabled(this.activity, settingKey),
                setting(settingKey, RestartPolicy.REQUIRED, () -> PatchSettings.isEnabled(this.activity, settingKey)),
                (enabled) -> PatchSettings.setEnabled(this.activity, settingKey, enabled));
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(this.rows.sectionHeader(title));
        column.addView(card);
    }

    private static String appVersion(Activity activity) {
        try {
            String version = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
            return (version != null) ? version : "";
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(PatchSettings.LOG_TAG, "Package info lookup failed for " + activity.getPackageName(), ex);
            return "";
        }
    }

    @Override
    protected void styleConfirmation(AlertDialog confirmation) {
        super.styleConfirmation(confirmation);
        Window window = confirmation.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(this.style.rounded(this.style.cardSurface, SettingsStyle.CARD_RADIUS_DP));
            int available = this.activity.getResources().getDisplayMetrics().widthPixels
                    - 2 * this.style.dp(CONFIRMATION_SIDE_MARGIN_DP);
            window.setLayout(Math.min(this.style.dp(CONFIRMATION_MAX_WIDTH_DP), available),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            styleConfirmationText(window.getDecorView());
        }
    }

    private void styleConfirmationText(View view) {
        if (view instanceof TextView) {
            ((TextView) view).setTextColor(this.style.primaryText);
            ((TextView) view).setTypeface(this.style.regular);
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                styleConfirmationText(group.getChildAt(index));
            }
        }
    }

    private void restartApp() {
        MenuRestart.restart(this.activity, PatchSettings.preferences(this.activity), PatchSettings.LOG_TAG);
    }

    @SuppressWarnings("deprecation")
    private void styleWindow(Window window) {
        window.setBackgroundDrawable(new ColorDrawable(this.style.screenBackground));
        window.setStatusBarColor(this.style.screenBackground);
        window.setNavigationBarColor(this.style.screenBackground);
        window.getDecorView().setSystemUiVisibility(this.activity.getWindow().getDecorView().getSystemUiVisibility());
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
