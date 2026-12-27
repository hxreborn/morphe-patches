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
package app.hxreborn.extension.deepseek.localapi.host;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;

final class AppHost implements HostAccess {

    private static final String MODEL_SETTINGS = "kv_remote_settings_model_configs_v1";

    private final Application application;

    private final NetworkReadiness readiness;

    AppHost(Application application, NetworkReadiness readiness) {
        this.application = application;
        this.readiness = readiness;
    }

    @Override
    public String modelSettings() {
        return HostCalls.settings().getString(MODEL_SETTINGS, null);
    }

    @Override
    public HostSession session() {
        Object session = HostCalls.signedInSession(this.application);
        return (session != null) ? new AppSession(session) : null;
    }

    @Override
    public boolean mayUseNetwork() {
        return this.readiness.mayUseNetwork();
    }

    @Override
    @SuppressLint("MissingPermission")
    public boolean hasNetwork() {
        ConnectivityManager connectivity = (ConnectivityManager) this.application
            .getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkCapabilities active = connectivity.getNetworkCapabilities(connectivity.getActiveNetwork());
        return active != null && active.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    @Override
    public int httpStatusOf(Throwable error) {
        for (Throwable cause : Causes.of(error)) {
            Object response = HostCalls.refusedResponse(cause);
            if (response != null) {
                return HostCalls.status(response);
            }
        }
        return NO_STATUS;
    }

}
