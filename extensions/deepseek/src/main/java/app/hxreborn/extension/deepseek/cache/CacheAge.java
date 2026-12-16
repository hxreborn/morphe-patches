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
package app.hxreborn.extension.deepseek.cache;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hxreborn.extension.deepseek.PatchSettings;

final class CacheAge {

    static final int OFF = 0;

    static final int DEFAULT_DAYS = 7;

    static final List<Integer> CHOICES = Collections.unmodifiableList(Arrays.asList(OFF, 3, DEFAULT_DAYS, 30));

    private static final long DAY_MS = 24L * 60 * 60 * 1000;

    private CacheAge() {
    }

    static int saved() {
        return normalize(PatchSettings.integer(PatchSettings.CACHE_CLEANUP_DAYS, DEFAULT_DAYS));
    }

    static boolean save(int days) {
        return PatchSettings.setInteger(PatchSettings.CACHE_CLEANUP_DAYS, days);
    }

    static int normalize(int days) {
        return CHOICES.contains(days) ? days : DEFAULT_DAYS;
    }

    static boolean due(long now, long lastCleanup) {
        return lastCleanup > now || now - lastCleanup >= DAY_MS;
    }

    static long cutoff(long now, int days) {
        return now - days * DAY_MS;
    }

    static boolean expired(long lastModified, long cutoff) {
        return lastModified > 0 && lastModified < cutoff;
    }

}
