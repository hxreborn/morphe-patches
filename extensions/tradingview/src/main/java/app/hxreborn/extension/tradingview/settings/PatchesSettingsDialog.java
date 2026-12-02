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
package app.hxreborn.extension.tradingview.settings;

import java.util.List;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.shared.glass.NavigationBarPage;
import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.tradingview.AppliedPatches;
import app.hxreborn.extension.tradingview.BuildConfig;
import app.hxreborn.extension.tradingview.PatchSettings;
import app.hxreborn.extension.tradingview.navigation.NavigationBarSetting;
import app.hxreborn.extension.tradingview.navigation.NavigationPreview;

final class PatchesSettingsDialog extends PatchesSettingsDialogBase {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final String COMMUNITY_ICON = "hx_tradingview_ic_community";

    private static final String BROKERS_ICON = "hx_tradingview_ic_brokers";

    private static final String IDEAS_ICON = "hx_tradingview_ic_ideas";

    private static final String FLOATING_NAVIGATION_BAR_ICON = "hx_tradingview_ic_navigation";

    private static final String NAVIGATION_BAR_ICON = "hx_tradingview_ic_tune";

    private static final String REFER_ICON = "hx_tradingview_ic_refer";

    private static final String RATE_ICON = "hx_tradingview_ic_rate";

    private static final int CONFIRMATION_MAX_WIDTH_DP = 360;

    private static final int CONFIRMATION_SIDE_MARGIN_DP = 24;

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final Dialog dialog;

    private final ScrollView scroll;

    PatchesSettingsDialog(Activity activity) {
        this(activity, new SettingsStyle(activity));
    }

    private PatchesSettingsDialog(Activity activity, SettingsStyle style) {
        this(activity, style, new SettingsRows(activity, style));
    }

    private PatchesSettingsDialog(Activity activity, SettingsStyle style, SettingsRows rows) {
        super(activity, createMenuDialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar));
        this.activity = activity;
        configureRestart(activity.getApplicationInfo().loadLabel(activity.getPackageManager())
                + " must restart to apply the change.", PatchSettings.LOG_TAG, this::restartApp);
        this.style = style;
        this.rows = rows;
        this.dialog = dialog();
        this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.scroll = new ScrollView(activity);
    }

    void show() {
        View screen = createScreen(this.style.appBar(PatchesMenu.SETTINGS_ROW_TITLE, this.dialog::dismiss),
                this.scroll);
        screen.setBackgroundColor(this.style.screenBackground);
        screen.setOnApplyWindowInsetsListener(PatchesSettingsDialog::applySystemBarInsets);
        refreshContent(this.scroll);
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

    @Override
    protected View createContent() {
        LinearLayout column = new LinearLayout(this.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        column.setPadding(inset, 0, inset, this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        LinearLayout interfaceCard = this.rows.card();
        addSwitch(interfaceCard, COMMUNITY_ICON, AppliedPatches.HIDE_COMMUNITY_TAB, PatchSettings.HIDE_COMMUNITY_TAB);
        addSwitch(interfaceCard, BROKERS_ICON, AppliedPatches.HIDE_BROKER_UI, PatchSettings.HIDE_BROKER_UI);
        addSwitch(interfaceCard, IDEAS_ICON, AppliedPatches.HIDE_MINDS_IDEAS_TABS, PatchSettings.HIDE_MINDS_IDEAS_TABS);
        addSwitch(interfaceCard, FLOATING_NAVIGATION_BAR_ICON, AppliedPatches.FLOATING_NAVIGATION_BAR,
                PatchSettings.FLOATING_NAVIGATION_BAR);
        if (AppliedPatches.isApplied(AppliedPatches.FLOATING_NAVIGATION_BAR)
                && PatchSettings.isEnabled(this.activity, PatchSettings.FLOATING_NAVIGATION_BAR)) {
            this.rows.pageRow(interfaceCard, NAVIGATION_BAR_ICON, NavigationBarPage.TITLE, NavigationBarPage.SUMMARY,
                    this::openNavigationBar);
        }
        addSection(column, "Interface", interfaceCard);
        LinearLayout menuCard = this.rows.card();
        if (AppliedPatches.isApplied(AppliedPatches.HIDE_MENU_ROWS)) {
            addSwitch(menuCard, REFER_ICON, "Hide Refer a friend", "Removes the Refer a friend row.",
                    PatchSettings.HIDE_REFER_FRIEND);
            addSwitch(menuCard, RATE_ICON, "Hide Rate us", "Removes the Rate us row.", PatchSettings.HIDE_RATE_US);
        }
        addSection(column, "Menu tab", menuCard);
        column.addView(this.rows.resetButton(() -> confirmReset(() -> PatchSettings.resetToDefaults(this.activity),
                () -> refreshContent(this.scroll), this::requestRestartIfPending)));
        LinearLayout about = this.rows.card();
        this.rows.versionRows(about, "hx_tradingview_ic_info", "hx_tradingview_ic_patches", BuildConfig.BUNDLE_VERSION);
        addSection(column, "About", about);
        LinearLayout applied = this.rows.card();
        for (String key : AppliedPatches.keys()) {
            if (AppliedPatches.isApplied(key)) {
                this.rows.patchRow(applied, appliedIcon(key), AppliedPatches.name(key),
                        AppliedPatches.description(key));
            }
        }
        addSection(column, "Applied patches", applied);
        return column;
    }

    private static String appliedIcon(String key) {
        switch (key) {
            case "disableAnalytics":
                return "hx_tradingview_ic_analytics";
            case "fixGoogleSignIn":
                return "hx_tradingview_ic_login";
            case AppliedPatches.FLOATING_NAVIGATION_BAR:
                return FLOATING_NAVIGATION_BAR_ICON;
            case "gmsCoreSupport":
                return "hx_tradingview_ic_gms";
            case "hideAds":
                return "hx_tradingview_ic_ads";
            case AppliedPatches.HIDE_BROKER_UI:
                return BROKERS_ICON;
            case AppliedPatches.HIDE_COMMUNITY_TAB:
                return COMMUNITY_ICON;
            case AppliedPatches.HIDE_MENU_ROWS:
                return REFER_ICON;
            case AppliedPatches.HIDE_MINDS_IDEAS_TABS:
                return IDEAS_ICON;
            case "hideUpgradePromotions":
                return "hx_tradingview_ic_promotions";
            case "skipChartTour":
                return "hx_tradingview_ic_skip_tour";
            case "skipSignUp":
                return "hx_tradingview_ic_sign_up";
            case "unlockChartFeatures":
                return "hx_tradingview_ic_chart";
            default:
                throw new IllegalArgumentException("No icon for applied patch " + key);
        }
    }

    private void openNavigationBar() {
        new NavigationBarPage.Builder(this).style(this.style)
            .preview(NavigationPreview.create(this.activity))
            .glassSettings(List.of(NavigationBarSetting.values()))
            .open();
    }

    private void addSwitch(LinearLayout card, String icon, String patchKey, String settingKey) {
        if (AppliedPatches.isApplied(patchKey)) {
            addSwitch(card, icon, AppliedPatches.name(patchKey), AppliedPatches.description(patchKey), settingKey);
        }
    }

    private void addSwitch(LinearLayout card, String icon, String title, String description, String settingKey) {
        this.rows.switchRow(
                card, icon, title, description, PatchSettings.isEnabled(this.activity, settingKey), setting(settingKey,
                        restartPolicy(settingKey), () -> PatchSettings.isEnabled(this.activity, settingKey)),
                (enabled) -> {
                    PatchSettings.setEnabled(this.activity, settingKey, enabled);
                    if (PatchSettings.FLOATING_NAVIGATION_BAR.equals(settingKey)) {
                        refreshContent(this.scroll);
                    }
                });
    }

    private static RestartPolicy restartPolicy(String settingKey) {
        return PatchSettings.FLOATING_NAVIGATION_BAR.equals(settingKey) ? RestartPolicy.ON_LEAVE
                : RestartPolicy.REQUIRED;
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(this.rows.sectionHeader(title));
        column.addView(card);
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
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            disableBarContrastScrims(window);
        }
    }

    @TargetApi(Build.VERSION_CODES.Q)
    private static void disableBarContrastScrims(Window window) {
        window.setStatusBarContrastEnforced(false);
        window.setNavigationBarContrastEnforced(false);
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
