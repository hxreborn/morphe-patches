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

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.UriPermission;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.util.Log;
import hx.platform.PatchSwitches;
import hx.util.Logs;

public final class DownloadFolder {

    public static final String KEY = "download_folder";

    static final String SUBFOLDER = "MovieBox";

    public static final String DEFAULT = Environment.DIRECTORY_MOVIES + "/" + SUBFOLDER;

    private static final int READ_WRITE = Intent.FLAG_GRANT_READ_URI_PERMISSION
            | Intent.FLAG_GRANT_WRITE_URI_PERMISSION;

    private DownloadFolder() {
    }

    public static String label(Context context) {
        return label(chosenTree(context));
    }

    public static boolean isDefault(Context context) {
        return chosenTree(context) == null;
    }

    static String label(Uri tree) {
        if (tree == null) {
            return DEFAULT;
        }
        String documentId = DocumentsContract.getTreeDocumentId(tree);
        String path = documentId.substring(documentId.indexOf(':') + 1);
        return path.isEmpty() ? documentId.substring(0, documentId.length() - 1) : path;
    }

    public static boolean choose(Context context, Uri tree) {
        try {
            context.getContentResolver().takePersistableUriPermission(tree, READ_WRITE);
        } catch (SecurityException ex) {
            Log.e(Logs.TAG, "download folder grant not kept", ex);
            return false;
        }
        return save(context, tree.toString());
    }

    public static boolean useDefault(Context context) {
        return save(context, "");
    }

    static Uri chosenTree(Context context) {
        String saved = saved(context);
        if (saved.isEmpty()) {
            return null;
        }
        Uri tree = Uri.parse(saved);
        ContentResolver resolver = context.getContentResolver();
        return (hasWriteGrant(resolver, tree) && exists(resolver, tree)) ? tree : null;
    }

    static Uri folderDocument(Uri tree) {
        return DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree));
    }

    @SuppressLint("ApplySharedPref")
    private static boolean save(Context context, String folder) {
        String previous = saved(context);
        SharedPreferences preferences = PatchSwitches.preferences(context);
        if (!preferences.edit().putString(KEY, folder).commit()) {
            return false;
        }
        if (!previous.isEmpty() && !previous.equals(folder)) {
            releaseGrant(context.getContentResolver(), Uri.parse(previous));
        }
        return true;
    }

    public static String saved(Context context) {
        return PatchSwitches.preferences(context).getString(KEY, "");
    }

    private static void releaseGrant(ContentResolver resolver, Uri tree) {
        try {
            resolver.releasePersistableUriPermission(tree, READ_WRITE);
        } catch (SecurityException ex) {
            Log.w(Logs.TAG, "previous download folder grant already gone", ex);
        }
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
        String[] projection = { DocumentsContract.Document.COLUMN_DOCUMENT_ID };
        try (Cursor folder = resolver.query(folderDocument(tree), projection, null, null, null)) {
            return folder != null && folder.moveToFirst();
        } catch (RuntimeException ex) {
            Log.w(Logs.TAG, "download folder not found, using " + DEFAULT, ex);
            return false;
        }
    }

}
