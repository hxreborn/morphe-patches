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
package app.hxreborn.extension.ultimea.settings;

import java.util.Collection;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;
import app.hxreborn.extension.ultimea.PatchSettings;
import app.hxreborn.extension.ultimea.theme.AccentColorDialog;
import app.hxreborn.extension.ultimea.theme.AccentPalette;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final String RESTART_PROMPT_KEY = "hx_ultimea_restart_prompt";

    private SettingsStyle style;

    private boolean restartPromptAfterRecreate;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null && state.getBoolean(RESTART_PROMPT_KEY)) {
            confirmRestartIfPending();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean(RESTART_PROMPT_KEY, this.restartPromptAfterRecreate);
    }

    @Override
    protected int settingsTheme() {
        return menuTheme();
    }

    private static int menuTheme() {
        return 0;
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            styleSystemBars(getWindow());
        }
    }

    @SuppressWarnings("deprecation")
    @SuppressLint("InlinedApi")
    @Override
    protected void styleSystemBars(Window window) {
        window.setStatusBarColor(this.style.screenBackground);
        window.setNavigationBarColor(this.style.screenBackground);
        window.getDecorView()
            .setSystemUiVisibility(this.style.dark ? 0
                    : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(this.style.dark ? 0 : lightBars, lightBars);
            }
        }
    }

    @Override
    protected View createContent() {
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        addThemeRow(this, cards.card(SettingSection.APP));
        if (AppliedPatches.isApplied(AppliedPatches.ACCENT_COLOR)) {
            rows().choiceRow(cards.card(SettingSection.APP), "hx_ultimea_ic_accent", "Accent color", null,
                    AccentPalette.label(this),
                    setting(AccentPalette.PREFERENCE_KEY, RestartPolicy.LIVE, () -> AccentPalette.getPreset(this)),
                    (change) -> AccentColorDialog.show(this, change));
        }
        for (PatchToggle toggle : PatchToggle.values()) {
            cards.addSwitch(SettingSection.APP, toggle);
        }
        return createSectionedContent(cards.sections(), () -> confirmReset(this::resetAndRefresh));
    }

    private static void addThemeRow(Activity activity, LinearLayout card) {
    }

    private void resetAndRefresh() {
        String accent = AccentPalette.getPreset(this);
        resetToDefaults();
        if (accent.equals(AccentPalette.getPreset(this))) {
            refreshContent();
            confirmRestartIfPending();
            return;
        }
        this.restartPromptAfterRecreate = true;
        recreate();
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return AppliedPatchNames.of(AppliedPatches.keys(), AppliedPatches::name);
    }

    public void refreshSettings() {
        refreshContent();
    }

    @Override
    protected void restartApp() {
        Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
        if (launch == null) {
            return;
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(launch);
        Runtime.getRuntime().exit(0);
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
    protected boolean resetToDefaults() {
        PatchSettings.resetToDefaults();
        return true;
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    @Override
    protected String restartMessage() {
        return getApplicationInfo().loadLabel(getPackageManager()) + " must restart to apply the change";
    }

    public void showMenuDialog(AlertDialog.Builder builder) {
        showDialog(builder);
    }

}
