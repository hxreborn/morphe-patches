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
package app.hxreborn.extension.bittorrent.settings;

import java.util.Arrays;
import java.util.Collection;

import android.content.SharedPreferences;
import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.bittorrent.PatchSettings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    @Override
    protected View createContent() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(style().dp(app.hxreborn.extension.shared.patchesmenu.SettingsStyle.SCREEN_INSET_DP), 0,
                style().dp(app.hxreborn.extension.shared.patchesmenu.SettingsStyle.SCREEN_INSET_DP),
                style().dp(CONTENT_BOTTOM_PADDING_DP));

        LinearLayout appearance = rows().card();
        RestartSetting amoled = setting(PatchSettings.AMOLED_KEY, RestartPolicy.REQUIRED, this::isEnabled);
        rows().switchRow(appearance, themeIconId(), settingTitle(), settingDescription(), isEnabled(), amoled,
                this::setEnabled);
        rows().patchStates().trackSwitch(primaryPatchTitle(), amoled);
        addSection(column, "Appearance", appearance);

        column.addView(rows().resetButton(this::confirmReset));

        rows().addAboutSection(column, aboutRows());
        return column;
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return Arrays.asList(premiumPatchName(), fixScreenInsetsName(), disableTrackingName());
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(rows().sectionHeader(title));
        column.addView(card);
    }

    @Override
    protected int settingsTheme() {
        return menuTheme();
    }

    static int menuTheme() {
        return 0;
    }

    @Override
    protected void initializeSettings() {
        PatchSettings.initialize(this);
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsStyle createStyle() {
        return new SettingsStyle(this);
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsRows createRows(
            app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
        return new SettingsRows(this, (SettingsStyle) style);
    }

    @Override
    protected SharedPreferences preferencesForRestart() {
        return getSharedPreferences(PatchSettings.PREFERENCES_NAME, MODE_PRIVATE);
    }

    private boolean isEnabled() {
        return PatchSettings.isEnabled();
    }

    private void setEnabled(boolean enabled) {
        PatchSettings.setEnabled(enabled);
    }

    @Override
    protected boolean resetToDefaults() {
        return PatchSettings.resetToDefaults();
    }

    private int themeIconId() {
        return SettingsStyle.themeIconId();
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    private String settingTitle() {
        return "Prefer AMOLED in dark mode";
    }

    private String primaryPatchTitle() {
        return "AMOLED dark theme";
    }

    private String settingDescription() {
        return "Makes dialogs and cards pure black";
    }

    @Override
    protected String restartMessage() {
        return "BitTorrent must restart to apply the change";
    }

    private static String premiumPatchName() {
        return null;
    }

    private static String fixScreenInsetsName() {
        return null;
    }

    private static String disableTrackingName() {
        return null;
    }

}
