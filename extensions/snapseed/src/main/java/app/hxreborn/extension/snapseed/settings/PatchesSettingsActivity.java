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
package app.hxreborn.extension.snapseed.settings;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.hxreborn.extension.shared.hostedcomponents.HostedComponents;
import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;
import app.hxreborn.extension.snapseed.PatchSettings;
import app.hxreborn.extension.snapseed.export.ExportFolder;
import app.hxreborn.extension.snapseed.export.ExportFolderDialog;
import app.hxreborn.extension.snapseed.export.ExportSizes;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static volatile int hostNightMode = Configuration.UI_MODE_NIGHT_UNDEFINED;

    public static void rememberNightMode(Context host) {
        hostNightMode = host.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
    }

    static void open(Context application) {
        HostedComponents.startActivity(application,
                new Intent(application, PatchesSettingsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(withHostNightMode(base));
    }

    private static Context withHostNightMode(Context base) {
        int nightMode = hostNightMode;
        Configuration configuration = base.getResources().getConfiguration();
        if (nightMode == Configuration.UI_MODE_NIGHT_UNDEFINED
                || (configuration.uiMode & Configuration.UI_MODE_NIGHT_MASK) == nightMode) {
            return base;
        }
        Configuration override = new Configuration(configuration);
        override.uiMode = (configuration.uiMode & ~Configuration.UI_MODE_NIGHT_MASK) | nightMode;
        return base.createConfigurationContext(override);
    }

    @Override
    protected View createContent() {
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        LinearLayout hiddenFeaturesRow = null;
        for (PatchToggle toggle : PatchToggle.values()) {
            LinearLayout row = cards.addSwitch(toggle.section, toggle);
            if (toggle == PatchToggle.HIDDEN_FEATURES) {
                hiddenFeaturesRow = row;
            }
        }
        if (hiddenFeaturesRow != null) {
            addFeatureRow(cards.card(SettingSection.PHOTOS), "hx_snapseed_ic_recent_photos", "Recent photos",
                    "Shows your latest photos at app start", PatchSettings.RECENT_PHOTOS, hiddenFeaturesRow);
            addFeatureRow(cards.card(SettingSection.EDITOR), "hx_snapseed_ic_auto", "Auto button",
                    "Adds one-tap correction to the editor", PatchSettings.AUTO_BUTTON, hiddenFeaturesRow);
        }
        if (AppliedPatches.isApplied(PatchSettings.EXPORT_FOLDER)) {
            addExportFolderRow(cards.card(SettingSection.EXPORT));
        }
        if (AppliedPatches.isApplied(PatchSettings.EXPORT_SIZES)) {
            addExportSizesRow(cards.card(SettingSection.EXPORT));
        }
        return createSectionedContent(cards.sections(), this::confirmReset);
    }

    private void addFeatureRow(LinearLayout card, String iconName, String title, String description, String key,
            LinearLayout hiddenFeaturesRow) {
        LinearLayout row = rows().switchRow(card, iconName, title, description, PatchSettings.isEnabled(this, key),
                setting(key, RestartPolicy.REQUIRED, () -> PatchSettings.isEnabled(this, key)),
                (enabled) -> PatchSettings.setEnabled(this, key, enabled));
        rows().requires(row, hiddenFeaturesRow);
    }

    private void addExportFolderRow(LinearLayout card) {
        String patchName = AppliedPatches.name(PatchSettings.EXPORT_FOLDER);
        boolean unchanged = ExportFolder.isDefault(this);
        rows().showAsDefault(
                rows().choiceRow(card, "hx_snapseed_ic_folder", patchName, "Under Pictures", ExportFolder.path(this),
                        setting(PatchSettings.EXPORT_FOLDER, RestartPolicy.REQUIRED, () -> ExportFolder.path(this)),
                        (change) -> new ExportFolderDialog(this, style()).show(patchName, () -> applyChoice(change))),
                unchanged);
        rows().patchStates().report(patchName, !unchanged);
    }

    private void addExportSizesRow(LinearLayout card) {
        String patchName = AppliedPatches.name(PatchSettings.EXPORT_SIZES);
        Set<String> selectedSizes = ExportSizes.selected(this);
        List<String> shown = new ArrayList<>(ExportSizes.OFFERED);
        shown.retainAll(selectedSizes);
        rows().choiceRow(card, "hx_snapseed_ic_export_sizes", patchName,
                shown.isEmpty() ? "Adds the image sizes you choose" : TextUtils.join(", ", shown) + " px",
                setting(PatchSettings.EXPORT_SIZES, RestartPolicy.LIVE, () -> ExportSizes.selected(this)),
                (change) -> showExportSizes(patchName, change));
        rows().patchStates().report(patchName, !shown.isEmpty());
    }

    private void showExportSizes(String title, RestartSetting change) {
        List<String> offered = ExportSizes.OFFERED;
        Set<String> selectedSizes = ExportSizes.selected(this);
        String[] labels = new String[offered.size()];
        boolean[] checked = new boolean[labels.length];
        for (int index = 0; index < labels.length; index++) {
            labels[index] = offered.get(index) + " px";
            checked[index] = selectedSizes.contains(offered.get(index));
        }
        showDialog(new AlertDialog.Builder(this, dialogTheme()).setTitle(title)
            .setMultiChoiceItems(labels, checked, (dialog, index, selected) -> {
                if (selected) {
                    selectedSizes.add(offered.get(index));
                } else {
                    selectedSizes.remove(offered.get(index));
                }
            })
            .setPositiveButton(MenuStrings.text(this, "hx_menu_save", "Save"), (dialog, button) -> {
                if (ExportSizes.save(this, selectedSizes)) {
                    applyChoice(change);
                } else {
                    Toast
                        .makeText(this,
                                MenuStrings.text(this, "hx_menu_save_failed", "Couldn't save settings. Try again"),
                                Toast.LENGTH_SHORT)
                        .show();
                }
            })
            .setNegativeButton(MenuStrings.text(this, "hx_menu_cancel", "Cancel"), null));
    }

    private void applyChoice(RestartSetting change) {
        refreshContent();
        change.changed();
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
    }

    @Override
    protected void initializeSettings() {
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsStyle createStyle() {
        return new SettingsStyle(this);
    }

    @Override
    protected SharedPreferences preferencesForRestart() {
        return PatchSettings.preferences(this);
    }

    @Override
    protected boolean resetToDefaults() {
        return PatchSettings.resetToDefaults(this);
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    @Override
    protected String restartMessage() {
        return getApplicationInfo().loadLabel(getPackageManager()) + " must restart to apply the change";
    }

}
