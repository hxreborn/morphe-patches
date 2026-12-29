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

import android.os.Build;

enum WifiConnectMode {

    OFF("hx_protonvpn_wifi_off", "Off"),

    ANY("hx_protonvpn_wifi_any", "On any Wi-Fi"),

    WITHOUT_PASSWORD("hx_protonvpn_wifi_without_password", "Only on Wi-Fi without a password");

    private final String labelName;

    private final String englishLabel;

    WifiConnectMode(String labelName, String englishLabel) {
        this.labelName = labelName;
        this.englishLabel = englishLabel;
    }

    static WifiConnectMode fromName(String name) {
        for (WifiConnectMode mode : values()) {
            if (mode.name().equals(name) && mode.isAvailable()) {
                return mode;
            }
        }
        return OFF;
    }

    String getLabelName() {
        return this.labelName;
    }

    String getEnglishLabel() {
        return this.englishLabel;
    }

    boolean isAvailable() {
        return this != WITHOUT_PASSWORD || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    boolean matches(WifiNetwork wifi) {
        return this == ANY || (this == WITHOUT_PASSWORD && wifi.hasNoPassword());
    }

}
