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

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import hx.platform.InstalledApp;
import hx.util.Logs;

final class SigningKey {

    static final byte[] VALUE = read();

    private static final String META_DATA_KEY = "gateway_secret_online";

    private SigningKey() {
    }

    private static byte[] read() {
        try {
            Context context = InstalledApp.context();
            Bundle metaData = context.getPackageManager()
                .getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA).metaData;
            String declared = (metaData != null) ? metaData.getString(META_DATA_KEY) : null;
            if (declared != null) {
                return Base64.decode(declared, Base64.DEFAULT);
            }
            Log.w(Logs.TAG, META_DATA_KEY + " missing from the manifest, staying on Edge-Cache");
        } catch (ReflectiveOperationException | PackageManager.NameNotFoundException | IllegalArgumentException ex) {
            Log.w(Logs.TAG, META_DATA_KEY + " unreadable, staying on Edge-Cache", ex);
        }
        return null;
    }

}
