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
import android.content.SharedPreferences;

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

    static String sideBySideNotice() {
        return "<side-by-side-notice>";
    }

    static String downloadUrl() {
        return "<download-url>";
    }

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("hxreborn_microg", Context.MODE_PRIVATE);
    }

    public static String signInRequirement() {
        return "Google sign-in needs " + label();
    }

    static String missingNotice(Context context) {
        String notice = "Google features and notifications won't work until you install " + label() + ".";
        return isOnlyOtherInstalled(context) ? notice + " " + sideBySideNotice() : notice;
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
