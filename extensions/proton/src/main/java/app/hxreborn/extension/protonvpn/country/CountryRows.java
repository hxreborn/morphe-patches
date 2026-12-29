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
package app.hxreborn.extension.protonvpn.country;

import java.util.List;

import android.view.View;

import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.protonvpn.country.map.HiddenMap;
import app.hxreborn.extension.protonvpn.country.map.MapStyle;
import app.hxreborn.extension.protonvpn.country.map.MapStyleDialog;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class CountryRows {

    private CountryRows() {

    }

    public static void add(SettingsScreen screen, List<View> rows) {
        reportPatchState(screen);
        rows.add(screen.switchRow(PatchesIcons.PUBLIC, "Hide own country",
                "Hides it on the map and shows dots while disconnected or connecting", OwnCountry.isHidden(),
                screen.setting(OwnCountry.KEY, RestartPolicy.LIVE, OwnCountry::isHidden), (hidden) -> {
                    OwnCountry.setHidden(hidden);
                    reportPatchState(screen);
                }));
        rows.add(screen.switchRow(PatchesIcons.SHIELD, "Hide VPN country",
                "Hides the connected country and server in the app, widget, tile and notification",
                VpnCountry.isHidden(), screen.setting(VpnCountry.KEY, RestartPolicy.LIVE, VpnCountry::isHidden),
                (hidden) -> {
                    VpnCountry.setHidden(hidden);
                    reportPatchState(screen);
                }));
        if (MapStyle.isSupported()) {
            rows.add(screen.choiceRow(PatchesIcons.PALETTE, MapStyleDialog.TITLE, MapStyle.current().getLabel(),
                    screen.setting(MapStyle.KEY, RestartPolicy.LIVE, MapStyle::current),
                    (change) -> MapStyleDialog.show(screen.activity(), () -> {
                        HiddenMap.redraw();
                        screen.recreateContent();
                        change.changed();
                    })));
        }
    }

    private static void reportPatchState(SettingsScreen screen) {
        screen.reportPatchState(VpnSettings.hideCountryName(), OwnCountry.isHidden() || VpnCountry.isHidden());
    }

}
