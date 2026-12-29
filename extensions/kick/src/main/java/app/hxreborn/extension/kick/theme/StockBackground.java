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
package app.hxreborn.extension.kick.theme;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;

import android.content.Context;
import android.util.Log;

import app.hxreborn.extension.kick.PatchSettings;

@SuppressWarnings("unused")
public final class StockBackground {

    private static final String BUNDLE_ASSET = "index.android.bundle";

    private static final String BUNDLE_COPY = "hx_stock_background.bundle";

    private static final byte[] STOCK_COLOR = "#090A0B".getBytes(StandardCharsets.US_ASCII);

    private static final int BUFFER_BYTES = 1 << 16;

    private StockBackground() {
    }

    public static String prepareBundle(Context context) {
        if (context == null) {
            return null;
        }
        File copy = new File(context.getCodeCacheDir(), BUNDLE_COPY);
        if (PatchSettings.isEnabled(context, PatchSettings.AMOLED_THEME)) {
            if (copy.isFile() && !copy.delete()) {
                Log.w(PatchSettings.LOG_TAG, "Cannot delete " + copy.getName());
            }
            return null;
        }
        try {
            if (copy.lastModified() < new File(context.getPackageCodePath()).lastModified() || !copy.isFile()) {
                writeCopy(context, copy);
            }
            return copy.getPath();
        } catch (IOException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cannot write " + copy.getName(), ex);
            return null;
        }
    }

    private static void writeCopy(Context context, File copy) throws IOException {
        File partial = new File(copy.getPath() + ".tmp");
        try (InputStream input = openBundle(context); OutputStream output = new FileOutputStream(partial)) {
            byte[] buffer = new byte[BUFFER_BYTES];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
        }
        try (RandomAccessFile bundle = new RandomAccessFile(partial, "rw")) {
            for (int offset : colorOffsets()) {
                bundle.seek(offset);
                bundle.write(STOCK_COLOR);
            }
        }
        if (!partial.renameTo(copy)) {
            throw new IOException("Cannot rename " + partial.getName());
        }
    }

    private static InputStream openBundle(Context context) throws IOException {
        return context.getAssets().open(BUNDLE_ASSET);
    }

    static int[] colorOffsets() {
        return new int[0];
    }

}
