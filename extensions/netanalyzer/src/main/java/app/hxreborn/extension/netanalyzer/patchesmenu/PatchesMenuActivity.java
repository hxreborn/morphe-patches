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
package app.hxreborn.extension.netanalyzer.patchesmenu;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import app.hxreborn.extension.netanalyzer.BuildConfig;
import app.hxreborn.extension.netanalyzer.ui.HostPalette;
import app.hxreborn.extension.netanalyzer.ui.HostScreenActivity;
import app.hxreborn.extension.shared.hostedcomponents.HostedComponents;
import app.hxreborn.extension.shared.patchesmenu.MenuLayout;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.SettingsRows;
import app.hxreborn.extension.shared.patchesmenu.SettingsStyle;

@TargetApi(Build.VERSION_CODES.Q)
@SuppressLint("UseRequiresApi")
@SuppressWarnings("unused")
public final class PatchesMenuActivity extends PatchesSettingsActivityBase {

    public static final String EXTRA_ENTRIES = "app.hxreborn.extension.netanalyzer.MENU_ENTRIES";

    private static final String ENTRY_SEPARATOR = ";";

    private static final String FIELD_SEPARATOR = "\\|";

    private static final int SECTION = 0;

    private static final int TITLE = 1;

    private static final int ACTIVITY = 2;

    private static final int FIELDS = 3;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private int nightMode;

    @Override
    protected View createContent() {
        LinearLayout column = MenuLayout.createColumn(this);
        column.setPaddingRelative(style().dp(SettingsStyle.SCREEN_INSET_DP), 0,
                style().dp(SettingsStyle.SCREEN_INSET_DP), style().dp(CONTENT_BOTTOM_PADDING_DP));
        final String entries = getIntent().getStringExtra(EXTRA_ENTRIES);
        if (entries == null || entries.isEmpty()) {
            finish();
            return column;
        }
        String currentSection = null;
        LinearLayout card = null;
        for (String entry : entries.split(ENTRY_SEPARATOR)) {
            final String[] fields = entry.split(FIELD_SEPARATOR, FIELDS);
            if (fields.length != FIELDS) {
                continue;
            }
            if (!fields[SECTION].equals(currentSection)) {
                currentSection = fields[SECTION];
                column.addView(rows().sectionHeader(currentSection));
                card = rows().card();
                column.addView(card);
            }
            final String activity = fields[ACTIVITY];
            rows().pageRow(card, fields[TITLE], fields[TITLE], "",
                    () -> startActivity(new Intent().setClassName(this, activity)));
        }
        LinearLayout about = rows().card();
        rows().versionRows(about, "info", "extension", BuildConfig.BUNDLE_VERSION);
        column.addView(rows().sectionHeader("About"));
        column.addView(about);
        LinearLayout applied = rows().card();
        AppliedPatches.addRows(rows(), applied);
        if (applied.getChildCount() > 0) {
            column.addView(rows().sectionHeader("Applied patches"));
            column.addView(applied);
        }
        return column;
    }

    @Override
    protected void onCreate(Bundle state) {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(state);
    }

    @Override
    protected int settingsTheme() {
        return HostScreenActivity.screenTheme();
    }

    @Override
    public void startActivityForResult(Intent intent, int requestCode, Bundle options) {
        Intent routed = HostedComponents.routeOrShowUnreachableMessage(this, intent);
        if (routed != null) {
            super.startActivityForResult(routed, requestCode, options);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if ((configuration.uiMode & Configuration.UI_MODE_NIGHT_MASK) != this.nightMode) {
            recreate();
        }
    }

    @Override
    protected void initializeSettings() {
        this.nightMode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
    }

    @Override
    protected SettingsStyle createStyle() {
        return new PatchesMenuStyle(this, HostPalette.of(this));
    }

    @Override
    protected SettingsRows createRows(SettingsStyle style) {
        return new PatchesMenuRows(this, (PatchesMenuStyle) style);
    }

    @Override
    protected boolean resetToDefaults() {
        return true;
    }

    @Override
    protected String logTag() {
        return "hxNetAnalyzer";
    }

    @Override
    protected String restartMessage() {
        return "Network Analyzer must restart to apply the change.";
    }

    @Override
    protected View createScreen() {
        PatchesMenuStyle style = (PatchesMenuStyle) style();
        LinearLayout root = MenuLayout.createColumn(this);
        root.setBackgroundColor(style.palette.bar);
        root.addView(style.toolbar(this), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                style.dp(SettingsStyle.APP_BAR_HEIGHT_DP)));
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(style.palette.header);
        scroll.setClipToPadding(false);
        scroll.addView(createContent(),
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        MenuLayout.addWeightedContent(root, scroll);
        HostScreenActivity.padForSystemBars(root);
        return root;
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void styleSystemBars(Window window) {
        PatchesMenuStyle style = (PatchesMenuStyle) style();
        window.setStatusBarColor(style.palette.bar);
        window.setNavigationBarColor(style.palette.header);
        window.getDecorView()
            .setSystemUiVisibility(
                    style.dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

}
