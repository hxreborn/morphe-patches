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

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.storage.DocumentRequest;
import app.hxreborn.extension.viber.PatchSettings;

@SuppressWarnings("unused")
public final class ChatBackup {

    private static final String BACKUP_TYPE = "application/zip";

    private static final String ANY_TYPE = "*/*";

    private static final String FILE_NAME_FORMAT = "'viber-chats-'yyyy-MM-dd'.zip'";

    private static final long STALE_CLAIM_MS = TimeUnit.MINUTES.toMillis(30);

    private static final String RESTORE_FILE = "hx_viber_chat_restore.zip";

    private static final int BUFFER_BYTES = 64 * 1024;

    private static final Handler MAIN_THREAD = new Handler(Looper.getMainLooper());

    private static volatile Object backupManager;

    private static volatile boolean copyFailed;

    private static final TargetClaim<BackupTarget> TARGET = new TargetClaim<>(STALE_CLAIM_MS);

    private ChatBackup() {
    }

    public static void setBackupManager(Object manager) {
        backupManager = manager;
    }

    public static void backUp(Activity activity) {
        Object manager = backupManager;
        if (manager == null) {
            showToast(activity, "hx_viber_chat_backup_unavailable", "Open Chats, then try again");
            return;
        }
        String fileName = new SimpleDateFormat(FILE_NAME_FORMAT, Locale.ROOT).format(new Date());
        DocumentRequest.create(activity, BACKUP_TYPE, fileName, (current, target) -> {
            if (target == null) {
                return;
            }
            BackupTarget claim = BackupTarget.toFile(target);
            if (!TARGET.claim(claim, System.currentTimeMillis())) {
                showToast(current, "hx_viber_chat_backup_busy", "A backup or restore is already running");
                return;
            }
            if (startBackup(manager)) {
                showToast(current, "hx_viber_chat_backup_started", "Backing up chats");
                return;
            }
            TARGET.release(claim);
            showToast(current, "hx_viber_chat_backup_busy", "A backup or restore is already running");
        });
    }

    public static void chooseFolder(Activity activity, Runnable chosen) {
        DocumentRequest.openTree(activity, (current, tree) -> {
            if (tree != null && BackupFolder.choose(current.getContentResolver(), tree)) {
                chosen.run();
                return;
            }
            showToast(current, "hx_viber_auto_backup_folder_failed", "Could not use that folder");
        });
    }

    public static BackupFolderUsage folderUsage(Context context, String tree) {
        ContentResolver resolver = context.getContentResolver();
        Uri folder = Uri.parse(tree);
        if (!BackupFolder.hasAccess(resolver, folder)) {
            return null;
        }
        return AutoBackupPolicy.usage(BackupFolder.sizes(resolver, folder));
    }

    static boolean hasBackupManager() {
        return backupManager != null;
    }

    static boolean startFolderBackup(Uri folder) {
        Object manager = backupManager;
        if (manager == null) {
            return false;
        }
        BackupTarget claim = BackupTarget.toFolder(folder);
        if (!TARGET.claim(claim, System.currentTimeMillis())) {
            return false;
        }
        if (startBackup(manager)) {
            return true;
        }
        TARGET.release(claim);
        return false;
    }

    public static void restore(Activity activity) {
        Object manager = backupManager;
        if (manager == null) {
            showToast(activity, "hx_viber_chat_backup_unavailable", "Open Chats, then try again");
            return;
        }
        Context context = activity.getApplicationContext();
        DocumentRequest.open(activity, ANY_TYPE, (current, source) -> new Thread(() -> {
            File copy = new File(context.getCacheDir(), RESTORE_FILE);
            if (!copy(context.getContentResolver(), source, Uri.fromFile(copy))) {
                showToastOnMainThread(context, "hx_viber_chat_restore_failed", "Could not read the backup file");
                return;
            }
            if (startRestore(manager, Uri.fromFile(copy))) {
                showToastOnMainThread(context, "hx_viber_chat_restore_started", "Restoring chats");
                return;
            }
            if (!copy.delete()) {
                Log.w(PatchSettings.LOG_TAG, "Cannot delete the unused chat restore copy");
            }
            showToastOnMainThread(context, "hx_viber_chat_backup_busy", "A backup or restore is already running");
        }).start());
    }

    public static boolean copyToChosenFile(Uri source) {
        Context context = PatchSettings.applicationContext();
        if (context == null) {
            return false;
        }
        BackupTarget target = TARGET.take();
        if (target == null) {
            return false;
        }
        saveToTarget(context, source, target);
        return true;
    }

    static void saveToTarget(Context context, Uri source, BackupTarget target) {
        if (target.isFolder()) {
            copyFailed = !AutoBackup.saveToFolder(context, source, target.uri());
            return;
        }
        copyFailed = !copy(context.getContentResolver(), source, target.uri());
        if (copyFailed) {
            showToastOnMainThread(context, "hx_viber_chat_backup_failed", "Could not write the backup file");
            return;
        }
        showToastOnMainThread(context, "hx_viber_chat_backup_saved", "Chats saved to the file");
    }

    public static void clearCopyFailure() {
        copyFailed = false;
    }

    public static int shownMessageId(int messageId, int completeId, int errorId) {
        return (copyFailed && messageId == completeId) ? errorId : messageId;
    }

    private static boolean startBackup(Object manager) {
        return false;
    }

    private static boolean startRestore(Object manager, Uri file) {
        return false;
    }

    static boolean copy(ContentResolver resolver, Uri source, Uri target) {
        try (InputStream input = resolver.openInputStream(source);
                OutputStream output = resolver.openOutputStream(target, "wt")) {
            if (input == null || output == null) {
                return false;
            }
            transfer(input, output);
            return true;
        } catch (IOException | RuntimeException ex) {
            Log.e(PatchSettings.LOG_TAG, "Cannot copy the chat backup between files", ex);
            return false;
        }
    }

    private static void transfer(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[BUFFER_BYTES];
        int read;
        while ((read = input.read(buffer)) != -1) {
            output.write(buffer, 0, read);
        }
    }

    private static void showToastOnMainThread(Context context, String name, String fallback) {
        MAIN_THREAD.post(() -> showToast(context, name, fallback));
    }

    private static void showToast(Context context, String name, String fallback) {
        Toast.makeText(context, MenuStrings.text(context, name, fallback), Toast.LENGTH_LONG).show();
    }

}
