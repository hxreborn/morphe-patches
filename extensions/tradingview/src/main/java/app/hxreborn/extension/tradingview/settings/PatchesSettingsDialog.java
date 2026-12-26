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
package app.hxreborn.extension.tradingview.settings;

import java.util.Collection;
import java.util.List;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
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
import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SwitchChangeListener;
import app.hxreborn.extension.tradingview.PatchSettings;
import app.hxreborn.extension.tradingview.chart.ChartRefresh;
import app.hxreborn.extension.tradingview.chart.ChartRefreshRate;
import app.hxreborn.extension.tradingview.navigation.NavigationBarSetting;
import app.hxreborn.extension.tradingview.navigation.NavigationPreview;
import app.hxreborn.extension.tradingview.theme.ColorStyle;

final class PatchesSettingsDialog extends PatchesSettingsDialogBase {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final String COMMUNITY_ICON = "hx_tradingview_ic_community";

    private static final String BROKERS_ICON = "hx_tradingview_ic_brokers";

    private static final String IDEAS_ICON = "hx_tradingview_ic_ideas";

    private static final String WATCHLIST_ICON = "hx_tradingview_ic_watchlist";

    private static final String FLOATING_NAVIGATION_BAR_ICON = "hx_tradingview_ic_navigation";

    private static final String NAVIGATION_BAR_ICON = "hx_tradingview_ic_tune";

    private static final String COLOR_STYLE_ICON = "hx_tradingview_ic_colors";

    private static final String CHART_REFRESH_ICON = "hx_tradingview_ic_refresh";

    private static final String CHART_REFRESH_TITLE = "Chart refresh speed";

    private static final String BADGE_ICON = "hx_tradingview_ic_badge";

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
                + " must restart to apply the change", PatchSettings.LOG_TAG, this::restartApp);
        this.style = style;
        this.rows = rows;
        this.dialog = dialog();
        this.dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        this.scroll = new ScrollView(activity);
    }

    void show() {
        View screen = createLargeTitleScreen(PatchesMenu.SETTINGS_ROW_TITLE, this.scroll);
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
        LinearLayout appearanceCard = this.rows.card();
        addColorStyleRow(appearanceCard);
        addSection(column, "Appearance", appearanceCard);
        LinearLayout chartCard = this.rows.card();
        addChartRefreshRow(chartCard);
        addSection(column, "Chart", chartCard);
        LinearLayout interfaceCard = this.rows.card();
        addSwitch(interfaceCard, COMMUNITY_ICON, AppliedPatches.HIDE_COMMUNITY_TAB, PatchSettings.HIDE_COMMUNITY_TAB);
        addSwitch(interfaceCard, BROKERS_ICON, AppliedPatches.HIDE_BROKER_UI, PatchSettings.HIDE_BROKER_UI);
        addSwitch(interfaceCard, IDEAS_ICON, AppliedPatches.HIDE_MINDS_IDEAS_TABS, PatchSettings.HIDE_MINDS_IDEAS_TABS);
        addSwitch(interfaceCard, WATCHLIST_ICON, AppliedPatches.HIDE_WATCHLIST_BAR, PatchSettings.HIDE_WATCHLIST_BAR);
        addSwitch(interfaceCard, FLOATING_NAVIGATION_BAR_ICON, AppliedPatches.FLOATING_NAVIGATION_BAR,
                PatchSettings.FLOATING_NAVIGATION_BAR);
        if (AppliedPatches.isApplied(AppliedPatches.FLOATING_NAVIGATION_BAR)
                && PatchSettings.isEnabled(this.activity, PatchSettings.FLOATING_NAVIGATION_BAR)) {
            this.rows.pageRow(interfaceCard, NAVIGATION_BAR_ICON, NavigationBarPage.TITLE,
                    NavigationBarPage.summary(this.activity), this::openNavigationBar);
        }
        addSection(column, "Interface", interfaceCard);
        LinearLayout menuCard = this.rows.card();
        addSwitch(menuCard, BADGE_ICON, AppliedPatches.SHOW_ULTIMATE_BADGE, PatchSettings.SHOW_ULTIMATE_BADGE);
        if (AppliedPatches.isApplied(AppliedPatches.HIDE_MENU_ROWS)) {
            addMenuRowSwitch(menuCard, REFER_ICON, "Hide Refer a friend", "Removes the Refer a friend row",
                    PatchSettings.HIDE_REFER_FRIEND);
            addMenuRowSwitch(menuCard, RATE_ICON, "Hide Rate us", "Removes the Rate us row",
                    PatchSettings.HIDE_RATE_US);
            reportMenuRowsState();
        }
        addSection(column, "Menu tab", menuCard);
        column.addView(this.rows.resetButton(() -> confirmReset(this::resetToDefaults,
                () -> refreshContent(this.scroll), this::requestRestartIfPending)));
        this.rows.addAboutSection(column, aboutRows());
        return column;
    }

    @Override
    public SettingsStyle style() {
        return this.style;
    }

    @Override
    public SettingsRows rows() {
        return this.rows;
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
    }

    private void addColorStyleRow(LinearLayout card) {
        String patchName = AppliedPatches.name(AppliedPatches.MATERIAL_YOU_COLORS);
        if (patchName == null) {
            return;
        }
        ColorStyle style = PatchSettings.colorStyle(this.activity);
        boolean supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
        this.rows.patchStates().report(patchName, supported && style != ColorStyle.OFF);
        if (supported) {
            this.rows.choiceRow(card, COLOR_STYLE_ICON, patchName, "Follows your wallpaper palette", style.label(),
                    setting(PatchSettings.MATERIAL_YOU_COLORS, RestartPolicy.REQUIRED,
                            () -> PatchSettings.colorStyle(this.activity)),
                    this::showColorStylePicker);
        }
    }

    private void showColorStylePicker(RestartSetting setting) {
        ColorStyle[] styles = ColorStyle.values();
        String[] labels = new String[styles.length];
        for (int index = 0; index < styles.length; index++) {
            labels[index] = styles[index].label();
        }
        showPicker(AppliedPatches.name(AppliedPatches.MATERIAL_YOU_COLORS), labels,
                PatchSettings.colorStyle(this.activity).ordinal(),
                (dialog, index) -> PatchSettings.setColorStyle(this.activity, styles[index]), setting);
    }

    private void addChartRefreshRow(LinearLayout card) {
        if (AppliedPatches.isApplied(AppliedPatches.UNLOCK_CHART_FEATURES)) {
            this.rows.choiceRow(card, CHART_REFRESH_ICON, CHART_REFRESH_TITLE, "Sets how often live charts update",
                    PatchSettings.chartRefreshRate(this.activity).label(), setting(PatchSettings.CHART_REFRESH_RATE,
                            RestartPolicy.LIVE, () -> PatchSettings.chartRefreshRate(this.activity)),
                    this::showChartRefreshPicker);
        }
    }

    private void showChartRefreshPicker(RestartSetting setting) {
        ChartRefreshRate[] rates = ChartRefreshRate.values();
        String[] labels = new String[rates.length];
        for (int index = 0; index < rates.length; index++) {
            labels[index] = rates[index].label();
        }
        showPicker(CHART_REFRESH_TITLE, labels, PatchSettings.chartRefreshRate(this.activity).ordinal(),
                (dialog, index) -> {
                    PatchSettings.setChartRefreshRate(this.activity, rates[index]);
                    ChartRefresh.applySavedRate(this.activity);
                }, setting);
    }

    private void showPicker(String title, String[] labels, int selected, DialogInterface.OnClickListener save,
            RestartSetting setting) {
        AlertDialog picker = new AlertDialog.Builder(this.activity).setTitle(title)
            .setSingleChoiceItems(labels, selected, (dialog, index) -> {
                save.onClick(dialog, index);
                dialog.dismiss();
                refreshContent(this.scroll);
                setting.changed();
            })
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .create();
        picker.show();
        styleConfirmation(picker);
    }

    private void resetToDefaults() {
        PatchSettings.resetToDefaults(this.activity);
        ChartRefresh.applySavedRate(this.activity);
    }

    private void openNavigationBar() {
        new NavigationBarPage.Builder(this).style(this.style)
            .rows(this.rows)
            .preview(NavigationPreview.create(this.activity))
            .glassSettings(List.of(NavigationBarSetting.values()))
            .open();
    }

    private void addSwitch(LinearLayout card, String icon, String patchKey, String settingKey) {
        if (AppliedPatches.isApplied(patchKey)) {
            this.rows.patchSwitchRow(card, icon, AppliedPatches.name(patchKey), AppliedPatches.description(patchKey),
                    PatchSettings.isEnabled(this.activity, settingKey), switchSetting(settingKey),
                    switchListener(settingKey));
        }
    }

    private void addMenuRowSwitch(LinearLayout card, String icon, String title, String description, String settingKey) {
        this.rows.switchRow(card, icon, title, description, PatchSettings.isEnabled(this.activity, settingKey),
                switchSetting(settingKey), (enabled) -> {
                    PatchSettings.setEnabled(this.activity, settingKey, enabled);
                    reportMenuRowsState();
                });
    }

    private RestartSetting switchSetting(String settingKey) {
        return setting(settingKey, restartPolicy(settingKey), () -> PatchSettings.isEnabled(this.activity, settingKey));
    }

    private SwitchChangeListener switchListener(String settingKey) {
        return (enabled) -> {
            PatchSettings.setEnabled(this.activity, settingKey, enabled);
            if (PatchSettings.FLOATING_NAVIGATION_BAR.equals(settingKey)) {
                refreshContent(this.scroll);
            }
        };
    }

    private void reportMenuRowsState() {
        this.rows.patchStates()
            .report(AppliedPatches.name(AppliedPatches.HIDE_MENU_ROWS),
                    PatchSettings.isEnabled(this.activity, PatchSettings.HIDE_REFER_FRIEND)
                            || PatchSettings.isEnabled(this.activity, PatchSettings.HIDE_RATE_US));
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
