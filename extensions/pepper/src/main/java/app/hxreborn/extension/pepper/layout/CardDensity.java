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
package app.hxreborn.extension.pepper.layout;

import android.content.Context;

import app.hxreborn.extension.pepper.PatchSettings;

enum CardDensity {

    DEFAULT("default", "Default", "Stock Pepper card"),

    COMPACT("compact", "Compact", "Image 92 dp, title 2 lines, button 40 dp"),

    DENSE("dense", "Dense", "Image 72 dp, title 1 line, no poster row");

    final String key;

    final String label;

    final String detail;

    CardDensity(String key, String label, String detail) {
        this.key = key;
        this.label = label;
        this.detail = detail;
    }

    static CardDensity read(Context context) {
        String key = PatchSettings.preferences(context).getString(PatchSettings.DEAL_CARD_DENSITY, COMPACT.key);
        for (CardDensity density : values()) {
            if (density.key.equals(key)) {
                return density;
            }
        }
        return COMPACT;
    }

    boolean save(Context context) {
        return PatchSettings.preferences(context).edit().putString(PatchSettings.DEAL_CARD_DENSITY, this.key).commit();
    }

}
