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
package app.hxreborn.extension.protonvpn.reconnect;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@Implements(StuckReconnect.class)
public final class PatchedReconnect {

    static final String CONNECTED = "connected";

    static final String CONNECTING = "connecting";

    static final String DISABLED = "disabled";

    static final String ERROR_PREFIX = "error ";

    private PatchedReconnect() {

    }

    static String error(String type) {
        return ERROR_PREFIX + type;
    }

    @Implementation
    protected static boolean isConnecting(Object state) {
        return CONNECTING.equals(state);
    }

    @Implementation
    protected static String errorType(Object state) {
        final String name = String.valueOf(state);
        return (name.startsWith(ERROR_PREFIX)) ? name.substring(ERROR_PREFIX.length()) : null;
    }

}
