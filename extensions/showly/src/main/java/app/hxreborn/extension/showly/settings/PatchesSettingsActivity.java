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
package app.hxreborn.extension.showly.settings;

import java.util.List;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.shared.glass.NavigationBarPage;
import app.hxreborn.extension.shared.hostedcomponents.HostedComponents;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.showly.BuildConfig;
import app.hxreborn.extension.showly.PatchSettings;
import app.hxreborn.extension.showly.navigation.NavigationBarPreview;
import app.hxreborn.extension.showly.navigation.NavigationBarSetting;

@SuppressWarnings("unused")
public final class PatchesSettingsActivity extends PatchesSettingsActivityBase {

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final String FLOATING_NAVIGATION_BAR_PATCH = "floatingNavigationBar";

    private static final String NAVIGATION_BAR_ICON = "hx_showly_ic_tune";

    private static final String GLASS_SEARCH_BAR_ICON = "hx_showly_ic_search";

    private static final String GLASS_SEARCH_BAR_TITLE = "Glass search bar";

    private static final String GLASS_SEARCH_BAR_DESCRIPTION = "Uses the navigation bar glass for the search bar.";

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
        addFloatingNavigationBarRows(navigation);
        addSection(column, "Interface", navigation);

        column.addView(this.rows.resetButton(this::confirmReset));

        LinearLayout about = this.rows.card();
        this.rows.versionRows(about, "hx_showly_ic_info", "hx_showly_ic_patches", BuildConfig.BUNDLE_VERSION);
        addSection(column, "About", about);

        LinearLayout applied = this.rows.card();
        for (String key : AppliedPatches.keys()) {
            String name = AppliedPatches.name(key);
            if (name != null) {
                this.rows.patchRow(applied, AppliedPatches.icon(key), name, AppliedPatches.description(key));
            }
        }
        addSection(column, "Applied patches", applied);
        return column;
    }

    private void addFloatingNavigationBarRows(LinearLayout card) {
        String name = AppliedPatches.name(FLOATING_NAVIGATION_BAR_PATCH);
        if (name == null) {
            return;
        }
        boolean enabled = PatchSettings.isFloatingNavigationBarEnabled(this);
        this.rows.switchRow(card, AppliedPatches.icon(FLOATING_NAVIGATION_BAR_PATCH), name,
                AppliedPatches.description(FLOATING_NAVIGATION_BAR_PATCH), enabled,
                setting(PatchSettings.FLOATING_NAVIGATION_BAR, RestartPolicy.ON_LEAVE,
                        () -> PatchSettings.isFloatingNavigationBarEnabled(this)),
                (checked) -> {
                    PatchSettings.setFloatingNavigationBarEnabled(this, checked);
                    refreshContent();
                });
        if (enabled) {
            this.rows.pageRow(card, NAVIGATION_BAR_ICON, NavigationBarPage.TITLE, NavigationBarPage.SUMMARY,
                    this::openNavigationBar);
        }
        this.rows.switchRow(card, GLASS_SEARCH_BAR_ICON, GLASS_SEARCH_BAR_TITLE, GLASS_SEARCH_BAR_DESCRIPTION,
                PatchSettings.isGlassSearchBarEnabled(this),
                setting(PatchSettings.GLASS_SEARCH_BAR, RestartPolicy.ON_LEAVE,
                        () -> PatchSettings.isGlassSearchBarEnabled(this)),
                (checked) -> PatchSettings.setGlassSearchBarEnabled(this, checked));
    }

    private void openNavigationBar() {
        new NavigationBarPage.Builder(this).style(this.style)
            .preview(NavigationBarPreview.create(this))
            .glassSettings(List.of(NavigationBarSetting.values()))
            .open();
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
