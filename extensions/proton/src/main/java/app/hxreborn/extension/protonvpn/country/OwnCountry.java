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

import app.hxreborn.extension.proton.PatchSettings;

@SuppressWarnings("unused")
public final class OwnCountry {

    static final String KEY = "hide_own_country";

    private OwnCountry() {

    }

    public static boolean isHidden() {
        return PatchSettings.isEnabled(KEY, true);
    }

    public static void setHidden(boolean hidden) {
        PatchSettings.setEnabled(KEY, hidden);
    }

    public static String displayedName(String country) {
        return isHidden() ? CountryMask.mask(country) : country;
    }

    public static String mapCountry(String country) {
        return isHidden() ? CountryMask.NO_COUNTRY : country;
    }

}
