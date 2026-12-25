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
package hx.platform;

import java.io.FileNotFoundException;
import java.io.IOException;

import android.content.Context;
import android.util.Log;
import hx.util.Logs;

public final class AssetMarker {

    public static final String PREMIUM = "hx_unlock_premium";

    public static final String SPOOFED_IDLE_DATA = "hx_spoof_idle_data";

    public static final String HIDDEN_HOME_ITEMS = "hx_hidden_home_items";

    private AssetMarker() {
    }

    public static boolean exists(String asset) {
        try {
            Context context = InstalledApp.context();
            if (context == null) {
                Log.e(Logs.TAG, "no application context, " + asset + " not read");
                return false;
            }
            context.getAssets().open(asset).close();
            return true;
        } catch (FileNotFoundException ex) {
            return false;
        } catch (IOException | ReflectiveOperationException ex) {
            Log.e(Logs.TAG, "cannot read " + asset, ex);
            return false;
        }
    }

}
