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
package app.hxreborn.extension.deepseek.localapi.openai;

import java.util.List;

final class StopTextCutter {

    private static final int NOT_FOUND = -1;

    private final List<String> stopTexts;

    private final HeldText held = new HeldText();

    private boolean matched;

    StopTextCutter(List<String> stopTexts) {
        this.stopTexts = stopTexts;
    }

    String append(String delta) {
        if (this.matched) {
            return "";
        }
        this.held.append(delta);
        int start = firstMatch();
        this.matched = start != NOT_FOUND;
        return this.held.release(this.matched ? start : possibleStart());
    }

    String finish() {
        return this.matched ? "" : this.held.release(this.held.length());
    }

    boolean hasMatched() {
        return this.matched;
    }

    private int firstMatch() {
        int firstStart = NOT_FOUND;
        int firstEnd = Integer.MAX_VALUE;
        for (String stopText : this.stopTexts) {
            int start = this.held.indexOf(stopText);
            int end = start + stopText.length();
            if (start != NOT_FOUND && (end < firstEnd || (end == firstEnd && start < firstStart))) {
                firstStart = start;
                firstEnd = end;
            }
        }
        return firstStart;
    }

    private int possibleStart() {
        int first = this.held.length();
        for (String stopText : this.stopTexts) {
            first = Math.min(first, this.held.possibleStartOf(stopText));
        }
        return first;
    }

}
