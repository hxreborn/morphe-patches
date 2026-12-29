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
package app.hxreborn.extension.patreon.settings;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;

import app.hxreborn.extension.patreon.PatchSettings;
import app.hxreborn.extension.patreon.navigation.NavigationButtons;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.shared.patchesmenu.SectionCards;

@SuppressLint("SetTextI18n")
@SuppressWarnings("unused")
public final class PatchesSettingsActivity
        extends app.hxreborn.extension.shared.patchesmenu.PatchesSettingsActivityBase {

    private SettingsStyle style;

    @SuppressWarnings("deprecation")
    @SuppressLint("InlinedApi")
    @Override
    protected void styleSystemBars(Window window) {
        window.setStatusBarColor(this.style.screenBackground);
        window.setNavigationBarColor(this.style.screenBackground);
        window.getDecorView()
            .setSystemUiVisibility(this.style.dark ? 0
                    : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

    @Override
    protected View createContent() {
        SectionCards<PatreonSection> cards = new SectionCards<>(this, PatreonSection.class);
        for (PatreonSwitch patchSwitch : PatreonSwitch.values()) {
            cards.addSwitch(patchSwitch.section, patchSwitch);
        }
        addNavigationTabRows(cards.card(PatreonSection.NAVIGATION_BAR));
        return createSectionedContent(cards.sections(), this::confirmReset);
    }

    private void addNavigationTabRows(LinearLayout card) {
        if (!NavigationButtons.isPatched()) {
            return;
        }
        String[] descriptions = NavigationButtons.tabDescriptions();
        for (int index = 0; index < NavigationButtons.TABS.length; index++) {
            String tab = NavigationButtons.TABS[index];
            String label = NavigationButtons.TAB_LABELS[index];
            String description = descriptions[index];
            if (description == null) {
                continue;
            }
            rows().switchRow(card, NavigationButtons.TAB_ICONS[index], "Hide " + label, description,
                    NavigationButtons.isHiddenByUser(tab), setting(NavigationButtons.HIDE_TAB_KEY_PREFIX + tab,
                            RestartPolicy.REQUIRED, () -> NavigationButtons.isHiddenByUser(tab)),
                    (hidden) -> {
                        NavigationButtons.setHiddenByUser(tab, hidden);
                        reportNavigationButtonsState();
                    });
        }
        reportNavigationButtonsState();
    }

    private void reportNavigationButtonsState() {
        rows().patchStates().report(NavigationButtons.patchName(), NavigationButtons.isAnyTabHiddenByUser());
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
        return new SettingsRows(this, this.style);
    }

    @Override
    protected android.content.SharedPreferences preferencesForRestart() {
        return getSharedPreferences(PatchSettings.PREFERENCES_NAME, MODE_PRIVATE);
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
        return getApplicationInfo().loadLabel(getPackageManager()) + " must restart to apply the change";
    }

    @Override
    protected AlertDialog showDialog(AlertDialog.Builder builder) {
        return builder.show();
    }

}
