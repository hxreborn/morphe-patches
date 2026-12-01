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
package app.hxreborn.extension.readera.settings;

import java.util.Map;
import java.util.TreeMap;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.hxreborn.extension.readera.BuildConfig;
import app.hxreborn.extension.readera.PatchSettings;
import app.hxreborn.extension.readera.speech.filter.SpeechFilterSettings;
import app.hxreborn.extension.readera.speech.filter.SpeechTextFilter;
import app.hxreborn.extension.readera.speech.screenlock.SpeechScreenLock;
import app.hxreborn.extension.readera.theme.AccentColor;
import app.hxreborn.extension.readera.theme.AccentPalette;
import app.hxreborn.extension.readera.theme.AppTheme;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsPanel;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public final class PatchesSettingsActivity
        extends app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase {

    private static final int APP_BAR_HEIGHT_DP = 56;

    private static final int APP_BAR_START_PADDING_DP = 4;

    private static final int BACK_TOUCH_TARGET_DP = 48;

    private static final int BACK_ICON_INSET_DP = 12;

    private static final int TITLE_START_PADDING_DP = 12;

    private static final int CONTENT_BOTTOM_PADDING_DP = 24;

    private static final int DIALOG_THEME = android.R.style.Theme_DeviceDefault_Dialog_Alert;

    private static final int RESET_TOP_MARGIN_DP = 24;

    private static final String RESET_TITLE = "Reset to defaults";

    private static final String APP_THEME_TITLE = "App theme";

    private static final String LIBRARY_FULL_SCREEN_TITLE = "Library full screen";

    private static final String RESET_DESCRIPTION = "Turns footnotes and header skipping back on, the screen lock "
            + "off, and the theme and accent back to their defaults.";

    private SettingsStyle style;

    private SettingsRows rows;

    private ScrollView scroll;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(AppTheme.wrap(base));
        AccentColor.applyToActivity(this);
    }

    @Override
    protected int settingsTheme() {
        return menuTheme();
    }

    private static int menuTheme() {
        return 0;
    }

    @SuppressWarnings("deprecation")
    @Override
    protected void styleSystemBars(Window window) {
        window.setStatusBarColor(this.style.screenBackground);
        window.setNavigationBarColor(this.style.screenBackground);
    }

    @Override
    protected View createScreen() {
        View bar = appBar();
        this.scroll = new ScrollView(this);
        this.scroll.addView(createContent(),
                new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return new PatchesSettingsPanel(this, this.style.screenBackground, bar, this.scroll).createContent();
    }

    private View appBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(this.style.appBarBackground);
        bar.setPadding(this.style.dp(APP_BAR_START_PADDING_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0);
        bar.setMinimumHeight(this.style.dp(APP_BAR_HEIGHT_DP));

        ImageView back = new ImageView(this);
        back.setImageDrawable(this.style.backIcon(this.style.primaryText));
        back.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int inset = this.style.dp(BACK_ICON_INSET_DP);
        back.setPadding(inset, inset, inset, inset);
        back.setContentDescription("Back");
        back.setBackground(this.style.ripple(BACK_TOUCH_TARGET_DP / 2));
        back.setOnClickListener((view) -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(this.style.dp(BACK_TOUCH_TARGET_DP),
                this.style.dp(BACK_TOUCH_TARGET_DP)));

        TextView title = this.style.text(PatchesMenu.SETTINGS_ROW_TITLE, SettingsStyle.BAR_TITLE_SP,
                this.style.primaryText, this.style.medium);
        title.setPadding(this.style.dp(TITLE_START_PADDING_DP), 0, 0, 0);
        SettingsStyle.markHeading(title);
        bar.addView(title);
        return bar;
    }

    @Override
    protected View createContent() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(this.style.dp(SettingsStyle.SCREEN_INSET_DP), 0, this.style.dp(SettingsStyle.SCREEN_INSET_DP),
                this.style.dp(CONTENT_BOTTOM_PADDING_DP));

        Map<String, String> explanations = new TreeMap<>();
        for (String entry : PatchSettings.appliedPatches().split("\\n")) {
            String[] pair = entry.split("\t", 2);
            if (pair.length == 2) {
                explanations.put(pair[0], pair[1]);
            }
        }
        LinearLayout appearance = this.rows.card();
        if (explanations.containsKey(APP_THEME_TITLE)) {
            this.rows.choiceRow(appearance, PatchIcons.of(APP_THEME_TITLE), APP_THEME_TITLE,
                    explanations.get(APP_THEME_TITLE), AppTheme.amoledSelected(this) ? "AMOLED ▾" : "Stock ▾",
                    setting(AppTheme.THEME, RestartPolicy.REQUIRED, () -> AppTheme.amoledSelected(this)),
                    this::showThemeMenu);
        }
        if (explanations.containsKey(AccentColor.TITLE)) {
            this.rows.choiceRow(appearance, PatchIcons.of(AccentColor.TITLE), AccentColor.TITLE,
                    explanations.get(AccentColor.TITLE), AccentPalette.label(AccentPalette.getPreset(this)) + " ▾",
                    setting(AccentPalette.PREFERENCE_KEY, RestartPolicy.REQUIRED, () -> AccentPalette.getPreset(this)),
                    (view, change) -> new AccentColorDialog(this, this.style, DIALOG_THEME, () -> onAccentSaved(change))
                        .show());
        }
        addSection(column, "Appearance", appearance);

        LinearLayout speech = this.rows.card();
        if (explanations.containsKey(SpeechScreenLock.TITLE)) {
            this.rows.switchRow(speech, PatchIcons.of(SpeechScreenLock.TITLE), SpeechScreenLock.TITLE,
                    explanations.get(SpeechScreenLock.TITLE), SpeechScreenLock.active(this),
                    setting(SpeechScreenLock.PREFERENCE, RestartPolicy.LIVE, () -> SpeechScreenLock.enabled(this)),
                    (enabled) -> SpeechScreenLock.onSwitchToggled(this, enabled));
        }
        addMirror(speech, explanations, "Read footnotes aloud", PatchSettings.FOOTNOTES, RestartPolicy.LIVE);
        addMirror(speech, explanations, "Skip headers and footers", PatchSettings.SKIP_HEADERS, RestartPolicy.LIVE);
        if (explanations.containsKey(SpeechFilterSettings.TITLE)) {
            this.rows.choiceRow(speech, PatchIcons.of(SpeechFilterSettings.TITLE), SpeechFilterSettings.TITLE,
                    explanations.get(SpeechFilterSettings.TITLE), SpeechFilterSettings.count(this) + " ›",
                    setting(SpeechFilterSettings.OMITTED_TEXT, RestartPolicy.LIVE,
                            () -> PatchSettings.speechPreferences(this)
                                .getString(SpeechFilterSettings.OMITTED_TEXT, SpeechTextFilter.DEFAULT_CONFIGURATION)),
                    (view, change) -> SpeechFilterSettings.open(this, () -> {
                        refresh();
                        change.changed();
                    }));
        }
        addSection(column, "Read aloud", speech);

        LinearLayout library = this.rows.card();
        if (explanations.containsKey(LIBRARY_FULL_SCREEN_TITLE)) {
            this.rows.choiceRow(library, PatchIcons.of(LIBRARY_FULL_SCREEN_TITLE), LIBRARY_FULL_SCREEN_TITLE,
                    explanations.get(LIBRARY_FULL_SCREEN_TITLE),
                    PatchSettings.nativeEnabled(PatchSettings.FULL_LIBRARY, false) ? "Always ▾" : "Never ▾",
                    setting(PatchSettings.FULL_LIBRARY, RestartPolicy.LIVE,
                            () -> PatchSettings.nativeEnabled(PatchSettings.FULL_LIBRARY, false)),
                    this::showFullScreenMenu);
        }
        addSection(column, "Library", library);

        LinearLayout.LayoutParams resetParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        resetParams.topMargin = this.style.dp(RESET_TOP_MARGIN_DP);
        column.addView(this.rows.resetButton(RESET_TITLE, this::confirmReset), resetParams);

        LinearLayout about = this.rows.card();
        this.rows.versionRows(about, "info", "extension", BuildConfig.BUNDLE_VERSION);
        addSection(column, "About", about);

        LinearLayout applied = this.rows.card();
        for (Map.Entry<String, String> patch : explanations.entrySet()) {
            this.rows.patchRow(applied, PatchIcons.of(patch.getKey()), patch.getKey(), patch.getValue());
        }
        addSection(column, "Applied patches", applied);
        return column;
    }

    private void showThemeMenu(View anchor, RestartSetting change) {
        boolean amoled = AppTheme.amoledSelected(this);
        new MaterialMenu(this, this.style).show(anchor,
                new MaterialMenu.Item("Stock", "stock", !amoled, () -> selectTheme(false, change)),
                new MaterialMenu.Item("AMOLED", "amoled", amoled, () -> selectTheme(true, change)));
    }

    private void selectTheme(boolean amoled, RestartSetting change) {
        if (amoled == AppTheme.amoledSelected(this)) {
            return;
        }
        boolean saved = AppTheme.saveAmoledSelected(this, amoled);
        refresh();
        if (saved) {
            change.changed();
        }
    }

    private void onAccentSaved(RestartSetting change) {
        refresh();
        change.changed();
    }

    private void showFullScreenMenu(View anchor, RestartSetting change) {
        boolean enabled = PatchSettings.nativeEnabled(PatchSettings.FULL_LIBRARY, false);
        new MaterialMenu(this, this.style).show(anchor,
                new MaterialMenu.Item("Never", "ic_fullscreen_exit", !enabled,
                        () -> setLibraryFullScreen(false, change)),
                new MaterialMenu.Item("Always", "ic_fullscreen", enabled, () -> setLibraryFullScreen(true, change)));
    }

    private void setLibraryFullScreen(boolean enabled, RestartSetting change) {
        PatchSettings.setNativeEnabled(PatchSettings.FULL_LIBRARY, enabled);
        change.changed();
        refresh();
    }

    private void refresh() {
        int position = (this.scroll != null) ? this.scroll.getScrollY() : 0;
        setContentView(createScreen());
        this.scroll.post(() -> this.scroll.scrollTo(0, position));
    }

    private void addMirror(LinearLayout card, Map<String, String> applied, String title, String key,
            RestartPolicy policy) {
        if (applied.containsKey(title)) {
            this.rows.switchRow(card, PatchIcons.of(title), title, applied.get(title),
                    PatchSettings.nativeEnabled(key, true),
                    setting(key, policy, () -> PatchSettings.nativeEnabled(key, true)),
                    (enabled) -> PatchSettings.setNativeEnabled(key, enabled));
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (requestCode == SpeechScreenLock.ACTIVATION_REQUEST) {
            SpeechScreenLock.onActivationResult(this);
            refresh();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (this.rows != null) {
            refresh();
        }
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
    protected boolean resetToDefaults() {
        PatchSettings.resetToDefaults();
        return true;
    }

    @Override
    protected android.content.SharedPreferences preferencesForRestart() {
        return PatchSettings.preferences(this);
    }

    @Override
    protected String logTag() {
        return PatchSettings.LOG_TAG;
    }

    @Override
    protected String restartMessage() {
        return getApplicationInfo().loadLabel(getPackageManager()) + " must restart to apply the change.";
    }

    @Override
    protected boolean showScreenOnCreate() {
        return false;
    }

    @Override
    protected AlertDialog showDialog(AlertDialog.Builder builder) {
        return builder.show();
    }

    @Override
    protected String resetDescription() {
        return RESET_DESCRIPTION;
    }

    @Override
    public int dialogTheme() {
        return DIALOG_THEME;
    }

}
