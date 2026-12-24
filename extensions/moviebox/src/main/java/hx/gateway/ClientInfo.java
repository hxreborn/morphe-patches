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
package hx.gateway;

import java.util.UUID;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import hx.platform.InstalledApp;
import hx.util.Logs;
import org.json.JSONException;
import org.json.JSONObject;

final class ClientInfo {

    private static final String TV_PACKAGE = "com.community.mbox.tv";

    private static final int TV_VERSION_CODE = 50040023;

    private ClientInfo() {
    }

    static String forInstalledApp() {
        try {
            return create(InstalledApp.context());
        } catch (ReflectiveOperationException | PackageManager.NameNotFoundException ex) {
            Log.w(Logs.TAG, "client info has no package identity", ex);
            return withoutPackageIdentity();
        }
    }

    static String forTvApp() {
        return withPackage(identity(), TV_PACKAGE, TV_VERSION_CODE);
    }

    @SuppressWarnings("deprecation")
    static String create(Context application) throws PackageManager.NameNotFoundException {
        return withPackage(identity(), application.getPackageName(),
                application.getPackageManager().getPackageInfo(application.getPackageName(), 0).versionCode);
    }

    private static String withPackage(JSONObject info, String packageName, int versionCode) {
        try {
            return info.put("package_name", packageName).put("version_code", versionCode).toString();
        } catch (JSONException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static String withoutPackageIdentity() {
        return identity().toString();
    }

    private static JSONObject identity() {
        try {
            return new JSONObject().put("device_id", UUID.randomUUID().toString().replace("-", ""))
                .put("os_version", Build.VERSION.RELEASE)
                .put("gaid", UUID.randomUUID().toString());
        } catch (JSONException ex) {
            throw new IllegalStateException(ex);
        }
    }

}
