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

import android.content.Context;

import app.hxreborn.extension.proton.PatchSettings;

@SuppressWarnings("unused")
public final class VpnCountry {

    static final String KEY = "hide_vpn_country";

    private static volatile Object serverListVersion;

    private VpnCountry() {

    }

    public static boolean isHidden() {
        return PatchSettings.isEnabled(KEY, false);
    }

    static void setHidden(boolean hidden) {
        PatchSettings.setEnabled(KEY, hidden);
        final Object version = serverListVersion;
        if (version != null) {
            increment(version);
        }
    }

    public static void setServerListVersion(Object version) {
        serverListVersion = version;
    }

    public static String displayedName(String name) {
        return isHidden() ? CountryMask.mask(name) : name;
    }

    @SuppressWarnings("deprecation")
    public static String tileServerName(Context context, String name) {
        final boolean hidden = context.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_MULTI_PROCESS)
            .getBoolean(KEY, false);
        return hidden ? CountryMask.mask(name) : name;
    }

    public static String mapCountry(String country) {
        return isHidden() ? CountryMask.NO_COUNTRY : country;
    }

    public static String quickConnectCountry(String country) {
        return isHidden() ? null : country;
    }

    public static Object cardLabels(Object labels, boolean connectedOrConnecting) {
        return connectedOrConnecting ? connectionLabels(labels) : labels;
    }

    public static Object connectionLabels(Object labels) {
        return isHidden() ? labelsNamed(labels, CountryMask.DOTS) : labels;
    }

    public static Object profileLabel(Object profile) {
        return isHidden() ? withoutCountry(profile) : profile;
    }

    static Object labelsNamed(Object labels, String name) {
        return labels;
    }

    static Object withoutCountry(Object profile) {
        return profile;
    }

    static void increment(Object version) {
    }

}
