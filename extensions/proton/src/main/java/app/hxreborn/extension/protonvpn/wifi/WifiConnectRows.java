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
package app.hxreborn.extension.protonvpn.wifi;

import java.util.List;

import android.view.View;

import app.hxreborn.extension.proton.settings.PatchesIcons;
import app.hxreborn.extension.proton.settings.SettingsScreen;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

@SuppressWarnings("unused")
public final class WifiConnectRows {

    private WifiConnectRows() {

    }

    public static void add(SettingsScreen screen, List<View> rows) {
        final WifiConnectStrings strings = new WifiConnectStrings(screen.activity());
        final WifiConnectMode mode = WifiConnect.mode();
        screen.reportPatchState(VpnSettings.connectOnWifiName(), mode != WifiConnectMode.OFF);
        rows.add(screen.choiceRow(PatchesIcons.WIFI, strings.title(), strings.mode(mode),
                screen.setting(WifiConnect.MODE_KEY, RestartPolicy.LIVE, WifiConnect::mode),
                (change) -> WifiConnectDialog.show(screen.activity(), () -> {
                    screen.recreateContent();
                    change.changed();
                })));
        if (mode != WifiConnectMode.OFF) {
            rows.add(screen.switchRow(PatchesIcons.TOGGLE_ON, strings.disconnectTitle(), strings.disconnectSummary(),
                    WifiConnect.isDisconnectOnLeavingEnabled(), screen.setting(WifiConnect.DISCONNECT_KEY,
                            RestartPolicy.LIVE, WifiConnect::isDisconnectOnLeavingEnabled),
                    WifiConnect::setDisconnectOnLeavingEnabled));
        }
    }

}
