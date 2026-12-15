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
package app.hxreborn.extension.hiddensettings.theme;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import android.content.Context;
import android.util.Log;

import app.hxreborn.extension.hiddensettings.PatchSettings;

@SuppressWarnings("unused")
public final class AmoledLibrary {

    private static final String LIBRARY_ENTRY = "lib/arm64-v8a/libapp.so";

    private static final String LIBRARY_ARGUMENT = "--aot-shared-library-name=";

    private static final String BACKGROUND_EDITS_ASSET = "hx_hiddensettings/amoled_background";

    private static final String LIBRARY_PREFIX = "hx_hiddensettings_amoled_";

    private static final String LIBRARY_SUFFIX = ".so";

    private static final int COPY_BUFFER_BYTES = 65536;

    private AmoledLibrary() {
    }

    public static String[] prepare(Context context, String[] arguments) {
        if (!PatchSettings.amoledTheme(context)) {
            removeLibraries(context.getCodeCacheDir());
            return arguments;
        }
        try {
            return replaceLibraryArgument(arguments,
                    prepareLibrary(context, PatchSettings.amoledSurfaces(context)).getAbsolutePath());
        } catch (IOException ex) {
            Log.e(PatchSettings.LOG_TAG, "AMOLED theme library could not be prepared", ex);
            return arguments;
        }
    }

    static String[] replaceLibraryArgument(String[] arguments, String path) throws IOException {
        String[] result = arguments.clone();
        boolean replaced = false;
        for (int index = 0; index < result.length; index++) {
            if (result[index].startsWith(LIBRARY_ARGUMENT)) {
                result[index] = LIBRARY_ARGUMENT + path;
                replaced = true;
            }
        }
        if (!replaced) {
            throw new IOException("Flutter library argument is missing");
        }
        return result;
    }

    private static File prepareLibrary(Context context, AmoledSurfaces surfaces) throws IOException {
        File apk = new File(context.getApplicationInfo().sourceDir);
        File directory = context.getCodeCacheDir();
        File published = new File(directory,
                LIBRARY_PREFIX + surfaces.key() + "_" + apk.lastModified() + LIBRARY_SUFFIX);
        if (published.isFile()) {
            return published;
        }
        removeLibraries(directory);
        File output = File.createTempFile(LIBRARY_PREFIX, null, directory);
        try {
            copyLibrary(apk, output);
            try (RandomAccessFile library = new RandomAccessFile(output, "rw")) {
                applyEdits(context, BACKGROUND_EDITS_ASSET, library);
                if (surfaces.editsAsset() != null) {
                    applyEdits(context, surfaces.editsAsset(), library);
                }
            }
            if (!output.setReadOnly() || !output.renameTo(published)) {
                throw new IOException("AMOLED theme library could not be published");
            }
            return published;
        } finally {
            if (output.exists() && !output.delete()) {
                Log.w(PatchSettings.LOG_TAG, "Temporary AMOLED theme library could not be removed");
            }
        }
    }

    private static void applyEdits(Context context, String asset, RandomAccessFile library) throws IOException {
        try (InputStream edits = context.getAssets().open(asset)) {
            LibraryEdits.apply(edits, library);
        }
    }

    private static void copyLibrary(File apk, File output) throws IOException {
        try (ZipFile archive = new ZipFile(apk)) {
            ZipEntry entry = archive.getEntry(LIBRARY_ENTRY);
            if (entry == null) {
                throw new IOException("Flutter library is missing from the APK");
            }
            try (InputStream input = archive.getInputStream(entry);
                    FileOutputStream file = new FileOutputStream(output)) {
                byte[] buffer = new byte[COPY_BUFFER_BYTES];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    file.write(buffer, 0, count);
                }
            }
        }
    }

    private static void removeLibraries(File directory) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.getName().startsWith(LIBRARY_PREFIX) && !file.delete()) {
                Log.w(PatchSettings.LOG_TAG, "Unused AMOLED theme library could not be removed");
            }
        }
    }

}
