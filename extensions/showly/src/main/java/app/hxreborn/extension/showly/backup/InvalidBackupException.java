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
package app.hxreborn.extension.showly.backup;

import java.io.IOException;

final class InvalidBackupException extends IOException {

    private static final long serialVersionUID = 1L;

    private final boolean newer;

    private InvalidBackupException(String message, Throwable cause, boolean newer) {
        super(message, cause);
        this.newer = newer;
    }

    static InvalidBackupException damaged(String message) {
        return new InvalidBackupException(message, null, false);
    }

    static InvalidBackupException damaged(String message, Throwable cause) {
        return new InvalidBackupException(message, cause, false);
    }

    static InvalidBackupException newer(String message) {
        return new InvalidBackupException(message, null, true);
    }

    boolean isNewer() {
        return this.newer;
    }

}
