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
package app.hxreborn.extension.netanalyzer;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Intent;
import android.os.Build;

@TargetApi(Build.VERSION_CODES.Q)
@SuppressLint("UseRequiresApi")
@SuppressWarnings("unused")
public final class PatchesMenuActivity extends app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase {

    static final String EXTRA_ENTRIES = "app.hxreborn.extension.netanalyzer.MENU_ENTRIES";

    private static final String ENTRY_SEPARATOR = ";";

    private static final String FIELD_SEPARATOR = "\\|";

    private static final int SECTION = 0;

    private static final int TITLE = 1;

    private static final int ACTIVITY = 2;

    private static final int FIELDS = 3;

    private int nightMode;

    @Override
    protected android.view.View createContent() {
        android.widget.LinearLayout column = app.hxreborn.extension.shared.patchesmenu.MenuLayout.createColumn(this);
        final String entries = getIntent().getStringExtra(EXTRA_ENTRIES);
        if (entries == null || entries.isEmpty()) {
            finish();
            return column;
        }
        String currentSection = null;
        for (String entry : entries.split(ENTRY_SEPARATOR)) {
            final String[] fields = entry.split(FIELD_SEPARATOR, FIELDS);
            if (fields.length != FIELDS) {
                continue;
            }
            if (!fields[SECTION].equals(currentSection)) {
                currentSection = fields[SECTION];
                column.addView(rows().sectionHeader(currentSection));
            }
            final String activity = fields[ACTIVITY];
            rows().actionRow(column, 0, fields[TITLE], "",
                    () -> startActivity(new Intent().setClassName(this, activity)));
        }
        return column;
    }

    @Override
    protected void onCreate(android.os.Bundle state) {
        requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        super.onCreate(state);
    }

    @Override
    protected int settingsTheme() {
        return HostScreenActivity.screenTheme();
    }

    @Override
    public void startActivityForResult(Intent intent, int requestCode, android.os.Bundle options) {
        Intent routed = app.hxreborn.extension.shared.HostedComponents.routeOrShowUnreachableMessage(this, intent);
        if (routed != null) {
            super.startActivityForResult(routed, requestCode, options);
        }
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration configuration) {
        super.onConfigurationChanged(configuration);
        if ((configuration.uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) != this.nightMode) {
            recreate();
        }
    }

    @Override
    protected void initializeSettings() {
        this.nightMode = getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsStyle createStyle() {
        return new PatchesMenuStyle(this, HostPalette.of(this));
    }

    @Override
    protected app.hxreborn.extension.shared.patchesmenu.SettingsRows createRows(
            app.hxreborn.extension.shared.patchesmenu.SettingsStyle style) {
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
    protected android.view.View createScreen() {
        PatchesMenuStyle style = (PatchesMenuStyle) style();
        android.widget.LinearLayout root = app.hxreborn.extension.shared.patchesmenu.MenuLayout.createColumn(this);
        root.setBackgroundColor(style.palette.bar);
        root.addView(style.toolbar(this), new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                style.dp(app.hxreborn.extension.shared.patchesmenu.SettingsStyle.APP_BAR_HEIGHT_DP)));
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.setBackgroundColor(style.palette.header);
        scroll.addView(createContent(), new android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT));
        app.hxreborn.extension.shared.patchesmenu.MenuLayout.addWeightedContent(root, scroll);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(android.view.WindowInsets.Type.systemBars());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                return android.view.WindowInsets.CONSUMED;
            });
        }
        return root;
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void styleSystemBars(android.view.Window window) {
        PatchesMenuStyle style = (PatchesMenuStyle) style();
        window.setStatusBarColor(style.palette.bar);
        window.setNavigationBarColor(style.palette.bar);
        window.getDecorView()
            .setSystemUiVisibility(style.dark ? 0 : android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                    | android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

}