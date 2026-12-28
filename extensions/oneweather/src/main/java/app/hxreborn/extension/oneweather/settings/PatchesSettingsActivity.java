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
package app.hxreborn.extension.oneweather.settings;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.text.TextUtils;
import android.view.View;
import android.widget.LinearLayout;

import app.hxreborn.extension.oneweather.PatchSettings;
import app.hxreborn.extension.oneweather.todaycards.TodayCard;
import app.hxreborn.extension.oneweather.todaycards.TodayCards;
import app.hxreborn.extension.shared.hostedcomponents.HostedComponents;
import app.hxreborn.extension.shared.patchesmenu.AppliedPatchNames;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.RestartSetting;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;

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
        if (AppliedPatches.isApplied(AppliedPatches.HIDE_TODAY_CARDS)) {
            addTodayCardsRow(cards.card(SettingSection.TODAY));
        }
        for (PatchToggle toggle : PatchToggle.values()) {
            cards.addSwitch(toggle.section, toggle);
        }
        return createSectionedContent(cards.sections(), this::confirmReset);
    }

    private void addTodayCardsRow(LinearLayout card) {
        String patchName = AppliedPatches.name(AppliedPatches.HIDE_TODAY_CARDS);
        String hiddenTitles = hiddenCardTitles();
        rows().choiceRow(card, "hx_oneweather_ic_today_cards", patchName,
                hiddenTitles.isEmpty() ? "Hides the weather cards you choose" : hiddenTitles,
                setting(PatchSettings.HIDDEN_TODAY_CARDS, RestartPolicy.REQUIRED,
                        () -> PatchSettings.hiddenTodayCards(this)),
                (change) -> showTodayCardSelection(patchName, change));
        rows().patchStates().report(patchName, !hiddenTitles.isEmpty());
    }

    private String hiddenCardTitles() {
        Set<String> hidden = PatchSettings.hiddenTodayCards(this);
        List<String> titles = new ArrayList<>();
        for (TodayCard card : TodayCards.offered()) {
            if (hidden.contains(card.name())) {
                titles.add(card.title(this));
            }
        }
        return TextUtils.join(", ", titles);
    }

    private void showTodayCardSelection(String title, RestartSetting change) {
        List<TodayCard> cards = TodayCards.offered();
        Set<String> saved = PatchSettings.hiddenTodayCards(this);
        Set<String> hidden = new HashSet<>(saved);
        String[] titles = new String[cards.size()];
        boolean[] checked = new boolean[cards.size()];
        for (int index = 0; index < titles.length; index++) {
            titles[index] = cards.get(index).title(this);
            checked[index] = saved.contains(cards.get(index).name());
        }
        showDialog(new AlertDialog.Builder(this, dialogTheme()).setTitle(title)
            .setMultiChoiceItems(titles, checked, (dialog, index, hide) -> {
                String key = cards.get(index).name();
                if (hide) {
                    hidden.add(key);
                } else {
                    hidden.remove(key);
                }
            })
            .setPositiveButton(MenuStrings.text(this, "hx_menu_save", "Save"), (dialog, button) -> {
                if (!hidden.equals(saved) && PatchSettings.setHiddenTodayCards(this, hidden)) {
                    refreshContent();
                    change.changed();
                }
            })
            .setNegativeButton(MenuStrings.text(this, "hx_menu_cancel", "Cancel"), null));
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
