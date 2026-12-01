/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.pepper.accent;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import android.annotation.TargetApi;
import android.app.Application;
import android.content.res.Resources;
import android.content.res.loader.ResourcesLoader;
import android.content.res.loader.ResourcesProvider;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.util.Log;

import app.hxreborn.extension.pepper.PatchSettings;
import app.hxreborn.extension.shared.colors.ColorEntries;
import app.hxreborn.extension.shared.colors.ColorResourceTable;

@SuppressWarnings("unused")
public final class MaterialYouAccent {

    private static final String PALETTE_APK_PREFIX = "hx_pepper_accent_v1_";

    private static final int PALETTE_ROW_SIZE = 3;

    private MaterialYouAccent() {
    }

    public static void initialize(Application application) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && PatchSettings.materialYou(application)) {
            applyPalette(application);
        }
    }

    private static int[] paletteEntries() {
        return new int[0];
    }

    @TargetApi(Build.VERSION_CODES.S)
    private static void applyPalette(Application application) {
        try {
            ResourcesLoader loader = loadPalette(application);
            application.getResources().addLoaders(loader);
            application.registerActivityLifecycleCallbacks(new AccentActivities(loader));
        } catch (IOException | RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cannot load Material You colors", ex);
        }
    }

    @TargetApi(Build.VERSION_CODES.S)
    private static ResourcesLoader loadPalette(Application application) throws IOException {
        int[] entries = paletteEntries();
        String key = Integer.toHexString(Arrays.hashCode(entries));
        File palette = new File(application.getCacheDir(), PALETTE_APK_PREFIX + key + ".apk");
        if (palette.isFile()) {
            try {
                return load(palette);
            } catch (IOException | IllegalArgumentException ex) {
                Log.w(PatchSettings.LOG_TAG, "Regenerating the Material You color table", ex);
            }
        }
        Resources resources = application.getResources();
        ColorEntries day = new ColorEntries();
        int[] night = new int[entries.length / PALETTE_ROW_SIZE];
        for (int index = 0; index < night.length; index++) {
            int offset = index * PALETTE_ROW_SIZE;
            int id = entries[offset];
            day.add(id, resources.getResourceEntryName(id), toneResource(entries[offset + 1]));
            night[index] = toneResource(entries[offset + 2]);
        }
        ColorResourceTable.writeColorReferencesApk(palette, application.getPackageName(), resources, day, night);
        return load(palette);
    }

    @TargetApi(Build.VERSION_CODES.S)
    private static ResourcesLoader load(File palette) throws IOException {
        ResourcesLoader loader = new ResourcesLoader();
        try (ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(palette,
                ParcelFileDescriptor.MODE_READ_ONLY)) {
            loader.addProvider(ResourcesProvider.loadFromApk(descriptor));
        }
        return loader;
    }

    @TargetApi(Build.VERSION_CODES.S)
    private static int toneResource(int tone) {
        return switch (tone) {
            case 50 -> android.R.color.system_accent1_50;
            case 100 -> android.R.color.system_accent1_100;
            case 200 -> android.R.color.system_accent1_200;
            case 300 -> android.R.color.system_accent1_300;
            case 400 -> android.R.color.system_accent1_400;
            case 500 -> android.R.color.system_accent1_500;
            case 600 -> android.R.color.system_accent1_600;
            case 700 -> android.R.color.system_accent1_700;
            case 800 -> android.R.color.system_accent1_800;
            case 900 -> android.R.color.system_accent1_900;
            case 1000 -> android.R.color.system_accent1_1000;
            default -> throw new IllegalArgumentException("Unknown accent tone " + tone);
        };
    }

}
