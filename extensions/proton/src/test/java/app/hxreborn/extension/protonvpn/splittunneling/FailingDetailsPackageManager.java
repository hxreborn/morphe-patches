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
package app.hxreborn.extension.protonvpn.splittunneling;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowApplicationPackageManager;

@Implements(className = "android.app.ApplicationPackageManager", isInAndroidSdk = false)
public class FailingDetailsPackageManager extends ShadowApplicationPackageManager {

    static String failingPackage;

    static String failingSigner;

    @Implementation
    @Override
    protected PackageInfo getPackageInfo(String packageName, int flags) throws PackageManager.NameNotFoundException {
        if (packageName.equals(failingPackage) && (flags & PackageManager.GET_SERVICES) != 0) {
            throw new IllegalStateException("Package details are unavailable");
        }
        if (packageName.equals(failingSigner)
                && (flags & (PackageManager.GET_SIGNING_CERTIFICATES | PackageManager.GET_SIGNATURES)) != 0) {
            throw new IllegalStateException("Package signers are unavailable");
        }
        return super.getPackageInfo(packageName, flags);
    }

}
