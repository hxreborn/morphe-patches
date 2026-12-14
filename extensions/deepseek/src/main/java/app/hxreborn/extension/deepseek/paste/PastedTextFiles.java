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
package app.hxreborn.extension.deepseek.paste;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import android.content.Context;
import android.net.Uri;

final class PastedTextFiles {

    static final int MIN_CHARACTERS = 10000;

    static final long MAX_AGE_MS = 24L * 60 * 60 * 1000;

    private static final String CACHE_DIRECTORY = "images";

    private static final String PROVIDER_PATH = "tmp_images";

    private static final String PROVIDER_AUTHORITY_SUFFIX = ".provider";

    private static final String NAME_PREFIX = "pasted-text-";

    private static final String NAME_SUFFIX = ".txt";

    private static final String NAME_TIMESTAMP = "yyyyMMdd-HHmmss-SSS";

    private PastedTextFiles() {
    }

    static boolean isLong(int length) {
        return length >= MIN_CHARACTERS;
    }

    static String name(long millis) {
        return NAME_PREFIX + new SimpleDateFormat(NAME_TIMESTAMP, Locale.ROOT).format(new Date(millis)) + NAME_SUFFIX;
    }

    static boolean isOwn(String fileName) {
        return fileName.startsWith(NAME_PREFIX) && fileName.endsWith(NAME_SUFFIX);
    }

    static boolean isExpired(long lastModified, long now) {
        return now - lastModified > MAX_AGE_MS;
    }

    static File directory(Context context) {
        return new File(context.getCacheDir(), CACHE_DIRECTORY);
    }

    static Uri uri(Context context, String fileName) {
        return new Uri.Builder().scheme("content")
                .authority(context.getPackageName() + PROVIDER_AUTHORITY_SUFFIX).appendPath(PROVIDER_PATH)
                .appendPath(fileName).build();
    }

    static File write(File directory, CharSequence text, long now) throws IOException {
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Cannot create the pasted text directory");
        }
        pruneExpired(directory, now);
        File file = new File(directory, name(now));
        try (OutputStream out = new FileOutputStream(file)) {
            out.write(text.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            file.delete();
            throw ex;
        }
        return file;
    }

    static void pruneExpired(File directory, long now) {
        File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (isOwn(file.getName()) && isExpired(file.lastModified(), now)) {
                file.delete();
            }
        }
    }

}
