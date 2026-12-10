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
package app.hxreborn.extension.localsend.picker;

import java.io.IOException;

import android.content.ContentResolver;
import android.content.res.AssetFileDescriptor;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.util.Log;

import app.hxreborn.extension.localsend.PatchSettings;

final class DocumentFallback {

    private static final String DEFAULT_MIME_TYPE = "application/octet-stream";

    private final ContentResolver resolver;

    private final Uri uri;

    private String name;

    private long size = -1;

    private boolean openableColumnsRead;

    DocumentFallback(ContentResolver resolver, Uri uri) {
        this.resolver = resolver;
        this.uri = uri;
    }

    static String nameFromSegment(String segment, String uri) {
        if (segment == null || segment.isEmpty()) {
            return uri;
        }
        return segment.substring(segment.lastIndexOf('/') + 1);
    }

    String mimeType() {
        String type = this.resolver.getType(this.uri);
        return (type != null) ? type : DEFAULT_MIME_TYPE;
    }

    String name() {
        readOpenableColumns();
        if (this.name == null) {
            this.name = nameFromSegment(this.uri.getLastPathSegment(), this.uri.toString());
        }
        return this.name;
    }

    long size() {
        readOpenableColumns();
        if (this.size < 0) {
            this.size = measure();
        }
        return this.size;
    }

    private void readOpenableColumns() {
        if (this.openableColumnsRead) {
            return;
        }
        this.openableColumnsRead = true;
        try (Cursor cursor = this.resolver.query(this.uri,
                new String[] { OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE }, null, null, null)) {
            if (cursor == null || !cursor.moveToFirst()) {
                return;
            }
            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            if (nameIndex >= 0 && !cursor.isNull(nameIndex)) {
                this.name = cursor.getString(nameIndex);
            }
            int sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE);
            if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                this.size = cursor.getLong(sizeIndex);
            }
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "The file name and size could not be read from the provider", ex);
        }
    }

    private long measure() {
        try (AssetFileDescriptor descriptor = this.resolver.openAssetFileDescriptor(this.uri, "r")) {
            return (descriptor != null) ? Math.max(descriptor.getLength(), 0) : 0;
        } catch (IOException | SecurityException ex) {
            Log.w(PatchSettings.LOG_TAG, "The file size could not be measured", ex);
            return 0;
        }
    }

}
