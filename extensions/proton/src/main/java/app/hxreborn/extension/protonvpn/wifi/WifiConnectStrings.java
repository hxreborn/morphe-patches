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

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class WifiConnectStrings {

    private final Context context;

    WifiConnectStrings(Context context) {
        this.context = context;
    }

    String title() {
        return text("hx_protonvpn_wifi_title", "Connect on Wi-Fi");
    }

    String hint() {
        return text("hx_protonvpn_wifi_hint",
                "Connects when your phone joins a Wi-Fi network, also while the app is closed");
    }

    String mode(WifiConnectMode mode) {
        return text(mode.getLabelName(), mode.getEnglishLabel());
    }

    String disconnectTitle() {
        return text("hx_protonvpn_wifi_disconnect_title", "Disconnect when leaving Wi-Fi");
    }

    String disconnectSummary() {
        return text("hx_protonvpn_wifi_disconnect_summary", "Ends the VPN only if Connect on Wi-Fi started it");
    }

    String cancel() {
        return text("hx_menu_cancel", "Cancel");
    }

    private String text(String name, String english) {
        return MenuStrings.text(this.context, name, english);
    }

}
