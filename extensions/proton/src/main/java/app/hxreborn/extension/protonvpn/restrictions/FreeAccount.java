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
package app.hxreborn.extension.protonvpn.restrictions;

@SuppressWarnings("unused")
public final class FreeAccount {

    private static volatile boolean signedIn;

    private FreeAccount() {

    }

    public static void onUserInfoChanged(Object userInfo) {
        Object vpnUser = (userInfo != null) ? ((FreeAccountUserInfo) userInfo).vpnUser() : null;
        signedIn = vpnUser != null && ((FreeAccountVpnUser) vpnUser).isFreeUser();
    }

    public static void onUserInfoInvalidated() {
        signedIn = false;
    }

    public static boolean isSignedIn() {
        return signedIn;
    }

}
