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
package app.hxreborn.extension.protonpass.settings;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import android.view.View;

import app.hxreborn.extension.proton.settings.AppSettings;
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.protonpass.autofill.AutofillConfirmation;
import app.hxreborn.extension.protonpass.autofill.SaveExclusions;
import app.hxreborn.extension.protonpass.layout.LayoutComponents;
import app.hxreborn.extension.protonpass.navigationbar.NavigationBarAutoHide;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class PassSettings implements AppSettings {

    private static final int DARK_BUTTON_COLOR = 0xFF6464CE;

    public static boolean hidePromotionalMessages() {
        return false;
    }

    public static String hidePromotionalMessagesName() {
        return null;
    }

    public static boolean removeFreeAccountsLimit() {
        return false;
    }

    public static String removeFreeAccountsLimitName() {
        return null;
    }

    public static String skipAutofillConfirmationName() {
        return null;
    }

    public static String neverSaveInChosenAppsName() {
        return null;
    }

    public static String hideNavigationBarOnScrollName() {
        return null;
    }

    public static String hideNavigationBarOnScrollDescription() {
        return null;
    }

    @Override
    public void generalRows(SettingsScreen screen, List<View> rows) {
        if (AutofillConfirmation.isPatched()) {
            rows.add(screen.patchSwitchRow(PatchesIcons.FAST_FORWARD, skipAutofillConfirmationName(),
                    "Autofills web logins without asking", AutofillConfirmation.isSkipEnabled(),
                    screen.setting(AutofillConfirmation.KEY, RestartPolicy.LIVE, AutofillConfirmation::isSkipEnabled),
                    AutofillConfirmation::setSkipEnabled));
        }
        if (SaveExclusions.isPatched()) {
            SaveExclusions.addRow(screen, rows, neverSaveInChosenAppsName());
        }
    }

    @Override
    public void layoutRows(SettingsScreen screen, List<View> rows) {
        if (LayoutComponents.isPatched()) {
            rows.add(screen.layoutSwitchRow(PatchesIcons.HELP, "Hide Help center",
                    "Hides the feedback, import/export and tutorial links", LayoutComponents.HELP_CENTER,
                    RestartPolicy.REQUIRED));
            if (LayoutComponents.hasSpreadTheWord()) {
                rows.add(screen.layoutSwitchRow(PatchesIcons.SHARE, "Hide Spread the word",
                        "Hides Tell a friend and Rate app", LayoutComponents.SPREAD_THE_WORD, RestartPolicy.REQUIRED));
            }
            rows.add(screen.layoutSwitchRow(PatchesIcons.POLICY, "Hide About",
                    "Hides Privacy policy and Terms of service", LayoutComponents.ABOUT, RestartPolicy.REQUIRED));
        }
        if (NavigationBarAutoHide.isPatched()) {
            rows.add(screen.patchSwitchRow(PatchesIcons.SWIPE_VERTICAL, hideNavigationBarOnScrollName(),
                    hideNavigationBarOnScrollDescription(), NavigationBarAutoHide.isEnabled(),
                    screen.setting(NavigationBarAutoHide.KEY, RestartPolicy.LIVE, NavigationBarAutoHide::isEnabled),
                    NavigationBarAutoHide::setEnabled));
        }
    }

    @Override
    public int darkButtonColor() {
        return DARK_BUTTON_COLOR;
    }

    @Override
    public String generalSummary() {
        return "Autofill and upgrade promotions";
    }

    @Override
    public String layoutSummary() {
        return "Navigation bar and hidden links";
    }

    @Override
    public boolean hasLayoutComponents() {
        return LayoutComponents.isPatched();
    }

    @Override
    public Map<String, String> appliedPatchIcons() {
        final Map<String, String> icons = new LinkedHashMap<>();
        if (AutofillConfirmation.isPatched()) {
            icons.put(skipAutofillConfirmationName(), PatchesIcons.FAST_FORWARD);
        }
        if (SaveExclusions.isPatched()) {
            icons.put(neverSaveInChosenAppsName(), PatchesIcons.KEY_OFF);
        }
        if (NavigationBarAutoHide.isPatched()) {
            icons.put(hideNavigationBarOnScrollName(), PatchesIcons.SWIPE_VERTICAL);
        }
        if (hidePromotionalMessages()) {
            icons.put(hidePromotionalMessagesName(), PatchesIcons.CAMPAIGN);
        }
        if (removeFreeAccountsLimit()) {
            icons.put(removeFreeAccountsLimitName(), PatchesIcons.GROUP_ADD);
        }
        return icons;
    }

}
