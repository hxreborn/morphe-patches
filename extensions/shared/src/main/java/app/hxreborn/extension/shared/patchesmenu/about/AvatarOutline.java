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
package app.hxreborn.extension.shared.patchesmenu.about;

enum AvatarOutline {

    COOKIE(9, 0.13, 2),

    SUNNY(8, 0.2, 2.4),

    WIDE_COOKIE(12, 0.11, 2),

    CLOVER(8, 0.2, 0.9);

    private final int lobes;

    private final double depth;

    private final double sharpness;

    AvatarOutline(int lobes, double depth, double sharpness) {
        this.lobes = lobes;
        this.depth = depth;
        this.sharpness = sharpness;
    }

    double radius(double angle) {
        return 1 - this.depth * (1 - Math.pow(Math.abs(Math.cos(this.lobes * angle / 2)), this.sharpness));
    }

}
