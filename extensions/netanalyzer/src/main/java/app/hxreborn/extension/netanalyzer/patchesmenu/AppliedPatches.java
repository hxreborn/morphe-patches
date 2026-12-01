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
package app.hxreborn.extension.netanalyzer.patchesmenu;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import android.widget.LinearLayout;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

@SuppressWarnings("unused")
final class AppliedPatches {

    private static final String ENTRY_SEPARATOR = "\n";

    private static final String FIELD_SEPARATOR = "\t";

    private static final int FIELDS = 2;

    private static final Map<String, String> ICONS = createIcons();

    private AppliedPatches() {
    }

    private static String entries() {
        return "";
    }

    static void addRows(SettingsRows rows, LinearLayout card) {
        for (String entry : entries().split(ENTRY_SEPARATOR)) {
            String[] fields = entry.split(FIELD_SEPARATOR, FIELDS);
            if (fields.length == FIELDS) {
                rows.patchRow(card, icon(fields[0]), fields[0], fields[1]);
            }
        }
    }

    private static String icon(String name) {
        String icon = ICONS.get(name);
        return (icon != null) ? icon : "";
    }

    private static Map<String, String> createIcons() {
        Map<String, String> icons = new HashMap<>();
        icons.put("Bonjour browser", "lan");
        icons.put("Common ports list", "settings_ethernet");
        icons.put("Custom device names", "label");
        icons.put("Export results", "share");
        icons.put("External IP details", "public");
        icons.put("Host details", "dns");
        icons.put("LAN device details", "lan");
        icons.put("LAN scan history", "history");
        icons.put("Ping statistics", "network_ping");
        icons.put("Settings", "settings");
        icons.put("Speed test", "speed");
        icons.put("Tool options", "tune");
        icons.put("Tools history", "manage_history");
        icons.put("UPnP browser", "router");
        icons.put("Visual traceroute", "route");
        icons.put("Wi-Fi channel usage", "wifi_channel");
        icons.put("Wi-Fi network details", "graphic_eq");
        return Collections.unmodifiableMap(icons);
    }

}
