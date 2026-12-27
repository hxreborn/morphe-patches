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
package app.hxreborn.extension.duolingo.theme;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import android.annotation.TargetApi;
import android.app.Application;
import android.content.res.loader.ResourcesLoader;
import android.content.res.loader.ResourcesProvider;
import android.os.Build;
import android.os.FileUtils;
import android.os.ParcelFileDescriptor;
import android.system.ErrnoException;
import android.system.Os;
import android.util.Log;

import app.hxreborn.extension.duolingo.PatchSettings;

@TargetApi(Build.VERSION_CODES.R)
final class StockNightColors {

    private static final String TABLE_ASSET = "hx_duolingo_stock_night.arsc";

    private StockNightColors() {
    }

    static boolean addTo(Application application) {
        try {
            ResourcesLoader loader = new ResourcesLoader();
            loader.addProvider(loadTable(application));
            application.getResources().addLoaders(loader);
            return true;
        } catch (IOException | ErrnoException | IllegalArgumentException ex) {
            Log.e(PatchSettings.LOG_TAG, "Cannot load the stock dark theme colors", ex);
            return false;
        }
    }

    private static ResourcesProvider loadTable(Application application) throws IOException, ErrnoException {
        try (InputStream table = application.getAssets().open(TABLE_ASSET)) {
            FileDescriptor memoryFile = Os.memfd_create(TABLE_ASSET, 0);
            try (ParcelFileDescriptor descriptor = ParcelFileDescriptor.dup(memoryFile)) {
                FileUtils.copy(table, new FileOutputStream(memoryFile));
                return ResourcesProvider.loadFromTable(descriptor, null);
            } finally {
                Os.close(memoryFile);
            }
        }
    }

}
