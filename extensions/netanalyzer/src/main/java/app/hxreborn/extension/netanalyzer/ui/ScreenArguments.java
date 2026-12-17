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
package app.hxreborn.extension.netanalyzer.ui;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ScreenArguments {

    private static final int LIMIT = 16;

    private static final Map<Integer, Object> ENTRIES = new LinkedHashMap<>() {

        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, Object> eldest) {
            return size() > LIMIT;
        }

    };

    private static int next;

    private ScreenArguments() {
    }

    public static synchronized int put(Object value) {
        next++;
        ENTRIES.put(next, value);
        return next;
    }

    static synchronized Object get(int key) {
        return ENTRIES.get(key);
    }

}
