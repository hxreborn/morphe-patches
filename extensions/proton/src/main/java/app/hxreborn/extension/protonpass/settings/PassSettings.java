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
package app.hxreborn.extension.protonpass.settings;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import android.view.View;

import app.hxreborn.extension.proton.settings.AppSettings;
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.protonpass.autofill.AutofillConfirmGate;
import app.hxreborn.extension.protonpass.layout.LayoutComponents;
import app.hxreborn.extension.protonpass.navigationbar.NavigationBarAutoHide;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class PassSettings implements AppSettings {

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

    public static String bypassAutofillConfirmationName() {
        return null;
    }

    public static String bypassAutofillConfirmationDescription() {
        return null;
    }

    public static String hideNavigationBarOnScrollName() {
        return null;
    }

    public static String hideNavigationBarOnScrollDescription() {
        return null;
    }

    @Override
    public void accountRows(SettingsScreen screen, List<View> rows) {
    }

    @Override
    public void generalRows(SettingsScreen screen, List<View> rows) {
        if (AutofillConfirmGate.isPatched()) {
            rows.add(screen.patchSwitchRow(PatchesIcons.FACE, "Biometric autofill confirmation",
                    "Requires biometric authentication before autofilling credentials.",
                    AutofillConfirmGate.isEnabled(),
                    screen.setting(AutofillConfirmGate.KEY, RestartPolicy.LIVE, AutofillConfirmGate::isEnabled),
                    AutofillConfirmGate::setEnabled));
            rows.add(screen.patchSwitchRow(PatchesIcons.SHIELD, bypassAutofillConfirmationName(),
                    bypassAutofillConfirmationDescription(), AutofillConfirmGate.isSkipEnabled(),
                    screen.setting(AutofillConfirmGate.SKIP_KEY, RestartPolicy.LIVE, AutofillConfirmGate::isSkipEnabled),
                    AutofillConfirmGate::setSkipEnabled));
        }
    }

    @Override
    public void layoutRows(SettingsScreen screen, List<View> rows) {
        if (LayoutComponents.isPatched()) {
            rows.add(screen.layoutSwitchRow(PatchesIcons.HELP, "Hide Help center",
                    "Hides the feedback, import/export and tutorial links.", LayoutComponents.HELP_CENTER,
                    RestartPolicy.REQUIRED));
            if (LayoutComponents.hasSpreadTheWord()) {
                rows.add(screen.layoutSwitchRow(PatchesIcons.SHARE, "Hide Spread the word",
                        "Hides Tell a friend and Rate app.", LayoutComponents.SPREAD_THE_WORD, RestartPolicy.REQUIRED));
            }
            rows.add(screen.layoutSwitchRow(PatchesIcons.POLICY, "Hide About",
                    "Hides Privacy policy and Terms of service.", LayoutComponents.ABOUT, RestartPolicy.REQUIRED));
        }
        if (NavigationBarAutoHide.isPatched()) {
            rows.add(screen.patchSwitchRow(PatchesIcons.SWIPE_VERTICAL, hideNavigationBarOnScrollName(),
                    hideNavigationBarOnScrollDescription(), NavigationBarAutoHide.isEnabled(),
                    screen.setting(NavigationBarAutoHide.KEY, RestartPolicy.LIVE, NavigationBarAutoHide::isEnabled),
                    NavigationBarAutoHide::setEnabled));
        }
    }

    @Override
    public boolean hasLayoutComponents() {
        return LayoutComponents.isPatched();
    }

    @Override
    public Map<String, String> appliedPatchIcons() {
        final Map<String, String> icons = new LinkedHashMap<>();
        if (AutofillConfirmGate.isPatched()) {
            icons.put(bypassAutofillConfirmationName(), PatchesIcons.SHIELD);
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
