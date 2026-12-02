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
package app.hxreborn.extension.bereal.download;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Intent;
import android.content.UriPermission;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.util.Log;

import app.hxreborn.extension.bereal.PatchSettings;

@SuppressWarnings("unused")
@TargetApi(Build.VERSION_CODES.S_V2)
@SuppressLint("UseRequiresApi")
public final class DownloadFolder {

    public static final String PICTURES_FOLDER = Environment.DIRECTORY_PICTURES + "/BeReal";

    public static final String DCIM_FOLDER = Environment.DIRECTORY_DCIM + "/BeReal";

    public static final String INTERNAL_STORAGE = "Internal storage";

    private static final String TAG = "DownloadFolder";

    private static final String JSON_MIME = "application/json";

    private static final String JSON_FOLDER = Environment.DIRECTORY_DOWNLOADS + "/BeReal";

    private static final String TREE_SCHEME = "content:";

    private static final String PRIMARY_VOLUME = "primary";

    private static final String EXTERNAL_STORAGE_AUTHORITY = "com.android.externalstorage.documents";

    private static final int READ_WRITE = Intent.FLAG_GRANT_READ_URI_PERMISSION
            | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;

    private DownloadFolder() {
    }

    public static boolean isPatchIncluded() {
        return false;
    }

    public static String patchName() {
        return null;
    }

    public static boolean isCustom() {
        return chosenTree() != null;
    }

    public static boolean isCustomAvailable(ContentResolver resolver) {
        final Uri tree = chosenTree();
        return tree != null && isAvailable(resolver, tree);
    }

    public static String presetFolder() {
        return DCIM_FOLDER.equals(PatchSettings.DOWNLOAD_FOLDER.get()) ? DCIM_FOLDER : PICTURES_FOLDER;
    }

    public static String label() {
        final Uri tree = chosenTree();
        if (tree == null) {
            return presetFolder();
        }
        final String documentId = DocumentsContract.getTreeDocumentId(tree);
        final String path = documentId.substring(documentId.indexOf(':') + 1);
        return path.isEmpty() ? volume() : path;
    }

    public static String volume() {
        final Uri tree = chosenTree();
        if (tree == null) {
            return INTERNAL_STORAGE;
        }
        final String documentId = DocumentsContract.getTreeDocumentId(tree);
        final int colon = documentId.indexOf(':');
        final String volume = (colon > 0) ? documentId.substring(0, colon) : documentId;
        return (isExternalStorage(tree) && PRIMARY_VOLUME.equals(volume)) ? INTERNAL_STORAGE : volume;
    }

    public static void releaseGrantIfUnused(ContentResolver resolver, String folder) {
        if (folder.startsWith(TREE_SCHEME) && !folder.equals(PatchSettings.DOWNLOAD_FOLDER.get())) {
            releaseGrant(resolver, Uri.parse(folder));
        }
    }

    public static Intent pickerIntent() {
        return new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE)
            .addFlags(READ_WRITE | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
    }

    public static void choose(ContentResolver resolver, Uri tree) {
        resolver.takePersistableUriPermission(tree, READ_WRITE);
        PatchSettings.DOWNLOAD_FOLDER.save(tree.toString());
    }

    public static void usePreset(String folder) {
        if (DCIM_FOLDER.equals(folder)) {
            PatchSettings.DOWNLOAD_FOLDER.save(DCIM_FOLDER);
        } else {
            PatchSettings.DOWNLOAD_FOLDER.resetToDefault();
        }
    }

    public static Uri insert(ContentResolver resolver, Uri collection, ContentValues values) {
        final String presetPath = presetFolder();
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, presetPath);
        final Uri tree = chosenTree();
        if (tree == null) {
            return resolver.insert(collection, values);
        }
        if (!isAvailable(resolver, tree)) {
            Log.e(TAG, "Download folder unavailable: " + tree);
            return resolver.insert(collection, values);
        }
        final String folderPath = primaryVolumePath(tree);
        if (folderPath != null) {
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, folderPath);
            try {
                final Uri inserted = resolver.insert(collection, values);
                if (inserted != null) {
                    return inserted;
                }
            } catch (IllegalArgumentException ex) {
                Log.e(TAG, "MediaStore rejected " + folderPath, ex);
            }
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, presetPath);
        }
        final Uri document = createDocument(resolver, tree, values);
        return (document != null) ? document : resolver.insert(collection, values);
    }

    public static Uri create(ContentResolver resolver, Uri collection, String displayName, String mimeType,
            long takenAt) {
        final ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, displayName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
        if (takenAt > 0) {
            values.put(MediaStore.MediaColumns.DATE_TAKEN, takenAt);
        }
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        if (JSON_MIME.equals(mimeType) && chosenTree() == null) {
            // Pictures and DCIM refuse non-media files, so skip the collection that would throw
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, JSON_FOLDER + "/");
            return resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        }
        try {
            return insert(resolver, collection, values);
        } catch (IllegalArgumentException ex) {
            // Pictures and DCIM refuse non-media files (eg. application/json)
            Log.e(TAG, "MediaStore rejected " + displayName + ", using Download", ex);
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, JSON_FOLDER + "/");
            return resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        }
    }

    public static OutputStream open(ContentResolver resolver, Uri file) throws IOException {
        final OutputStream out = resolver.openOutputStream(file);
        if (out == null) {
            throw new IOException("No stream for " + file);
        }
        return out;
    }

    public static void finish(ContentResolver resolver, Uri file) {
        if (MediaStore.AUTHORITY.equals(file.getAuthority())) {
            final ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.IS_PENDING, 0);
            resolver.update(file, values, null, null);
        }
    }

    public static void discard(ContentResolver resolver, Uri file) {
        try {
            if (MediaStore.AUTHORITY.equals(file.getAuthority())) {
                resolver.delete(file, null, null);
            } else {
                DocumentsContract.deleteDocument(resolver, file);
            }
        } catch (FileNotFoundException | RuntimeException ex) {
            Log.e(TAG, "Download not discarded: " + file, ex);
        }
    }

    /** Names in the picked folder, or null when no usable folder is picked. */
    public static Set<String> treeChildNames(ContentResolver resolver) {
        final Uri tree = chosenTree();
        if (tree == null || !isAvailable(resolver, tree)) {
            return null;
        }
        final Set<String> names = new HashSet<>();
        final Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree,
                DocumentsContract.getTreeDocumentId(tree));
        try (Cursor rows = resolver.query(children,
                new String[] { DocumentsContract.Document.COLUMN_DISPLAY_NAME }, null, null, null)) {
            while (rows != null && rows.moveToNext()) {
                names.add(rows.getString(0));
            }
        } catch (RuntimeException ex) {
            Log.e(TAG, "Folder not listed: " + tree, ex);
        }
        return names;
    }

    public static boolean existsInMediaStore(ContentResolver resolver, Uri collection, String displayName) {
        final Uri tree = chosenTree();
        String path = presetFolder();
        if (tree != null && isAvailable(resolver, tree)) {
            path = primaryVolumePath(tree);
        }
        return path != null && mediaStoreId(resolver, collection, displayName, path) >= 0;
    }

    /** Reads a small text file saved by this class, or returns null when it is missing or unreadable. */
    public static String readText(ContentResolver resolver, String displayName) {
        final Uri tree = chosenTree();
        String treePath = null;
        if (tree != null && isAvailable(resolver, tree)) {
            final String text = read(resolver, treeChild(resolver, tree, displayName));
            if (text != null) {
                return text;
            }
            treePath = primaryVolumePath(tree);
        }
        if (treePath != null) {
            final Uri files = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
            final String text = read(resolver, mediaStoreUri(resolver, files, displayName, treePath));
            if (text != null) {
                return text;
            }
        }
        return read(resolver,
                mediaStoreUri(resolver, MediaStore.Downloads.EXTERNAL_CONTENT_URI, displayName, JSON_FOLDER));
    }

    @SuppressWarnings("CharsetObjectCanBeUsed")
    private static String read(ContentResolver resolver, Uri file) {
        if (file == null) {
            return null;
        }
        try (InputStream in = resolver.openInputStream(file)) {
            if (in == null) {
                return null;
            }
            final ByteArrayOutputStream out = new ByteArrayOutputStream();
            final byte[] buffer = new byte[4096];
            int count;
            while ((count = in.read(buffer)) >= 0) {
                out.write(buffer, 0, count);
            }
            return out.toString(StandardCharsets.UTF_8.name());
        } catch (IOException | RuntimeException ex) {
            Log.e(TAG, "Not read: " + file, ex);
            return null;
        }
    }

    private static Uri treeChild(ContentResolver resolver, Uri tree, String displayName) {
        final Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(tree,
                DocumentsContract.getTreeDocumentId(tree));
        try (Cursor rows = resolver.query(children, new String[] { DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME }, null, null, null)) {
            while (rows != null && rows.moveToNext()) {
                if (displayName.equals(rows.getString(1))) {
                    return DocumentsContract.buildDocumentUriUsingTree(tree, rows.getString(0));
                }
            }
        } catch (RuntimeException ex) {
            Log.e(TAG, "Folder not listed: " + tree, ex);
        }
        return null;
    }

    private static Uri mediaStoreUri(ContentResolver resolver, Uri collection, String displayName, String path) {
        final long id = mediaStoreId(resolver, collection, displayName, path);
        return (id < 0) ? null : ContentUris.withAppendedId(collection, id);
    }

    private static long mediaStoreId(ContentResolver resolver, Uri collection, String displayName, String path) {
        try (Cursor rows = resolver.query(collection, new String[] { MediaStore.MediaColumns._ID },
                MediaStore.MediaColumns.DISPLAY_NAME + "=? AND " + MediaStore.MediaColumns.RELATIVE_PATH + "=?",
                new String[] { displayName, path + "/" }, null)) {
            return (rows != null && rows.moveToFirst()) ? rows.getLong(0) : -1;
        } catch (RuntimeException ex) {
            return -1;
        }
    }

    private static Uri createDocument(ContentResolver resolver, Uri tree, ContentValues values) {
        try {
            return DocumentsContract.createDocument(resolver, folderDocument(tree),
                    values.getAsString(MediaStore.MediaColumns.MIME_TYPE),
                    values.getAsString(MediaStore.MediaColumns.DISPLAY_NAME));
        } catch (FileNotFoundException | RuntimeException ex) {
            Log.e(TAG, "Download not created in " + tree, ex);
            return null;
        }
    }

    private static void releaseGrant(ContentResolver resolver, Uri tree) {
        try {
            resolver.releasePersistableUriPermission(tree, READ_WRITE);
        } catch (SecurityException ex) {
            Log.e(TAG, "Download folder grant not released: " + tree, ex);
        }
    }

    private static boolean isAvailable(ContentResolver resolver, Uri tree) {
        return hasWriteGrant(resolver, tree) && exists(resolver, tree);
    }

    private static boolean hasWriteGrant(ContentResolver resolver, Uri tree) {
        for (UriPermission permission : resolver.getPersistedUriPermissions()) {
            if (permission.getUri().equals(tree) && permission.isWritePermission()) {
                return true;
            }
        }
        return false;
    }

    private static boolean exists(ContentResolver resolver, Uri tree) {
        try (Cursor folder = resolver.query(folderDocument(tree),
                new String[] { DocumentsContract.Document.COLUMN_DOCUMENT_ID }, null, null, null)) {
            return folder != null && folder.moveToFirst();
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private static boolean isExternalStorage(Uri tree) {
        return EXTERNAL_STORAGE_AUTHORITY.equals(tree.getAuthority());
    }

    private static String primaryVolumePath(Uri tree) {
        if (!isExternalStorage(tree)) {
            return null;
        }
        final String documentId = DocumentsContract.getTreeDocumentId(tree);
        final String prefix = PRIMARY_VOLUME + ":";
        if (!documentId.startsWith(prefix) || documentId.length() == prefix.length()) {
            return null;
        }
        return documentId.substring(prefix.length());
    }

    private static Uri folderDocument(Uri tree) {
        return DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree));
    }

    private static Uri chosenTree() {
        final String saved = PatchSettings.DOWNLOAD_FOLDER.get();
        return saved.startsWith(TREE_SCHEME) ? Uri.parse(saved) : null;
    }

}
