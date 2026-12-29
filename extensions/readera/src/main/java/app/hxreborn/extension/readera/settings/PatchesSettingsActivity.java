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
package app.hxreborn.extension.readera.settings;

import java.util.Collection;
import java.util.Map;
import java.util.TreeMap;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;

import app.hxreborn.extension.readera.PatchSettings;
import app.hxreborn.extension.readera.speech.filter.SpeechFilterSettings;
import app.hxreborn.extension.readera.speech.filter.SpeechTextFilter;
import app.hxreborn.extension.readera.speech.highlight.SpeechHighlight;
import app.hxreborn.extension.readera.speech.highlight.SpeechHighlightColor;
import app.hxreborn.extension.readera.speech.screenlock.SpeechScreenLock;
import app.hxreborn.extension.readera.theme.AccentColor;
import app.hxreborn.extension.readera.theme.AccentPalette;
import app.hxreborn.extension.readera.theme.AppTheme;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public final class PatchesSettingsActivity
        extends app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase {

    private static final int DIALOG_THEME = android.R.style.Theme_DeviceDefault_Dialog_Alert;

    private static final String APP_THEME_TITLE = "App theme";

    private static final String LIBRARY_FULL_SCREEN_TITLE = "Library full screen";

    private static final String HIGHLIGHT_MENU_ICON = "ic_palette";

    private static final String RESET_DESCRIPTION = "Turns every switch back on except the screen lock, and "
            + "sets the theme, accent and spoken sentence color back to their defaults";

    private SettingsStyle style;

    private SettingsRows rows;

    private View screen;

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
        this.screen = super.createScreen();
        return this.screen;
    }

    @Override
    protected View createContent() {
        Map<String, String> explanations = appliedExplanations();
        SectionCards<SettingSection> cards = new SectionCards<>(this, SettingSection.class);
        LinearLayout appearance = cards.card(SettingSection.APPEARANCE);
        if (explanations.containsKey(APP_THEME_TITLE)) {
            RestartSetting theme = setting(AppTheme.THEME, RestartPolicy.REQUIRED, () -> AppTheme.amoledSelected(this));
            this.rows.patchChoiceRow(appearance, PatchIcons.of(APP_THEME_TITLE), APP_THEME_TITLE,
                    explanations.get(APP_THEME_TITLE), AppTheme.amoledSelected(this) ? "AMOLED ▾" : "Stock ▾", theme,
                    this::showThemeMenu);
        }
        if (explanations.containsKey(AccentColor.TITLE)) {
            this.rows.choiceRow(appearance, PatchIcons.of(AccentColor.TITLE), AccentColor.TITLE,
                    explanations.get(AccentColor.TITLE), AccentPalette.label(AccentPalette.getPreset(this)) + " ▾",
                    setting(AccentPalette.PREFERENCE_KEY, RestartPolicy.REQUIRED, () -> AccentPalette.getPreset(this)),
                    (view, change) -> new AccentColorDialog(this, this.style, DIALOG_THEME, () -> onAccentSaved(change))
                        .show());
        }
        LinearLayout speech = cards.card(SettingSection.READ_ALOUD);
        if (explanations.containsKey(SpeechScreenLock.TITLE)) {
            this.rows.patchSwitchRow(speech, PatchIcons.of(SpeechScreenLock.TITLE), SpeechScreenLock.TITLE,
                    explanations.get(SpeechScreenLock.TITLE), SpeechScreenLock.active(this),
                    setting(SpeechScreenLock.PREFERENCE, RestartPolicy.LIVE, () -> SpeechScreenLock.enabled(this)),
                    (enabled) -> SpeechScreenLock.onSwitchToggled(this, enabled));
        }
        cards.addSwitch(SettingSection.READ_ALOUD, PatchToggle.FOOTNOTES);
        cards.addSwitch(SettingSection.READ_ALOUD, PatchToggle.SKIP_HEADERS);
        cards.addSwitch(SettingSection.READ_ALOUD, PatchToggle.PAUSE_FOR_SHORT_SOUNDS);
        if (explanations.containsKey(SpeechFilterSettings.TITLE)) {
            this.rows.choiceRow(speech, PatchIcons.of(SpeechFilterSettings.TITLE), SpeechFilterSettings.TITLE,
                    explanations.get(SpeechFilterSettings.TITLE), SpeechFilterSettings.count(this) + " ›",
                    setting(SpeechFilterSettings.OMITTED_TEXT, RestartPolicy.LIVE,
                            () -> PatchSettings.speechPreferences(this)
                                .getString(SpeechFilterSettings.OMITTED_TEXT, SpeechTextFilter.DEFAULT_CONFIGURATION)),
                    (view, change) -> SpeechFilterSettings.open(this, () -> {
                        refreshContent();
                        change.changed();
                    }));
        }
        if (explanations.containsKey(SpeechHighlight.TITLE)) {
            this.rows.choiceRow(speech, PatchIcons.of(SpeechHighlight.TITLE), SpeechHighlight.TITLE,
                    explanations.get(SpeechHighlight.TITLE), SpeechHighlight.selected(this).label + " ▾",
                    setting(SpeechHighlight.PREFERENCE_KEY, RestartPolicy.LIVE, () -> SpeechHighlight.selected(this)),
                    this::showHighlightMenu);
        }
        LinearLayout library = cards.card(SettingSection.LIBRARY);
        if (explanations.containsKey(LIBRARY_FULL_SCREEN_TITLE)) {
            RestartSetting fullScreen = setting(PatchSettings.FULL_LIBRARY, RestartPolicy.LIVE,
                    () -> PatchSettings.nativeEnabled(PatchSettings.FULL_LIBRARY, false));
            this.rows.patchChoiceRow(library, PatchIcons.of(LIBRARY_FULL_SCREEN_TITLE), LIBRARY_FULL_SCREEN_TITLE,
                    explanations.get(LIBRARY_FULL_SCREEN_TITLE),
                    PatchSettings.nativeEnabled(PatchSettings.FULL_LIBRARY, false) ? "Always ▾" : "Never ▾", fullScreen,
                    this::showFullScreenMenu);
        }
        cards.addSwitch(SettingSection.LIBRARY, PatchToggle.IMPORT_LOG_NAMED_TEXT);
        cards.addSwitch(SettingSection.LIBRARY, PatchToggle.OPEN_ONLY_BOOKS);
        return createSectionedContent(cards.sections(), this::confirmReset);
    }

    static Map<String, String> appliedExplanations() {
        Map<String, String> explanations = new TreeMap<>();
        for (String entry : PatchSettings.appliedPatches().split("\\n")) {
            String[] pair = entry.split("\t", 2);
            if (pair.length == 2) {
                explanations.put(pair[0], pair[1]);
            }
        }
        return explanations;
    }

    @Override
    protected Collection<String> extraAppliedPatchNames() {
        return appliedExplanations().keySet();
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
        refreshContent();
        if (saved) {
            change.changed();
        }
    }

    private void onAccentSaved(RestartSetting change) {
        refreshContent();
        change.changed();
    }

    private void showHighlightMenu(View anchor, RestartSetting change) {
        SpeechHighlightColor current = SpeechHighlight.selected(this);
        SpeechHighlightColor[] colors = SpeechHighlightColor.values();
        MaterialMenu.Item[] items = new MaterialMenu.Item[colors.length];
        for (int index = 0; index < colors.length; index++) {
            SpeechHighlightColor color = colors[index];
            items[index] = new MaterialMenu.Item(color.label, HIGHLIGHT_MENU_ICON, color == current,
                    () -> selectHighlight(color, change));
        }
        new MaterialMenu(this, this.style).show(anchor, items);
    }

    private void selectHighlight(SpeechHighlightColor color, RestartSetting change) {
        if (color == SpeechHighlight.selected(this)) {
            return;
        }
        boolean saved = SpeechHighlight.save(this, color);
        refreshContent();
        if (saved) {
            change.changed();
        }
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
        refreshContent();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent intent) {
        super.onActivityResult(requestCode, resultCode, intent);
        if (requestCode == SpeechScreenLock.ACTIVATION_REQUEST) {
            SpeechScreenLock.onActivationResult(this);
            refreshContent();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (this.rows != null && (this.screen == null || this.screen.getParent() != null)) {
            refreshContent();
        }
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
        return !PatchToggle.OPEN_ONLY_BOOKS.isApplied() || PatchToggle.OPEN_ONLY_BOOKS.save(this, true);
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
        return getApplicationInfo().loadLabel(getPackageManager()) + " must restart to apply the change";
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
