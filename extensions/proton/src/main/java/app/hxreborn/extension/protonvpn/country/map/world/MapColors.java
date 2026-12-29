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
package app.hxreborn.extension.protonvpn.country.map.world;

public final class MapColors {

    public final int background;

    public final int country;

    public final int border;

    public final int highlight;

    public MapColors(int background, int country, int border, int highlight) {
        this.background = background;
        this.country = country;
        this.border = border;
        this.highlight = highlight;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof MapColors)) {
            return false;
        }
        final MapColors colors = (MapColors) other;
        return this.background == colors.background && this.country == colors.country && this.border == colors.border
                && this.highlight == colors.highlight;
    }

    @Override
    public int hashCode() {
        return 31 * (31 * (31 * this.background + this.country) + this.border) + this.highlight;
    }

}
