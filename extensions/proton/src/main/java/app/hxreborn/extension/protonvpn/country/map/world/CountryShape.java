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

import java.util.List;

public final class CountryShape {

    public final List<float[]> outlines;

    public final float longitude;

    public final float latitude;

    public final float size;

    public CountryShape(List<float[]> outlines) {
        this.outlines = outlines;
        float[] mainland = new float[4];
        for (float[] outline : outlines) {
            final float[] bounds = bounds(outline);
            if (area(bounds) > area(mainland)) {
                mainland = bounds;
            }
        }
        this.size = Math.max(mainland[2] - mainland[0], mainland[3] - mainland[1]);
        this.longitude = (mainland[0] + mainland[2]) / 2;
        this.latitude = (mainland[1] + mainland[3]) / 2;
    }

    public boolean contains(float pointLongitude, float pointLatitude) {
        boolean inside = false;
        for (float[] outline : this.outlines) {
            for (int index = 0, before = outline.length - 2; index < outline.length; before = index, index += 2) {
                final float south = outline[index + 1];
                final float north = outline[before + 1];
                if ((south > pointLatitude) != (north > pointLatitude)
                        && pointLongitude < (outline[before] - outline[index]) * (pointLatitude - south)
                                / (north - south) + outline[index]) {
                    inside = !inside;
                }
            }
        }
        return inside;
    }

    private static float[] bounds(float[] outline) {
        final float[] bounds = { outline[0], outline[1], outline[0], outline[1] };
        for (int index = 0; index < outline.length; index += 2) {
            bounds[0] = Math.min(bounds[0], outline[index]);
            bounds[1] = Math.min(bounds[1], outline[index + 1]);
            bounds[2] = Math.max(bounds[2], outline[index]);
            bounds[3] = Math.max(bounds[3], outline[index + 1]);
        }
        return bounds;
    }

    private static float area(float[] bounds) {
        return (bounds[2] - bounds[0]) * (bounds[3] - bounds[1]);
    }

}
