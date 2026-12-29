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
package app.hxreborn.extension.protonvpn.disconnect;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@Implements(DisconnectWarning.class)
public final class PatchedWarning {

    static final String CONNECTED = "connected";

    static final String CONNECTING = "connecting";

    static final String DISABLED = "disabled";

    static final String ERROR = "error";

    static final String LOGOUT = "log out";

    private PatchedWarning() {

    }

    @Implementation
    protected static boolean isConnected(Object state) {
        return CONNECTED.equals(state);
    }

    @Implementation
    protected static boolean isDisabled(Object state) {
        return DISABLED.equals(state);
    }

    @Implementation
    protected static boolean isError(Object state) {
        return ERROR.equals(state);
    }

    @Implementation
    protected static boolean isLogout(Object trigger) {
        return LOGOUT.equals(trigger);
    }

}
