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
package app.hxreborn.extension.deepseek.backup;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;

import android.app.Activity;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.util.Log;
import android.widget.LinearLayout;
import android.widget.Toast;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.settings.AppliedPatches;
import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchesMenuScreen;
import app.hxreborn.extension.shared.patchesmenu.storage.DocumentRequest;

@SuppressWarnings("unused")
public final class ChatBackupRow {

    private static final String ICON = "hx_deepseek_ic_backup";

    private static final String ZIP_TYPE = "application/zip";

    private static final String WORKER_NAME = "hxChatBackup";

    private ChatBackupRow() {
    }

    public static void add(LinearLayout card, PatchesMenuScreen menu) {
        Activity activity = menu.activity();
        String name = AppliedPatches.exportChatBackupName();
        menu.rows().patchStates().report(name, true);
        menu.rows()
            .actionRow(card, ICON, MenuStrings.patchName(activity, name),
                    MenuStrings.patchDescription(activity, name, AppliedPatches.exportChatBackupDescription()),
                    () -> pickDestination(activity));
    }

    private static void pickDestination(Activity activity) {
        Context context = activity.getApplicationContext();
        if (ChatBackup.databaseFiles(context).isEmpty()) {
            toast(context, "hx_deepseek_backup_none", "No chat database found");
            return;
        }
        DocumentRequest.create(activity, ZIP_TYPE, ChatBackup.backupFileName(System.currentTimeMillis()),
                (current, document) -> export(context, document));
    }

    private static void export(Context context, Uri document) {
        if (document == null) {
            toast(context, "hx_deepseek_backup_failed", "Chat backup failed");
            return;
        }
        Thread worker = new Thread(() -> write(context, document), WORKER_NAME);
        worker.start();
    }

    private static void write(Context context, Uri document) {
        int written;
        try (OutputStream output = context.getContentResolver().openOutputStream(document)) {
            if (output == null) {
                throw new IOException("The picked document has no output stream");
            }
            written = ChatBackup.writeZip(context, output);
        } catch (IOException | RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Chat backup export failed", ex);
            discard(context, document);
            toast(context, "hx_deepseek_backup_failed", "Chat backup failed");
            return;
        }
        if (written == 0) {
            discard(context, document);
            toast(context, "hx_deepseek_backup_none", "No chat database found");
            return;
        }
        toast(context, "hx_deepseek_backup_saved", "Chat backup saved");
    }

    private static void discard(Context context, Uri document) {
        try {
            DocumentsContract.deleteDocument(context.getContentResolver(), document);
        } catch (FileNotFoundException | RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Chat backup document was not removed", ex);
        }
    }

    private static void toast(Context context, String name, String english) {
        new Handler(Looper.getMainLooper())
            .post(() -> Toast.makeText(context, MenuStrings.text(context, name, english), Toast.LENGTH_SHORT).show());
    }

}
