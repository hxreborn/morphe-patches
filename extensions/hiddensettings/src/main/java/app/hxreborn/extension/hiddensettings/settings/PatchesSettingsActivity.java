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
package app.hxreborn.extension.hiddensettings.settings;

import java.util.Collection;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.hiddensettings.PatchSettings;
import app.hxreborn.extension.hiddensettings.theme.AmoledSurfaces;
import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private SettingsStyle style;

    @Override
    protected int settingsTheme() {
        return menuTheme();
    }

    private static int menuTheme() {
        return 0;
    }

    @Override
    protected View createContent() {
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        if (AppliedPatches.isApplied(AppliedPatches.AMOLED_THEME)) {
            addAmoledRows(cards.card(SettingSection.APPEARANCE));
        }
        return createSectionedContent(cards.sections(), this::confirmReset);
    }

    private void addAmoledRows(LinearLayout card) {
        View themeRow = rows().savedPatchSwitchRow(card, "hx_hiddensettings_ic_theme",
                AppliedPatches.name(AppliedPatches.AMOLED_THEME),
                MenuStrings.text(this, "hx_hiddensettings_menu_amoled_description", "Makes dark mode pure black"),
                PatchSettings.amoledTheme(this),
                setting(PatchSettings.AMOLED_THEME, RestartPolicy.REQUIRED, () -> PatchSettings.amoledTheme(this)),
                (enabled) -> PatchSettings.setAmoledTheme(this, enabled));
        rows().choiceRow(card, "hx_hiddensettings_ic_surfaces", surfacesTitle(),
                MenuStrings.text(this, "hx_hiddensettings_menu_surfaces_description",
                        "Cards, drawer and bottom sheets"),
                surfacesLabel(PatchSettings.amoledSurfaces(this)), setting(PatchSettings.AMOLED_SURFACES,
                        RestartPolicy.REQUIRED, () -> PatchSettings.amoledSurfaces(this)),
                this::chooseSurfaces);
        rows().requires(SettingsRows.lastRow(card), themeRow);
    }

    private void chooseSurfaces(RestartSetting setting) {
        AmoledSurfaces[] choices = AmoledSurfaces.values();
        String[] labels = new String[choices.length];
        for (int index = 0; index < choices.length; index++) {
            labels[index] = surfacesLabel(choices[index]);
        }
        AlertDialog.Builder dialog = new AlertDialog.Builder(this, dialogTheme()).setTitle(surfacesTitle())
            .setSingleChoiceItems(labels, PatchSettings.amoledSurfaces(this).ordinal(), (picker, which) -> {
                if (PatchSettings.setAmoledSurfaces(this, choices[which])) {
                    setting.changed();
                }
                picker.dismiss();
                refreshContent();
            })
            .setNegativeButton(MenuStrings.text(this, "hx_menu_cancel", "Cancel"), null);
        showDialog(dialog);
    }

    private String surfacesTitle() {
        return MenuStrings.text(this, "hx_hiddensettings_menu_surfaces", "Surfaces");
    }

    private String surfacesLabel(AmoledSurfaces surfaces) {
        if (surfaces == AmoledSurfaces.DIMMED) {
            return MenuStrings.text(this, "hx_hiddensettings_menu_surfaces_dimmed", "Dimmed");
        }
        if (surfaces == AmoledSurfaces.ORIGINAL) {
            return MenuStrings.text(this, "hx_hiddensettings_menu_surfaces_original", "Original");
        }
        return MenuStrings.text(this, "hx_hiddensettings_menu_surfaces_black", "Black");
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
        this.style = new SettingsStyle(this);
        return this.style;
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
