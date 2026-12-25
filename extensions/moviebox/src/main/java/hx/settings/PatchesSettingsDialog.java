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
package hx.settings;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import hx.debuginfo.DebugInfo;
import hx.debuginfo.DebugReport;
import hx.downloads.DownloadConnections;
import hx.laboratory.LaboratoryCountry;
import hx.menu.SettingsEntry;
import hx.platform.Notices;
import hx.platform.PatchSwitches;
import hx.tabs.HiddenHomeItems;
import hx.tabs.HomeCache;

import app.hxreborn.extension.shared.patchesmenu.MenuRestart;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsDialogBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

final class PatchesSettingsDialog extends PatchesSettingsDialogBase {

    private static final String PATCHES_SECTION = "Patches";

    private static final String SUPPORT_SECTION = "Support";

    private static final String DEBUG_INFO_DESCRIPTION = "Streams, downloads and network";

    private static final String MIDNIGHT_PATCH = "Hide Midnight tab";

    private static final String MIDNIGHT_DESCRIPTION = "Removes the Midnight 18+ tab";

    private static final String MIDNIGHT_ICON = "hx_moviebox_ic_visibility_off";

    private static final String SAVE_DOWNLOADS_PATCH = "Save downloads to phone";

    private static final String SAVE_DOWNLOADS_DESCRIPTION = "Adds Save to phone to Downloads";

    private static final String SAVE_DOWNLOADS_ICON = "hx_moviebox_ic_download";

    private static final String PREMIUM_PATCH = "Unlock premium";

    private static final String HOME_ITEMS_PATCH = "Hide Home categories and rows";

    private static final String BUZZBOX_PATCH = "Hide BuzzBox";

    private static final String CATEGORIES_ICON = "hx_moviebox_ic_category";

    private static final String ROWS_ICON = "hx_moviebox_ic_view_agenda";

    private static final String COUNTRY_KEY = "content_country";

    private static final String COUNTRY_ICON = "hx_moviebox_ic_language";

    private static final String CONNECTIONS_ICON = "hx_moviebox_ic_tune";

    private final Activity activity;

    private final SettingsStyle style;

    private final SettingsRows rows;

    private final LaboratoryCountry country;

    private final Dialog dialog;

    private final ScrollView scroll;

    PatchesSettingsDialog(Activity activity) {
        super(activity, createMenuDialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar));
        this.activity = activity;
        configureRestart(activity.getApplicationInfo().loadLabel(activity.getPackageManager())
                + " must restart to apply the change", PatchSettings.LOG_TAG, this::restartApp);
        this.style = new SettingsStyle(activity);
        this.rows = new SettingsRows(activity, this.style);
        this.country = new LaboratoryCountry(activity.getClassLoader());
        this.dialog = dialog();
        this.scroll = new ScrollView(activity);
    }

    void show() {
        View root = createLargeTitleScreen(SettingsEntry.ROW_TITLE, this.scroll);
        refreshContent(this.scroll);
        root.setBackgroundColor(SettingsStyle.SCREEN_BACKGROUND);
        root.setOnApplyWindowInsetsListener(PatchesSettingsDialog::applySystemBarInsets);
        this.dialog.setContentView(root);
        styleWindow(this.dialog.getWindow());
        this.dialog.show();
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatches.names();
    }

    @Override
    protected View createContent() {
        LinearLayout column = new LinearLayout(this.activity);
        column.setOrientation(LinearLayout.VERTICAL);
        int inset = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        column.setPadding(inset, 0, inset, inset);

        Set<String> applied = AppliedPatches.names();
        LinearLayout patches = this.rows.card();
        if (applied.contains(MIDNIGHT_PATCH)) {
            addSwitch(patches, MIDNIGHT_ICON, MIDNIGHT_PATCH, MIDNIGHT_DESCRIPTION, PatchSwitches.HIDE_MIDNIGHT_TAB);
        }
        if (applied.contains(HOME_ITEMS_PATCH)) {
            addHomeItemRows(patches, applied.contains(BUZZBOX_PATCH));
        }
        if (applied.contains(SAVE_DOWNLOADS_PATCH)) {
            addSwitch(patches, SAVE_DOWNLOADS_ICON, SAVE_DOWNLOADS_PATCH, SAVE_DOWNLOADS_DESCRIPTION,
                    PatchSwitches.SAVE_DOWNLOADS);
        }
        if (applied.contains(PREMIUM_PATCH)) {
            addDownloadConnectionsRow(patches);
        }
        addSection(column, PATCHES_SECTION, patches);

        LinearLayout contentCard = this.rows.card();
        if (applied.contains(PREMIUM_PATCH)) {
            addCountryRow(contentCard);
        }
        addSection(column, MenuStrings.text(this.activity, "hx_moviebox_content_section", "Content"), contentCard);

        LinearLayout support = this.rows.card();
        if (DebugInfo.isInstalled()) {
            this.rows.actionRow(support, SettingsRows.DEBUG_ICON, DebugReport.LABEL, DEBUG_INFO_DESCRIPTION,
                    () -> DebugReport.copyAndShare(this.activity));
        }
        addSection(column, SUPPORT_SECTION, support);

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

    private void addSwitch(LinearLayout card, String icon, String patchName, String description, String key) {
        RestartSetting setting = setting(key, RestartPolicy.REQUIRED,
                () -> PatchSwitches.isEnabled(this.activity, key));
        this.rows.savedPatchSwitchRow(card, icon, patchName, description, PatchSwitches.isEnabled(this.activity, key),
                setting, (enabled) -> PatchSettings.setEnabled(this.activity, key, enabled));
    }

    private void resetToDefaults() {
        if (!contentCountry().isEmpty()) {
            this.country.save(LaboratoryCountry.NO_COUNTRY);
        }
        if (PatchSettings.resetToDefaults() && AppliedPatches.names().contains(HOME_ITEMS_PATCH)) {
            HomeCache.applyHiddenItems(this.activity);
        }
    }

    private void addHomeItemRows(LinearLayout card, boolean buzzBoxRemoved) {
        HomeItemsPicker picker = new HomeItemsPicker(this.activity, this.style, buzzBoxRemoved,
                () -> refreshContent(this.scroll));
        this.rows.choiceRow(card, CATEGORIES_ICON, picker.categoriesTitle(),
                MenuStrings.text(this.activity, "hx_moviebox_hide_home_categories_description", "At the top of Home"),
                picker.hiddenCount(HiddenHomeItems.categories(this.activity).size()),
                setting(HiddenHomeItems.CATEGORIES_KEY, RestartPolicy.REQUIRED,
                        () -> HiddenHomeItems.categories(this.activity)),
                picker::showCategories);
        this.rows.choiceRow(card, ROWS_ICON, picker.rowsTitle(),
                MenuStrings.text(this.activity, "hx_moviebox_hide_home_rows_description", "Inside each category"),
                picker.hiddenCount(HiddenHomeItems.savedRows(this.activity).size()), setting(HiddenHomeItems.ROWS_KEY,
                        RestartPolicy.REQUIRED, () -> HiddenHomeItems.savedRows(this.activity)),
                picker::showRowCategories);
    }

    private void addDownloadConnectionsRow(LinearLayout card) {
        int connections = DownloadConnections.read(this.activity);
        this.rows.choiceRow(card, CONNECTIONS_ICON, connectionsTitle(),
                MenuStrings.text(this.activity, "hx_moviebox_download_connections_description",
                        "Per part of a website download"),
                connectionsLabel(connections),
                setting(DownloadConnections.KEY, RestartPolicy.LIVE, () -> DownloadConnections.read(this.activity)),
                this::showConnectionsPicker);
    }

    private void addCountryRow(LinearLayout card) {
        this.rows.choiceRow(card, COUNTRY_ICON, CountryPicker.title(this.activity),
                MenuStrings.text(this.activity, "hx_moviebox_content_country_description", "Titles and dubs to show"),
                CountryPicker.name(this.activity, contentCountry()),
                setting(COUNTRY_KEY, RestartPolicy.LIVE, this::contentCountry), this::showCountryPicker);
    }

    private String contentCountry() {
        return this.country.isoCode().toUpperCase(Locale.ROOT);
    }

    private void showCountryPicker(RestartSetting setting) {
        String saved = contentCountry();
        new CountryPicker(this.activity, this.style, saved).show((isoCode) -> {
            if (!isoCode.equals(saved) && this.country.save(isoCode)) {
                refreshContent(this.scroll);
                setting.changed();
                Notices.show(MenuStrings.text(this.activity, "hx_moviebox_content_country_refresh",
                        "Pull down on Home to refresh"));
            }
        });
    }

    private String connectionsTitle() {
        return MenuStrings.text(this.activity, "hx_moviebox_download_connections", "Download connections");
    }

    private String connectionsLabel(int connections) {
        return MenuStrings.text(this.activity, "hx_moviebox_download_connections_limit", "Up to %1$d", connections);
    }

    private void showConnectionsPicker(RestartSetting setting) {
        List<Integer> choices = DownloadConnections.CHOICES;
        int custom = choices.size();
        String[] labels = new String[custom + 1];
        for (int index = 0; index < custom; index++) {
            int choice = choices.get(index);
            labels[index] = (choice == DownloadConnections.DEFAULT) ? MenuStrings.text(this.activity,
                    "hx_moviebox_download_connections_default", "Up to %1$d (default)", choice)
                    : connectionsLabel(choice);
        }
        labels[custom] = MenuStrings.text(this.activity, "hx_moviebox_download_connections_custom", "Custom");
        int connections = DownloadConnections.read(this.activity);
        int selected = choices.contains(connections) ? choices.indexOf(connections) : custom;
        AlertDialog picker = new AlertDialog.Builder(this.activity, this.style.dialogTheme())
            .setTitle(connectionsTitle())
            .setSingleChoiceItems(labels, selected, (dialog, index) -> {
                dialog.dismiss();
                if (index == custom) {
                    new CustomConnectionsDialog(this.activity, this.style).show(connections,
                            (typed) -> saveConnections(typed, setting));
                } else {
                    saveConnections(choices.get(index), setting);
                }
            })
            .setNegativeButton(MenuStrings.text(this.activity, "hx_menu_cancel", "Cancel"), null)
            .create();
        picker.show();
        styleConfirmation(picker);
    }

    private void saveConnections(int connections, RestartSetting setting) {
        if (PatchSettings.setDownloadConnections(this.activity, connections)) {
            refreshContent(this.scroll);
            setting.changed();
        }
    }

    @Override
    protected void styleConfirmation(AlertDialog confirmation) {
        this.style.styleDialog(confirmation);
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(this.rows.sectionHeader(title));
        column.addView(card);
    }

    private void restartApp() {
        MenuRestart.restart(this.activity,
                this.activity.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE),
                PatchSettings.LOG_TAG);
    }

    @SuppressWarnings("deprecation")
    private void styleWindow(Window window) {
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(SettingsStyle.SCREEN_BACKGROUND));
        window.setStatusBarColor(SettingsStyle.SCREEN_BACKGROUND);
        window.setNavigationBarColor(SettingsStyle.SCREEN_BACKGROUND);
    }

    @SuppressWarnings("deprecation")
    private static WindowInsets applySystemBarInsets(View view, WindowInsets insets) {
        view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        return insets.consumeSystemWindowInsets();
    }

}
