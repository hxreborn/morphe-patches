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
package app.hxreborn.extension.protonvpn.country.map;

import android.os.Build;

import app.hxreborn.extension.proton.PatchSettings;

public enum MapStyle {

    STILL("Still map"),

    DRIFTING("Drifting map"),

    GLOBE("Spinning globe"),

    TOUR("Country tour");

    public static final String KEY = "hidden_country_map_style";

    private static final MapStyle DEFAULT = GLOBE;

    private final String label;

    MapStyle(String label) {
        this.label = label;
    }

    public static boolean isSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;
    }

    public static MapStyle current() {
        return isSupported() ? fromName(PatchSettings.getString(KEY, DEFAULT.name())) : STILL;
    }

    static void select(MapStyle style) {
        PatchSettings.setString(KEY, style.name());
    }

    static MapStyle fromName(String name) {
        for (MapStyle style : values()) {
            if (style.name().equals(name)) {
                return style;
            }
        }
        return DEFAULT;
    }

    public String getLabel() {
        return this.label;
    }

}
