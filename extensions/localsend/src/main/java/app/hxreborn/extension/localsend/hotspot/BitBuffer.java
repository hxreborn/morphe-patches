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
package app.hxreborn.extension.localsend.hotspot;

import java.util.Arrays;

final class BitBuffer {

    private byte[] bytes = new byte[32];

    private int length;

    void append(int value, int count) {
        for (int bit = count - 1; bit >= 0; bit--) {
            if (this.length / 8 == this.bytes.length) {
                this.bytes = Arrays.copyOf(this.bytes, this.bytes.length * 2);
            }
            this.bytes[this.length / 8] |= (byte) (((value >>> bit) & 1) << (7 - this.length % 8));
            this.length++;
        }
    }

    int length() {
        return this.length;
    }

    byte[] toBytes() {
        return Arrays.copyOf(this.bytes, (this.length + 7) / 8);
    }

}
