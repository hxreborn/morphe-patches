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
package app.hxreborn.extension.deepseek.paste;

final class InputLimit {

    private static final int UNKNOWN = -1;

    private volatile int characters = UNKNOWN;

    void record(Integer limit) {
        int value = (limit != null) ? limit : Integer.MAX_VALUE;
        synchronized (this) {
            this.characters = (this.characters == UNKNOWN) ? value : Math.min(this.characters, value);
        }
    }

    boolean allows(int length) {
        int limit = this.characters;
        return limit != UNKNOWN && length <= limit;
    }

}
