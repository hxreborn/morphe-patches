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
package app.hxreborn.extension.protonvpn.wifi;

import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Handler;
import android.os.Looper;

final class WifiCallback extends ConnectivityManager.NetworkCallback {

    private static final long SETTLE_MS = 1_000L;

    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private final Runnable onChange;

    WifiCallback(Runnable onChange) {
        this.onChange = onChange;
    }

    @Override
    public void onAvailable(Network network) {
        reportChange();
    }

    @Override
    public void onLost(Network network) {
        reportChange();
    }

    private void reportChange() {
        this.mainThread.removeCallbacks(this.onChange);
        this.mainThread.postDelayed(this.onChange, SETTLE_MS);
    }

}
