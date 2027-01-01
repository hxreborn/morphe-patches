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
package app.hxreborn.extension.kick.download;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;

import android.content.ContentValues;
import android.content.Context;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

@SuppressWarnings("deprecation")
final class MovieFile {

    private static final int MAX_TITLE_LENGTH = 80;

    private final Context context;

    private final File path;

    private final Uri item;

    MovieFile(Context context, String title, boolean isMp4) throws IOException {
        this.context = context;
        String name = title.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").trim();
        name = name.substring(0, Math.min(name.length(), MAX_TITLE_LENGTH)) + (isMp4 ? ".mp4" : ".ts");
        this.path = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), name);
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, isMp4 ? "video/mp4" : "video/mp2ts");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_MOVIES);
            values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        } else {
            values.put(MediaStore.MediaColumns.DATA, this.path.getPath());
        }
        this.item = context.getContentResolver().insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values);
        if (this.item == null) {
            throw new IOException("MediaStore did not create the video file");
        }
    }

    OutputStream open() throws IOException {
        OutputStream output = this.context.getContentResolver().openOutputStream(this.item);
        if (output == null) {
            throw new IOException("MediaStore did not open the video file");
        }
        return output;
    }

    void publish() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            this.context.getContentResolver().update(this.item, values, null, null);
        } else {
            MediaScannerConnection.scanFile(this.context, new String[] { this.path.getPath() }, null, null);
        }
    }

    void delete() {
        this.context.getContentResolver().delete(this.item, null, null);
    }

}
