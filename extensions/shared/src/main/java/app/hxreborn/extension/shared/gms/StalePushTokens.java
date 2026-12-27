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

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.util.Log;

final class StalePushTokens {

    private static final String TAG = "hxMicroG";

    private static final String PREFERENCES = "hxreborn_microg";

    private static final String ISSUING_INSTALL_SUFFIX = ".push_token_install";

    private static final String TOKEN_KEY_MARKER = "|T|";

    private final Context context;

    StalePushTokens(Context context) {
        this.context = context;
    }

    void clearUnlessIssuedByCurrentInstall() {
        long installTime;
        try {
            installTime = this.context.getPackageManager().getPackageInfo(MicroG.packageName(), 0).firstInstallTime;
        } catch (PackageManager.NameNotFoundException ex) {
            Log.i(TAG, MicroG.label() + " is not installed, keeping the push token");
            return;
        }
        SharedPreferences preferences = this.context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
        String key = MicroG.packageName() + ISSUING_INSTALL_SUFFIX;
        if (preferences.getLong(key, 0) == installTime) {
            return;
        }
        if (removeTokens()) {
            preferences.edit().putLong(key, installTime).apply();
        }
    }

    private boolean removeTokens() {
        SharedPreferences store = this.context.getSharedPreferences(MicroG.pushTokenStore(), Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = store.edit();
        for (String key : store.getAll().keySet()) {
            if (key.contains(TOKEN_KEY_MARKER)) {
                Log.i(TAG, "Dropping a push token that this install of " + MicroG.label() + " may not have issued");
                editor.remove(key);
            }
        }
        return editor.commit();
    }

}
