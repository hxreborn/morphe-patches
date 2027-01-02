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
package hx.downloads;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.GeneralSecurityException;
import java.util.HashSet;
import java.util.Set;

import android.annotation.TargetApi;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.DocumentsContract;
import android.provider.MediaStore;

@TargetApi(Build.VERSION_CODES.Q)
final class MovieExport {

    private static final String RELATIVE_PATH = DownloadFolder.DEFAULT + "/";

    private static final String UNFINISHED_SUFFIX = ".part";

    private static final String UNFINISHED_MIME_TYPE = "application/octet-stream";

    private static final int CHUNK_BYTES = 1 << 20;

    private static final int PERCENT = 100;

    private final ContentResolver resolver;

    private final Uri chosenTree;

    MovieExport(Context context) {
        this.resolver = context.getContentResolver();
        this.chosenTree = DownloadFolder.chosenTree(context);
    }

    static boolean isAvailable() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q;
    }

    String folderLabel() {
        return DownloadFolder.label(this.chosenTree);
    }

    Set<String> savedNames() {
        if (this.chosenTree != null) {
            return namesIn(DocumentsContract.buildChildDocumentsUriUsingTree(this.chosenTree,
                    DocumentsContract.getTreeDocumentId(this.chosenTree)), null, null);
        }
        return namesIn(collection(), MediaStore.MediaColumns.RELATIVE_PATH + "=?", new String[] { RELATIVE_PATH });
    }

    private Set<String> namesIn(Uri files, String selection, String[] arguments) {
        Set<String> names = new HashSet<>();
        String[] projection = { MediaStore.MediaColumns.DISPLAY_NAME };
        try (Cursor cursor = this.resolver.query(files, projection, selection, arguments, null)) {
            while (cursor != null && cursor.moveToNext()) {
                names.add(cursor.getString(0));
            }
        }
        return names;
    }

    void save(DownloadRow row, DownloadCipher cipher, ExportProgress progress)
            throws IOException, GeneralSecurityException {
        if (this.chosenTree != null) {
            saveToChosenFolder(row, cipher, progress);
        } else {
            saveToMovies(row, cipher, progress);
        }
    }

    private void saveToChosenFolder(DownloadRow row, DownloadCipher cipher, ExportProgress progress)
            throws IOException, GeneralSecurityException {
        Uri video = DocumentsContract.createDocument(this.resolver, DownloadFolder.folderDocument(this.chosenTree),
                UNFINISHED_MIME_TYPE, row.fileName() + UNFINISHED_SUFFIX);
        if (video == null) {
            throw new IOException("Folder returned no document for " + row.fileName());
        }
        try {
            copy(row, cipher, video, progress);
            DocumentsContract.renameDocument(this.resolver, video, row.fileName());
        } catch (IOException | GeneralSecurityException | RuntimeException ex) {
            DocumentsContract.deleteDocument(this.resolver, video);
            throw ex;
        }
    }

    private void saveToMovies(DownloadRow row, DownloadCipher cipher, ExportProgress progress)
            throws IOException, GeneralSecurityException {
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, row.fileName());
        values.put(MediaStore.MediaColumns.MIME_TYPE, row.mimeType());
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, RELATIVE_PATH);
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri video = this.resolver.insert(collection(), values);
        if (video == null) {
            throw new IOException("MediaStore insert returned no URI for " + row.fileName());
        }
        try {
            copy(row, cipher, video, progress);
            ContentValues published = new ContentValues();
            published.put(MediaStore.MediaColumns.IS_PENDING, 0);
            this.resolver.update(video, published, null, null);
        } catch (IOException | GeneralSecurityException | RuntimeException ex) {
            this.resolver.delete(video, null, null);
            throw ex;
        }
    }

    private void copy(DownloadRow row, DownloadCipher cipher, Uri video, ExportProgress progress)
            throws IOException, GeneralSecurityException {
        try (InputStream in = new FileInputStream(row.path());
                OutputStream out = this.resolver.openOutputStream(video)) {
            if (out == null) {
                throw new IOException("No output stream for " + video);
            }
            byte[] buffer = new byte[CHUNK_BYTES];
            long copied = 0;
            int reported = -1;
            int count = in.read(buffer);
            while (count != -1) {
                if (cipher != null) {
                    cipher.decrypt(buffer, count, copied);
                }
                out.write(buffer, 0, count);
                copied += count;
                int percent = (int) (copied * PERCENT / Math.max(1, row.sizeBytes()));
                if (percent != reported) {
                    reported = percent;
                    progress.onProgress(row.path(), Math.min(percent, PERCENT));
                }
                count = in.read(buffer);
            }
        }
    }

    private static Uri collection() {
        return MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
    }

}
