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

import android.app.Application;

@SuppressWarnings("unused")
public final class CompactDealCards {

    private static CardDensity density = CardDensity.DEFAULT;

    private CompactDealCards() {
    }

    public static void initialize(Application application) {
        density = CardDensity.read(application);
    }

    public static int resource(int stockId) {
        return resource(density, stockId);
    }

    static int resource(CardDensity selected, int stockId) {
        if (selected == CardDensity.COMPACT) {
            return compactResource(stockId);
        }
        if (selected == CardDensity.DENSE) {
            return denseResource(stockId);
        }
        return stockId;
    }

    private static int compactResource(int stockId) {
        return stockId;
    }

    private static int denseResource(int stockId) {
        return stockId;
    }

}
