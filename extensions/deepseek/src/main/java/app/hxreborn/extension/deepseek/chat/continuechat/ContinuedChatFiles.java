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
package app.hxreborn.extension.deepseek.chat.continuechat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import android.content.Context;
import android.net.Uri;

final class ContinuedChatFiles {

    private static final String PROVIDER_DIRECTORY = "images";

    private static final String PROVIDER_PATH = "tmp_images";

    private static final String PROVIDER_AUTHORITY_SUFFIX = ".provider";

    private static final String DIRECTORY = "continued-chats";

    private static final int URI_PATH_LENGTH = 3;

    private ContinuedChatFiles() {
    }

    static File directory(Context context) {
        return new File(new File(context.getCacheDir(), PROVIDER_DIRECTORY), DIRECTORY);
    }

    static Uri uri(Context context, String fileName) {
        return new Uri.Builder().scheme("content")
            .authority(context.getPackageName() + PROVIDER_AUTHORITY_SUFFIX)
            .appendPath(PROVIDER_PATH)
            .appendPath(DIRECTORY)
            .appendPath(fileName)
            .build();
    }

    static File write(Context context, String fileName, String text) throws IOException {
        File directory = directory(context);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Cannot create the continued chat directory");
        }
        File file = new File(directory, fileName);
        try (OutputStream output = new FileOutputStream(file)) {
            output.write(text.getBytes(StandardCharsets.UTF_8));
        } catch (IOException ex) {
            file.delete();
            throw ex;
        }
        return file;
    }

    static void delete(Context context, Uri uri) {
        if (uri == null) {
            return;
        }
        List<String> path = uri.getPathSegments();
        if (path.size() == URI_PATH_LENGTH && uri.equals(uri(context, path.get(URI_PATH_LENGTH - 1)))) {
            new File(directory(context), path.get(URI_PATH_LENGTH - 1)).delete();
        }
    }

    static void deleteAll(Context context) {
        File[] files = directory(context).listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            file.delete();
        }
    }

}
