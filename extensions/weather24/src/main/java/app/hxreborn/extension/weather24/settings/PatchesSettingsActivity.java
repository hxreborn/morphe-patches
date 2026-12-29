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
package app.hxreborn.extension.weather24.settings;

import java.util.Collection;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.view.View;

import app.hxreborn.extension.shared.hostedcomponents.HostedComponents;
import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;
import app.hxreborn.extension.weather24.PatchSettings;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static volatile int hostNightMode = Configuration.UI_MODE_NIGHT_UNDEFINED;

    static void open(Context host) {
        hostNightMode = host.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        HostedComponents.startActivity(host, new Intent(host, PatchesSettingsActivity.class));
    }

    private static int settingsThemeStyle() {
        return 0;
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
    protected int settingsTheme() {
        return settingsThemeStyle();
    }

    @Override
    protected View createContent() {
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        for (PatchToggle toggle : PatchToggle.values()) {
            cards.addSwitch(SettingSection.FORECAST, toggle);
        }
        return createSectionedContent(cards.sections(), this::confirmReset);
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
