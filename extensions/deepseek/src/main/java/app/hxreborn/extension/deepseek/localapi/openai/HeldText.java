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

final class HeldText {

    private final StringBuilder text = new StringBuilder();

    void append(String delta) {
        this.text.append(delta);
    }

    int length() {
        return this.text.length();
    }

    int indexOf(String marker) {
        return this.text.indexOf(marker);
    }

    int possibleStartOf(String marker) {
        int length = this.text.length();
        for (int index = Math.max(0, length - marker.length() + 1); index < length; index++) {
            if (marker.startsWith(this.text.substring(index))) {
                return index;
            }
        }
        return length;
    }

    String release(int end) {
        String released = this.text.substring(0, end);
        this.text.delete(0, end);
        return released;
    }

    @Override
    public String toString() {
        return this.text.toString();
    }

}
