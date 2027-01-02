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
package hx.debuginfo;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import android.content.Context;
import android.util.Log;
import hx.platform.LayoutWatcher;
import hx.util.Logs;

@SuppressWarnings("unused")
public final class DebugInfo {

    private static volatile DebugInfoConfig installed;

    private DebugInfo() {
    }

    public static void installIfEnabled(Context context) {
        DebugInfoConfig config;
        try (InputStream asset = context.getAssets().open(DebugInfoConfig.ASSET)) {
            config = DebugInfoConfig.parse(asset);
        } catch (FileNotFoundException ex) {
            return;
        } catch (IOException ex) {
            Log.e(Logs.TAG, "cannot read " + DebugInfoConfig.ASSET, ex);
            return;
        }
        installed = config;
        LayoutWatcher.register(context, (activity) -> new PlayerButton(activity, config)::place);
        Log.i(Logs.TAG, "debug info activity callbacks registered");
    }

    public static boolean isInstalled() {
        return installed != null;
    }

    static String patchesVersion() {
        DebugInfoConfig config = installed;
        return (config != null) ? config.patchesVersion : "unknown";
    }

}
