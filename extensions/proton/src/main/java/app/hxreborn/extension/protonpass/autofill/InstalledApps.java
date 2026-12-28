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
package app.hxreborn.extension.protonpass.autofill;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.util.Log;
import androidx.annotation.WorkerThread;

final class InstalledApps {

    private static final String LOG_TAG = "hxProton";

    private final PackageManager packageManager;

    private final String ownPackage;

    InstalledApps(Context context) {
        this.packageManager = context.getPackageManager();
        this.ownPackage = context.getPackageName();
    }

    @WorkerThread
    List<InstalledApp> selectable(Set<String> chosen) {
        final Set<String> packages = launchablePackages();
        packages.removeAll(browserPackages());
        packages.remove(this.ownPackage);
        packages.addAll(chosen);

        final List<InstalledApp> apps = new ArrayList<>();
        for (String packageName : packages) {
            apps.add(read(packageName));
        }
        Collections.sort(apps, (left, right) -> {
            final int chosenFirst = Boolean.compare(chosen.contains(right.packageName),
                    chosen.contains(left.packageName));
            return (chosenFirst != 0) ? chosenFirst : left.label.compareToIgnoreCase(right.label);
        });
        return apps;
    }

    private InstalledApp read(String packageName) {
        try {
            final ApplicationInfo info = this.packageManager.getApplicationInfo(packageName, 0);
            return new InstalledApp(packageName, info.loadLabel(this.packageManager).toString(),
                    info.loadIcon(this.packageManager));
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(LOG_TAG, "Chosen app is no longer installed", ex);
            return new InstalledApp(packageName, packageName, this.packageManager.getDefaultActivityIcon());
        }
    }

    private Set<String> launchablePackages() {
        return packagesFor(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER));
    }

    private Set<String> browserPackages() {
        return packagesFor(new Intent(Intent.ACTION_VIEW, Uri.fromParts("https", "", null))
            .addCategory(Intent.CATEGORY_BROWSABLE));
    }

    @SuppressLint("QueryPermissionsNeeded")
    private Set<String> packagesFor(Intent intent) {
        final Set<String> packages = new HashSet<>();
        for (ResolveInfo info : this.packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)) {
            packages.add(info.activityInfo.packageName);
        }
        return packages;
    }

}
