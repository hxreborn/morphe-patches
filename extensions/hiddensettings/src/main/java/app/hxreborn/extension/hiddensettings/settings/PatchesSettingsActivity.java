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
package app.hxreborn.extension.hiddensettings.settings;

import java.util.Arrays;
import java.util.Collection;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.hiddensettings.PatchSettings;
import app.hxreborn.extension.hiddensettings.theme.AmoledSurfaces;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private SettingsStyle style;

    private SettingsRows rows;

    @Override
    protected int settingsTheme() {
        return menuTheme();
    }

    private static int menuTheme() {
        return 0;
    }

    @Override
    protected View createContent() {
        LinearLayout column = MenuLayout.createColumn(this);
        column.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP),
                this.style.dp(CONTENT_BOTTOM_PADDING_DP));
        if (AppliedPatches.amoledTheme()) {
            LinearLayout appearance = this.rows.card();
            boolean amoled = PatchSettings.amoledTheme(this);
            this.rows.patchSwitchRow(appearance, "hx_hiddensettings_ic_theme", AppliedPatches.amoledThemeName(),
                    MenuStrings.text(this, "hx_hiddensettings_menu_amoled_description", "Makes dark mode pure black"),
                    amoled,
                    setting(PatchSettings.AMOLED_THEME, RestartPolicy.REQUIRED, () -> PatchSettings.amoledTheme(this)),
                    (enabled) -> {
                        PatchSettings.setAmoledTheme(this, enabled);
                        refreshContent();
                    });
            if (amoled) {
                this.rows.choiceRow(appearance, "hx_hiddensettings_ic_surfaces", surfacesTitle(),
                        MenuStrings.text(this, "hx_hiddensettings_menu_surfaces_description",
                                "Cards, drawer and bottom sheets"),
                        surfacesLabel(PatchSettings.amoledSurfaces(this)), setting(PatchSettings.AMOLED_SURFACES,
                                RestartPolicy.REQUIRED, () -> PatchSettings.amoledSurfaces(this)),
                        this::chooseSurfaces);
            }
            column.addView(
                    this.rows.sectionHeader(MenuStrings.text(this, "hx_hiddensettings_menu_appearance", "Appearance")));
            column.addView(appearance);
        }
        column.addView(this.rows.resetButton(this::confirmReset));
        this.rows.addAboutSection(column, aboutRows());
        return column;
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
        return Arrays.asList(AppliedPatches.unlockPremiumName(), AppliedPatches.removeAdsName(),
                AppliedPatches.gmsCoreSupportName());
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
    protected app.hxreborn.extension.shared.patchesmenu.SettingsRows createRows(
            app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        this.rows = new SettingsRows(this, this.style);
        return this.rows;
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
