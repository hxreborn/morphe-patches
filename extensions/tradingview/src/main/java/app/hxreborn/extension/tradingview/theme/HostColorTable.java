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
package app.hxreborn.extension.tradingview.theme;

import java.io.File;
import java.io.IOException;

import android.annotation.TargetApi;
import android.app.Application;
import android.content.res.Resources;
import android.content.res.loader.ResourcesLoader;
import android.content.res.loader.ResourcesProvider;
import android.os.Build;
import android.os.ParcelFileDescriptor;

import app.hxreborn.extension.shared.colors.ColorEntries;
import app.hxreborn.extension.shared.colors.ColorResourceTable;

@TargetApi(Build.VERSION_CODES.S)
final class HostColorTable {

    private static final String FILE_NAME = "hx_tradingview_colors.apk";

    private HostColorTable() {
    }

    private static int[] paletteColorIds() {
        return new int[0];
    }

    private static int[] controlColorIds() {
        return new int[0];
    }

    private static int[] containerColorIds() {
        return new int[0];
    }

    static ResourcesLoader createLoader(Application application, HostColorMapper mapper) throws IOException {
        Resources resources = application.getResources();
        File table = new File(application.getCacheDir(), FILE_NAME);
        ColorResourceTable.writeApk(table, application.getPackageName(), resources, recolor(resources, mapper));
        ResourcesLoader loader = new ResourcesLoader();
        try (ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(table, ParcelFileDescriptor.MODE_READ_ONLY)) {
            loader.addProvider(ResourcesProvider.loadFromApk(descriptor));
        }
        return loader;
    }

    private static ColorEntries recolor(Resources resources, HostColorMapper mapper) {
        ColorEntries entries = new ColorEntries();
        for (int id : paletteColorIds()) {
            entries.add(id, resources.getResourceEntryName(id), mapper.recolor(resources.getColor(id, null)));
        }
        for (int id : controlColorIds()) {
            entries.add(id, resources.getResourceEntryName(id), mapper.recolorControl(resources.getColor(id, null)));
        }
        for (int id : containerColorIds()) {
            entries.add(id, resources.getResourceEntryName(id), mapper.recolorContainer(resources.getColor(id, null)));
        }
        return entries;
    }

}
