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
package app.hxreborn.extension.shared.patchesmenu;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Toast;

public final class MenuRestart {

    private MenuRestart() {
    }

    public static void restart(Activity activity, SharedPreferences preferences) {
        restart(activity, preferences, null);
    }

    public static void restart(Activity activity, SharedPreferences preferences, String logTag) {
        Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (launch == null) {
            if (logTag != null) {
                Log.w(logTag, "Launch intent lookup failed for " + activity.getPackageName());
            }
            return;
        }
        if (preferences != null && !preferences.edit().commit()) {
            Toast
                .makeText(activity,
                        MenuStrings.text(activity, "hx_menu_save_failed", "Couldn't save settings. Try again."),
                        Toast.LENGTH_SHORT)
                .show();
            return;
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(launch);
        activity.finishAffinity();
        Runtime.getRuntime().exit(0);
    }

}
