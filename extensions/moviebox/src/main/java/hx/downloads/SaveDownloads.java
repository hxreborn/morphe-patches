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
package hx.downloads;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

import android.content.Context;
import android.util.Log;
import hx.platform.LayoutWatcher;
import hx.platform.PatchSwitches;
import hx.util.Logs;

public final class SaveDownloads {

    static final String LABEL = "Save to phone";

    private SaveDownloads() {
    }

    public static void installIfEnabled(Context context) {
        SaveDownloadsConfig config;
        try (InputStream asset = context.getAssets().open(SaveDownloadsConfig.ASSET)) {
            config = SaveDownloadsConfig.parse(asset);
        } catch (FileNotFoundException ex) {
            return;
        } catch (IOException ex) {
            Log.e(Logs.TAG, "cannot read " + SaveDownloadsConfig.ASSET, ex);
            return;
        }
        if (!PatchSwitches.isEnabled(context, PatchSwitches.SAVE_DOWNLOADS)) {
            Log.i(Logs.TAG, "save downloads switched off");
            return;
        }
        DefaultDownloadKey defaultKey = new DefaultDownloadKey(config.defaultKey());
        LayoutWatcher.register(context, (activity) -> new HeaderButton(activity, config,
                (screen) -> new DownloadsSheet(screen, defaultKey).show())::place);
        Log.i(Logs.TAG, "save downloads activity callbacks registered");
    }

}
