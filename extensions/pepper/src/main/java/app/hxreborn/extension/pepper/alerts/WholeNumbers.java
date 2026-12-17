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
package app.hxreborn.extension.pepper.alerts;

final class WholeNumbers {

    private static final int MAX_DIGITS = 9;

    private WholeNumbers() {
    }

    static Integer parse(String text, int min, int max) {
        String digits = text.trim();
        if (digits.isEmpty() || digits.length() > MAX_DIGITS) {
            return null;
        }
        for (int index = 0; index < digits.length(); index++) {
            if (digits.charAt(index) < '0' || digits.charAt(index) > '9') {
                return null;
            }
        }
        int value = Integer.parseInt(digits);
        return (value >= min && value <= max) ? Integer.valueOf(value) : null;
    }

}
