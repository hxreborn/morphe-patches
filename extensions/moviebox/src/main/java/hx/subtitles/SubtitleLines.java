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
package hx.subtitles;

import java.util.List;

final class SubtitleLines {

    private static final float SECOND_MS = 1000f;

    private final List<SubtitleLine> lines;

    SubtitleLines(List<SubtitleLine> lines) {
        this.lines = lines;
    }

    String[] labels() {
        String[] labels = new String[this.lines.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = this.lines.get(i).label();
        }
        return labels;
    }

    int indexAt(long subtitleTimeMs) {
        int index = 0;
        for (int i = 0; i < this.lines.size() && this.lines.get(i).startMs <= subtitleTimeMs; i++) {
            index = i;
        }
        return index;
    }

    long delayFor(int index, long positionMs) {
        return this.lines.get(index).startMs - positionMs;
    }

    static String delayText(long delayMs) {
        return delayMs / SECOND_MS + "s";
    }

}
