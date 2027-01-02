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
package app.hxreborn.extension.viber.chatbackup;

import java.io.FileNotFoundException;
import java.util.LinkedHashMap;
import java.util.Map;

import android.content.ContentResolver;
import android.content.Intent;
import android.content.UriPermission;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.util.Log;

import app.hxreborn.extension.viber.PatchSettings;

public final class BackupFolder {

    private static final int READ_WRITE = Intent.FLAG_GRANT_READ_URI_PERMISSION
            | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;

    private BackupFolder() {
    }

    static boolean choose(ContentResolver resolver, Uri tree) {
        try {
            keepAccess(resolver, tree);
        } catch (SecurityException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cannot keep access to the backup folder", ex);
            return false;
        }
        String previous = PatchSettings.autoBackupTree();
        PatchSettings.chooseAutoBackupTree(tree.toString());
        if (!previous.isEmpty() && !previous.equals(tree.toString())) {
            release(resolver, Uri.parse(previous));
        }
        return true;
    }

    public static void keepAccess(ContentResolver resolver, Uri tree) {
        resolver.takePersistableUriPermission(tree, READ_WRITE);
    }

    public static boolean hasAccess(ContentResolver resolver, Uri tree) {
        for (UriPermission permission : resolver.getPersistedUriPermissions()) {
            if (permission.getUri().equals(tree) && permission.isReadPermission() && permission.isWritePermission()) {
                return true;
            }
        }
        return false;
    }

    public static Uri create(ContentResolver resolver, Uri tree, String type, String name)
            throws FileNotFoundException {
        Uri root = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree));
        return DocumentsContract.createDocument(resolver, root, type, name);
    }

    public static Map<String, Uri> children(ContentResolver resolver, Uri tree) {
        Map<String, Uri> children = new LinkedHashMap<>();
        Uri listing = DocumentsContract.buildChildDocumentsUriUsingTree(tree,
                DocumentsContract.getTreeDocumentId(tree));
        String[] columns = { DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME };
        try (Cursor rows = resolver.query(listing, columns, null, null, null)) {
            while (rows != null && rows.moveToNext()) {
                children.put(rows.getString(1), DocumentsContract.buildDocumentUriUsingTree(tree, rows.getString(0)));
            }
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cannot list a folder", ex);
        }
        return children;
    }

    static Map<String, Long> sizes(ContentResolver resolver, Uri tree) {
        Map<String, Long> sizes = new LinkedHashMap<>();
        Uri listing = DocumentsContract.buildChildDocumentsUriUsingTree(tree,
                DocumentsContract.getTreeDocumentId(tree));
        String[] columns = { DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_SIZE };
        try (Cursor rows = resolver.query(listing, columns, null, null, null)) {
            while (rows != null && rows.moveToNext()) {
                sizes.put(rows.getString(0), rows.isNull(1) ? 0L : rows.getLong(1));
            }
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cannot measure the backup folder", ex);
        }
        return sizes;
    }

    static boolean delete(ContentResolver resolver, Uri document) {
        try {
            return DocumentsContract.deleteDocument(resolver, document);
        } catch (FileNotFoundException | RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cannot delete a backup file", ex);
            return false;
        }
    }

    public static void release(ContentResolver resolver, Uri tree) {
        try {
            resolver.releasePersistableUriPermission(tree, READ_WRITE);
        } catch (SecurityException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cannot release access to a folder", ex);
        }
    }

}
