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
package app.hxreborn.extension.ultimea.settings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsPanel;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.ultimea.AppliedPatches;
import app.hxreborn.extension.ultimea.BuildConfig;
import app.hxreborn.extension.ultimea.PatchSettings;
import app.hxreborn.extension.ultimea.theme.AccentColorDialog;
import app.hxreborn.extension.ultimea.theme.AccentPalette;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    public static final String DARK_THEME_NAME = "Dark theme";

    private static final int APP_BAR_START_PADDING_DP = 4;

    private static final int BACK_ICON_INSET_DP = 12;

    private static final int TITLE_START_PADDING_DP = 12;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final String DARK_THEME_ICON = "hx_ultimea_ic_theme";

    private SettingsStyle style;

    private SettingsRows rows;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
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
    protected View createScreen() {
        View bar = appBar();
        ScrollView scroll = new ScrollView(this);
        scroll.addView(createContent(),
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return new PatchesSettingsPanel(this, this.style.screenBackground, bar, scroll).createContent();
    }

    private View appBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(this.style.dp(APP_BAR_START_PADDING_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0);
        bar.setMinimumHeight(this.style.dp(SettingsStyle.APP_BAR_HEIGHT_DP));

        ImageView back = new ImageView(this);
        back.setImageDrawable(this.style.backIcon(this.style.primaryText));
        back.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int inset = this.style.dp(BACK_ICON_INSET_DP);
        back.setPadding(inset, inset, inset, inset);
        back.setContentDescription("Back");
        back.setBackground(this.style.ripple(SettingsStyle.BACK_TOUCH_TARGET_DP / 2));
        back.setOnClickListener((view) -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(this.style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP),
                this.style.dp(SettingsStyle.BACK_TOUCH_TARGET_DP)));

        TextView title = this.style.text(PatchesMenu.SETTINGS_ROW_TITLE, SettingsStyle.BAR_TITLE_SP,
                this.style.primaryText, this.style.medium);
        title.setPadding(this.style.dp(TITLE_START_PADDING_DP), 0, 0, 0);
        SettingsStyle.markHeading(title);
        bar.addView(title);
        return bar;
    }

    @Override
    protected View createContent() {
        LinearLayout column = MenuLayout.createColumn(this);
        column.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP),
                this.style.dp(CONTENT_BOTTOM_PADDING_DP));

        LinearLayout app = this.rows.card();
        if (AppliedPatches.accentColor()) {
            this.rows.choiceRow(app, "hx_ultimea_ic_accent", "Accent color", null, AccentPalette.label(this),
                    setting(AccentPalette.PREFERENCE_KEY, RestartPolicy.LIVE, () -> AccentPalette.getPreset(this)),
                    (change) -> AccentColorDialog.show(this, change));
        }
        if (AppliedPatches.removeDistractions()) {
            this.rows.switchRow(app, "hx_ultimea_ic_distractions", AppliedPatches.removeDistractionsName(),
                    "Removes social and support entries.", PatchSettings.removeDistractions(),
                    setting(PatchSettings.REMOVE_DISTRACTIONS, RestartPolicy.REQUIRED,
                            PatchSettings::removeDistractions),
                    (enabled) -> PatchSettings.setEnabled(PatchSettings.REMOVE_DISTRACTIONS, enabled));
        }
        if (AppliedPatches.removePopups()) {
            this.rows.switchRow(app, "hx_ultimea_ic_popups", AppliedPatches.removePopupsName(),
                    "Removes promotions and ratings.", PatchSettings.removePopups(),
                    setting(PatchSettings.REMOVE_POPUPS, RestartPolicy.REQUIRED, PatchSettings::removePopups),
                    (enabled) -> PatchSettings.setEnabled(PatchSettings.REMOVE_POPUPS, enabled));
        }
        if (AppliedPatches.stopFirmwareReminders()) {
            this.rows.switchRow(app, "hx_ultimea_ic_firmware", AppliedPatches.stopFirmwareRemindersName(),
                    "Stops automatic update reminders.", PatchSettings.stopFirmwareReminders(),
                    setting(PatchSettings.STOP_FIRMWARE_REMINDERS, RestartPolicy.REQUIRED,
                            PatchSettings::stopFirmwareReminders),
                    (enabled) -> PatchSettings.setEnabled(PatchSettings.STOP_FIRMWARE_REMINDERS, enabled));
        }
        addSection(column, "App", app);

        column.addView(this.rows.resetButton(this::confirmReset));

        LinearLayout about = this.rows.card();
        this.rows.versionRows(about, "hx_ultimea_ic_info", "hx_ultimea_ic_patches", BuildConfig.BUNDLE_VERSION);
        addSection(column, "About", about);

        Map<String, String> icons = appliedIcons();
        List<String> names = new ArrayList<>();
        names.addAll(icons.keySet());
        LinearLayout applied = this.rows.card();
        Collections.sort(names);
        for (String name : names) {
            this.rows.patchRow(applied, appliedIcon(icons, name), name, null);
        }
        addSection(column, "Applied patches", applied);
        return column;
    }

    private static Map<String, String> appliedIcons() {
        Map<String, String> icons = new HashMap<>();
        putApplied(icons, AppliedPatches.disableTrackingName(), "hx_ultimea_ic_tracking");
        putApplied(icons, AppliedPatches.removeDistractionsName(), "hx_ultimea_ic_distractions");
        putApplied(icons, AppliedPatches.removePopupsName(), "hx_ultimea_ic_popups");
        putApplied(icons, AppliedPatches.stopFirmwareRemindersName(), "hx_ultimea_ic_firmware");
        putApplied(icons, AppliedPatches.xupmixName(), "hx_ultimea_ic_xupmix");
        putApplied(icons, AppliedPatches.fineEqualizerName(), "hx_ultimea_ic_equalizer");
        putApplied(icons, AppliedPatches.localEqualizerPresetsName(), "hx_ultimea_ic_presets");
        putApplied(icons, AppliedPatches.accentColorName(), "hx_ultimea_ic_accent");
        return icons;
    }

    private static void putApplied(Map<String, String> icons, String name, String icon) {
        if (name != null) {
            icons.put(name, icon);
        }
    }

    private static String appliedIcon(Map<String, String> icons, String name) {
        return DARK_THEME_NAME.equals(name) ? DARK_THEME_ICON : icons.get(name);
    }

    public SettingsRows menuRows() {
        return this.rows;
    }

    public void refreshSettings() {
        refreshContent();
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(this.rows.sectionHeader(title));
        column.addView(card);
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
    protected app.hxreborn.extension.shared.patchesmenu.SettingsRows createRows(
            app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        this.rows = new SettingsRows(this, this.style);
        return this.rows;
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
        return getApplicationInfo().loadLabel(getPackageManager()) + " must restart to apply the change.";
    }

    public void showMenuDialog(AlertDialog.Builder builder) {
        showDialog(builder);
    }

}
