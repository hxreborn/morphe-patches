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
package app.hxreborn.extension.showly;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.HostedComponents;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuText;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static volatile int hostNightMode = Configuration.UI_MODE_NIGHT_UNDEFINED;

    private SettingsStyle style;

    private SettingsRows rows;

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
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP),
                this.style.dp(CONTENT_BOTTOM_PADDING_DP));

        LinearLayout navigation = this.rows.card();
        GlassBarPreview preview = new GlassBarPreview(this, this.style);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        int previewMargin = this.style.dp(SettingsStyle.SCREEN_INSET_DP);
        previewParams.setMargins(previewMargin, previewMargin, previewMargin, previewMargin);
        navigation.addView(preview, previewParams);
        for (GlassSetting glassSetting : GlassSetting.values()) {
            this.rows.sliderRow(navigation, glassSetting,
                    setting(glassSetting.key, RestartPolicy.REQUIRED, () -> glassSetting.read(this)),
                    preview::updateAppearance);
        }
        addSection(column, "Navigation bar", navigation);

        LinearLayout about = this.rows.card();
        this.rows.actionRow(about, "hx_showly_ic_reset", "Reset to defaults", PatchesMenuText.RESET_DESCRIPTION,
                this::confirmReset);
        this.rows.valueRow(about, "hx_showly_ic_info", "App version", appVersion());
        this.rows.valueRow(about, "hx_showly_ic_patches", "Patch bundle", BuildConfig.BUNDLE_VERSION);
        addSection(column, "About", about);

        LinearLayout applied = this.rows.card();
        for (String key : AppliedPatches.keys()) {
            String name = AppliedPatches.name(key);
            if (name != null) {
                this.rows.patchRow(applied, name, AppliedPatches.description(key));
            }
        }
        addSection(column, "Applied patches", applied);
        return column;
    }

    private void addSection(LinearLayout column, String title, LinearLayout card) {
        if (card.getChildCount() == 0) {
            return;
        }
        column.addView(this.rows.sectionHeader(title));
        column.addView(card);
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
        return getApplicationInfo().loadLabel(getPackageManager()) + " must restart to apply the change.";
    }

}
