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
package app.hxreborn.extension.shared.gms;

import android.accounts.AccountManager;
import android.accounts.AuthenticatorDescription;
import android.content.Context;

public final class MicroG {

    private MicroG() {
    }

    public static String accountType() {
        return "<account-type>";
    }

    public static String label() {
        return "<microg-label>";
    }

    static String packageName() {
        return "<microg-package>";
    }

    static String pushTokenStore() {
        return "<push-token-store>";
    }

    static String otherAccountType() {
        return "<other-account-type>";
    }

    static String missingNotice() {
        return "<missing-notice>";
    }

    static String downloadUrl() {
        return "<download-url>";
    }

    public static String signInRequirement() {
        return "Google sign-in needs " + label();
    }

    public static boolean isInstalled(Context context) {
        return hasAuthenticator(context, accountType());
    }

    static boolean isOnlyOtherInstalled(Context context) {
        return !isInstalled(context) && hasAuthenticator(context, otherAccountType());
    }

    private static boolean hasAuthenticator(Context context, String type) {
        for (AuthenticatorDescription authenticator : AccountManager.get(context).getAuthenticatorTypes()) {
            if (type.equals(authenticator.type)) {
                return true;
            }
        }
        return false;
    }

}
