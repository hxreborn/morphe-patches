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

import android.content.Context;
import android.net.Uri;
import android.provider.DocumentsContract;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

public final class BackupFolderLabel {

    private static final char VOLUME_SEPARATOR = ':';

    private static final char PATH_SEPARATOR = '/';

    private BackupFolderLabel() {
    }

    public static String of(Context context, String tree) {
        if (tree.isEmpty()) {
            return MenuStrings.text(context, "hx_viber_auto_backup_not_set", "Not set");
        }
        String documentId;
        try {
            documentId = DocumentsContract.getTreeDocumentId(Uri.parse(tree));
        } catch (IllegalArgumentException ex) {
            return tree;
        }
        String path = documentId.substring(documentId.indexOf(VOLUME_SEPARATOR) + 1);
        String name = path.substring(path.lastIndexOf(PATH_SEPARATOR) + 1);
        return name.isEmpty() ? MenuStrings.text(context, "hx_viber_auto_backup_storage_root", "Storage root") : name;
    }

}
