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
package app.hxreborn.extension.netanalyzer.export;

import java.io.File;
import java.io.FileNotFoundException;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import app.hxreborn.extension.shared.hostedcomponents.ManifestDeclarations;

@SuppressWarnings("unused")
public final class ExportFileProvider extends ContentProvider {

    static final String CSV_MIME = "text/csv";

    private static final String AUTHORITY_SUFFIX = ".netanalyzer-an.provider";

    private static final String DIRECTORY = "export";

    private static final String CSV_FILE = "export.csv";

    @Override
    public boolean onCreate() {
        return true;
    }

    static Uri uri(Context context) {
        return new Uri.Builder().scheme("content")
            .authority(context.getPackageName() + AUTHORITY_SUFFIX)
            .appendPath(CSV_FILE)
            .build();
    }

    static boolean isDeclared(Context context) {
        return ManifestDeclarations.isProviderDeclared(context, context.getPackageName() + AUTHORITY_SUFFIX);
    }

    static File file(Context context) {
        return new File(new File(context.getCacheDir(), DIRECTORY), CSV_FILE);
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public String getType(Uri uri) {
        return CSV_MIME;
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        return ParcelFileDescriptor.open(exportedFile(uri), ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        final File file;
        try {
            file = exportedFile(uri);
        } catch (FileNotFoundException ex) {
            return null;
        }
        final MatrixCursor cursor = new MatrixCursor(
                new String[] { OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE });
        cursor.addRow(new Object[] { file.getName(), file.length() });
        return cursor;
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("Read-only export provider");
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Read-only export provider");
    }

    @Override
    @SuppressWarnings("NullableProblems")
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Read-only export provider");
    }

    @SuppressWarnings("DataFlowIssue")
    private File exportedFile(Uri uri) throws FileNotFoundException {
        if (!CSV_FILE.equals(uri.getLastPathSegment())) {
            throw new FileNotFoundException(uri.toString());
        }
        return file(getContext());
    }

}
