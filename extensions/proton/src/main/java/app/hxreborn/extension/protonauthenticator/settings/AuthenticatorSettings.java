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
package app.hxreborn.extension.protonauthenticator.settings;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import android.view.View;

import app.hxreborn.extension.proton.accent.AccentColor;
import app.hxreborn.extension.proton.settings.AppSettings;
import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.protonauthenticator.layout.SettingsSections;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class AuthenticatorSettings implements AppSettings {

    @Override
    public void generalRows(SettingsScreen screen, List<View> rows) {
    }

    @Override
    public void layoutRows(SettingsScreen screen, List<View> rows) {
        if (SettingsSections.isPatched()) {
            rows.add(screen.layoutSwitchRow(PatchesIcons.SHARE, "Hide Spread the word",
                    "Hides Tell a friend and Rate app", SettingsSections.SPREAD_THE_WORD, RestartPolicy.REQUIRED));
            rows.add(screen.layoutSwitchRow(PatchesIcons.APPS, "Hide Discover Proton",
                    "Hides the Proton Mail, Pass, VPN, Drive and Calendar cards", SettingsSections.DISCOVER_PROTON,
                    RestartPolicy.REQUIRED));
            rows.add(screen.layoutSwitchRow(PatchesIcons.CAMPAIGN, "Hide Proton Pass banner",
                    "Hides the promotion card at the top of Settings", SettingsSections.PASS_BANNER,
                    RestartPolicy.REQUIRED));
        }
    }

    @Override
    public int darkButtonColor() {
        return AccentColor.STOCK_LIGHT_ACCENT;
    }

    @Override
    public String generalSummary() {
        return "Upgrade promotions and prompts";
    }

    @Override
    public String layoutSummary() {
        return "Hidden promotions and app cards";
    }

    @Override
    public boolean hasLayoutComponents() {
        return SettingsSections.isPatched();
    }

    @Override
    public Map<String, String> appliedPatchIcons() {
        return Collections.emptyMap();
    }

}
