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
package app.hxreborn.extension.iiec.signature;

import java.util.Arrays;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;

@SuppressWarnings("unused")
public final class RepositoryPluginAccess {

    private static final String TITLE = "Allow access to the repository plugin";

    private static final String MESSAGE = "Patched Pydroid has a different signature from the repository plugin, "
            + "so Android hides the plugin's library files from it. Allow Pydroid in Install unknown apps to read "
            + "them. Pydroid restarts once you allow it. Then tap Install again.";

    private static final String OPEN_SETTINGS = "Open settings";

    private static final String LOG_TAG = "hxIiec";

    private RepositoryPluginAccess() {
    }

    public static boolean requestAccess(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R || !declaresInstallPermission(activity)
                || activity.getPackageManager().canRequestPackageInstalls()) {
            return false;
        }
        new AlertDialog.Builder(activity).setTitle(TITLE)
            .setMessage(MESSAGE)
            .setPositiveButton(OPEN_SETTINGS, (dialog, which) -> openSettings(activity))
            .setNegativeButton(android.R.string.cancel, null)
            .show();
        return true;
    }

    private static boolean declaresInstallPermission(Activity activity) {
        try {
            String[] requested = activity.getPackageManager()
                .getPackageInfo(activity.getPackageName(), PackageManager.GET_PERMISSIONS).requestedPermissions;
            return requested != null && Arrays.asList(requested).contains(Manifest.permission.REQUEST_INSTALL_PACKAGES);
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(LOG_TAG, "Package info lookup failed for " + activity.getPackageName(), ex);
            return false;
        }
    }

    private static void openSettings(Activity activity) {
        activity.getApplication().registerActivityLifecycleCallbacks(new RestartOnAccessGranted());
        activity.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:" + activity.getPackageName())));
    }

}
