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

import android.app.Activity;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.util.Log;
import android.widget.Toast;

import app.hxreborn.extension.localsend.PatchSettings;

@SuppressWarnings("unused")
public final class FilePicking {

    private FilePicking() {
    }

    public static void takePersistableUriPermission(ContentResolver resolver, Uri uri, int flags) {
        try {
            resolver.takePersistableUriPermission(uri, flags);
        } catch (SecurityException | IllegalArgumentException ex) {
            Log.w(PatchSettings.LOG_TAG, "The picker refused a persistable grant, using the one-time grant", ex);
        }
    }

    public static void startPicker(Activity activity, Intent intent, int requestCode) {
        try {
            activity.startActivityForResult(intent, requestCode);
        } catch (ActivityNotFoundException ex) {
            Log.w(PatchSettings.LOG_TAG, "No app can handle the picker request", ex);
            Toast.makeText(activity, new PickerStrings(activity).missingPicker(), Toast.LENGTH_LONG).show();
            reportCanceled(activity, requestCode);
        }
    }

    public static Cursor queryDocument(ContentResolver resolver, Uri uri, String[] projection, String selection,
            String[] selectionArgs, String sortOrder) {
        Cursor original = query(resolver, uri, projection, selection, selectionArgs, sortOrder);
        if (original != null && hasProjectionColumns(original, projection)) {
            return original;
        }
        try {
            return rebuild(original, new DocumentFallback(resolver, uri), projection);
        } finally {
            if (original != null) {
                original.close();
            }
        }
    }

    private static void reportCanceled(Activity activity, int requestCode) {
        try {
            activity
                .createPendingResult(requestCode, new Intent(),
                        PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE)
                .send(Activity.RESULT_CANCELED);
        } catch (PendingIntent.CanceledException ex) {
            Log.w(PatchSettings.LOG_TAG, "Could not report the missing picker to the app", ex);
        }
    }

    private static Cursor query(ContentResolver resolver, Uri uri, String[] projection, String selection,
            String[] selectionArgs, String sortOrder) {
        try {
            return resolver.query(uri, projection, selection, selectionArgs, sortOrder);
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "The document query failed, reading the file another way", ex);
            return null;
        }
    }

    private static boolean hasProjectionColumns(Cursor cursor, String[] projection) {
        if (cursor.getColumnCount() < projection.length) {
            return false;
        }
        for (int index = 0; index < projection.length; index++) {
            if (!projection[index].equals(cursor.getColumnName(index))) {
                return false;
            }
        }
        return true;
    }

    private static Cursor rebuild(Cursor original, DocumentFallback fallback, String[] projection) {
        boolean hasRow = original != null && original.moveToFirst();
        Object[] row = new Object[projection.length];
        for (int index = 0; index < projection.length; index++) {
            row[index] = column(hasRow ? original : null, fallback, projection[index]);
        }
        MatrixCursor rebuilt = new MatrixCursor(projection, 1);
        rebuilt.addRow(row);
        return rebuilt;
    }

    private static Object column(Cursor original, DocumentFallback fallback, String name) {
        Object provided = provided(original, name);
        if (provided != null) {
            return provided;
        }
        switch (name) {
            case DocumentsContract.Document.COLUMN_MIME_TYPE:
                return fallback.mimeType();
            case DocumentsContract.Document.COLUMN_DISPLAY_NAME:
                return fallback.name();
            case DocumentsContract.Document.COLUMN_SIZE:
                return fallback.size();
            default:
                return null;
        }
    }

    private static Object provided(Cursor original, String name) {
        if (original == null) {
            return null;
        }
        int index = original.getColumnIndex(name);
        if (index < 0 || original.isNull(index)) {
            return null;
        }
        if (original.getType(index) == Cursor.FIELD_TYPE_INTEGER) {
            return original.getLong(index);
        }
        return original.getString(index);
    }

}
