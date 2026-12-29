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
package app.hxreborn.extension.ilovepdf.gallery;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Log;
import android.webkit.MimeTypeMap;

final class PictureCache {

    private static final String DIRECTORY = "hx_gallery_pictures";

    private static final String UNNAMED = "picture";

    private static final int BUFFER_SIZE = 64 * 1024;

    private final File root;

    private final ContentResolver resolver;

    PictureCache(Context context) {
        this.root = new File(context.getCacheDir(), DIRECTORY);
        this.resolver = context.getContentResolver();
    }

    File copy(Uri picture) throws IOException {
        File directory = new File(this.root, UUID.randomUUID().toString());
        if (!directory.mkdirs()) {
            throw new IOException("Cannot create a directory for the picked picture");
        }
        File copy = new File(directory, fileName(picture));
        try (InputStream input = this.resolver.openInputStream(picture);
                OutputStream output = new FileOutputStream(copy)) {
            if (input == null) {
                throw new IOException("The picked picture has no content");
            }
            byte[] buffer = new byte[BUFFER_SIZE];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
        } catch (IOException | RuntimeException ex) {
            delete(directory);
            throw ex;
        }
        return copy;
    }

    void clear() {
        delete(this.root);
    }

    private String fileName(Uri picture) {
        String displayName = displayName(picture);
        String name = (displayName != null) ? new File(displayName).getName() : "";
        if (name.isEmpty() || name.equals("..")) {
            name = UNNAMED;
        }
        if (name.lastIndexOf('.') > 0) {
            return name;
        }
        String extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(this.resolver.getType(picture));
        return (extension != null) ? name + "." + extension : name;
    }

    private String displayName(Uri picture) {
        String[] columns = { OpenableColumns.DISPLAY_NAME };
        try (Cursor cursor = this.resolver.query(picture, columns, null, null, null)) {
            return (cursor != null && cursor.moveToFirst()) ? cursor.getString(0) : null;
        }
    }

    private static void delete(File file) {
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                delete(child);
            }
        }
        if (file.exists() && !file.delete()) {
            Log.w(GalleryButton.LOG_TAG, "Cannot delete a copied picture");
        }
    }

}
