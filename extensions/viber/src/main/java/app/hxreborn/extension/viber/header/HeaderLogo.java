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
package app.hxreborn.extension.viber.header;

import java.util.Locale;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

public enum HeaderLogo {

    VIBER("Viber"), VIBER_WITH_ICON("Viber with icon"), ICON_ONLY("Icon only"), ORIGINAL("Original");

    private static final String LABEL_PREFIX = "hx_viber_header_";

    private final String label;

    HeaderLogo(String label) {
        this.label = label;
    }

    public static HeaderLogo of(String key) {
        for (HeaderLogo logo : values()) {
            if (logo.key().equals(key)) {
                return logo;
            }
        }
        return VIBER;
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String label(Context context) {
        return MenuStrings.text(context, LABEL_PREFIX + key(), this.label);
    }

}
