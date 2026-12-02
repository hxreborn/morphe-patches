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

package app.hxreborn.extension.shared.patchesmenu.update;

final class CheckAttempts {

    static final long NEVER_MS = -1L;

    final long checkedWallMs;

    final long attemptElapsedMs;

    final int failures;

    final long blockedUntilWallMs;

    CheckAttempts(long checkedWallMs, long attemptElapsedMs, int failures, long blockedUntilWallMs) {
        this.checkedWallMs = checkedWallMs;
        this.attemptElapsedMs = attemptElapsedMs;
        this.failures = failures;
        this.blockedUntilWallMs = blockedUntilWallMs;
    }

    static CheckAttempts never() {
        return new CheckAttempts(NEVER_MS, NEVER_MS, 0, NEVER_MS);
    }

}
