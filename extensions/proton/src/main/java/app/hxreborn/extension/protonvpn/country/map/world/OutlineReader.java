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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class OutlineReader {

    private final String path;

    private final List<float[]> outlines = new ArrayList<>();

    private float[] points = new float[64];

    private int count;

    private int position;

    OutlineReader(String path) {
        this.path = path;
    }

    List<float[]> read() {
        char command = 0;
        float x = 0f;
        float y = 0f;
        while (skipSeparators()) {
            final char next = this.path.charAt(this.position);
            if (Character.isLetter(next)) {
                command = next;
                this.position++;
                if (command == 'M' || command == 'm') {
                    finishOutline();
                } else if (command == 'Z' || command == 'z') {
                    x = this.points[0];
                    y = this.points[1];
                }
                continue;
            }
            final boolean relative = Character.isLowerCase(command);
            switch (Character.toUpperCase(command)) {
                case 'M':
                case 'L':
                    x = number() + (relative ? x : 0f);
                    skipSeparators();
                    y = number() + (relative ? y : 0f);
                    break;
                case 'H':
                    x = number() + (relative ? x : 0f);
                    break;
                case 'V':
                    y = number() + (relative ? y : 0f);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported map path command");
            }
            addPoint(x, y);
        }
        finishOutline();
        return this.outlines;
    }

    private boolean skipSeparators() {
        while (this.position < this.path.length()
                && (this.path.charAt(this.position) == ',' || this.path.charAt(this.position) <= ' ')) {
            this.position++;
        }
        return this.position < this.path.length();
    }

    private float number() {
        final int start = this.position;
        boolean fraction = false;
        while (this.position < this.path.length()) {
            final char next = this.path.charAt(this.position);
            final boolean sign = next == '-' && this.position == start;
            final boolean point = next == '.' && !fraction;
            if (!sign && !point && (next < '0' || next > '9')) {
                break;
            }
            fraction |= point;
            this.position++;
        }
        return Float.parseFloat(this.path.substring(start, this.position));
    }

    private void addPoint(float x, float y) {
        if (this.count == this.points.length) {
            this.points = Arrays.copyOf(this.points, this.count * 2);
        }
        this.points[this.count++] = x;
        this.points[this.count++] = y;
    }

    private void finishOutline() {
        if (this.count > 0) {
            this.outlines.add(Arrays.copyOf(this.points, this.count));
        }
        this.count = 0;
    }

}
