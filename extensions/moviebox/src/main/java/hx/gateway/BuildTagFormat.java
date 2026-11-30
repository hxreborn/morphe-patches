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
package hx.gateway;

import java.util.Locale;
import java.util.Random;

public enum BuildTagFormat {

    MICROS_WITH_NONCE("oneroom") {
        @Override
        String timestamp(long nowMillis, Random random) {
            return String.format(Locale.ROOT, "%d%06d%d", nowMillis / MILLIS_PER_SECOND,
                    (nowMillis % MILLIS_PER_SECOND) * MICROS_PER_MILLI, random.nextInt(NONCE_BOUND));
        }
    },

    MILLIS("ormbox") {
        @Override
        String timestamp(long nowMillis, Random random) {
            return String.format(Locale.ROOT, "%013d", nowMillis);
        }
    };

    private static final int NONCE_BOUND = 1000;

    private static final long MICROS_PER_MILLI = 1000L;

    private static final long MILLIS_PER_SECOND = 1000L;

    private final String salt;

    BuildTagFormat(String salt) {
        this.salt = salt;
    }

    String salt() {
        return this.salt;
    }

    abstract String timestamp(long nowMillis, Random random);

}
