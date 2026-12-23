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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.content.Context;
import android.util.Log;
import hx.dash.CdnFile;
import hx.platform.InstalledApp;
import hx.platform.PatchSwitches;
import hx.util.Logs;

public final class DownloadConnections {

    public static final String KEY = "download_connections";

    public static final int DEFAULT = CdnFile.WEBSITE_PARALLEL_READS;

    public static final List<Integer> CHOICES = Collections.unmodifiableList(Arrays.asList(DEFAULT, 16));

    public static final int MIN = 1;

    public static final int MAX = 100;

    private DownloadConnections() {
    }

    public static int read() {
        try {
            return read(InstalledApp.context());
        } catch (ReflectiveOperationException | RuntimeException ex) {
            Log.w(Logs.TAG, "cannot read the download connections, using " + DEFAULT, ex);
            return DEFAULT;
        }
    }

    public static int read(Context context) {
        Object saved = context.getSharedPreferences(PatchSwitches.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getAll()
            .get(KEY);
        return (saved instanceof Integer && isAllowed((Integer) saved)) ? (Integer) saved : DEFAULT;
    }

    public static boolean isAllowed(int connections) {
        return connections >= MIN && connections <= MAX;
    }

}
