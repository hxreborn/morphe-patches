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
package app.hxreborn.extension.localsend.receive;

final class SessionLength {

    static final long MAXIMUM_MS = 60L * 60L * 1000L;

    private static final long MINUTE_MS = 60L * 1000L;

    private SessionLength() {
    }

    static long initialEnd(long nowMs, int minutes) {
        return nowMs + minutes * MINUTE_MS;
    }

    static long extendedEnd(long endMs, long nowMs, int minutes) {
        return Math.min(endMs + minutes * MINUTE_MS, nowMs + MAXIMUM_MS);
    }

}
