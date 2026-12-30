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
package app.hxreborn.extension.shared.patchesmenu.update;

public final class FakeClock implements CheckClock {

    static final long START_WALL_MS = 1_790_000_000_000L;

    static final long START_ELAPSED_MS = 400_000_000L;

    private long wallMs = START_WALL_MS;

    private long elapsedMs = START_ELAPSED_MS;

    public void advance(long millis) {
        this.wallMs += millis;
        this.elapsedMs += millis;
    }

    void moveWallClock(long millis) {
        this.wallMs += millis;
    }

    @Override
    public long wallMs() {
        return this.wallMs;
    }

    @Override
    public long elapsedMs() {
        return this.elapsedMs;
    }

}
