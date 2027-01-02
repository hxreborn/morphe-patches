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
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import android.app.Application;
import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;
import android.util.Log;

import app.hxreborn.extension.viber.PatchSettings;

@SuppressWarnings("unused")
public final class AutoBackup {

    private static final AtomicBoolean REGISTERED = new AtomicBoolean();

    private AutoBackup() {
    }

    public static void register(Application application) {
        if (REGISTERED.compareAndSet(false, true)) {
            application.registerActivityLifecycleCallbacks(new BackupLifecycle());
        }
    }

    static void runIfDue() {
        Context context = PatchSettings.applicationContext();
        if (context == null || !ChatBackup.hasBackupManager()) {
            return;
        }
        String tree = PatchSettings.autoBackupTree();
        long now = System.currentTimeMillis();
        if (tree.isEmpty()
                || !AutoBackupPolicy.isDue(now, PatchSettings.autoBackupLastTime(), PatchSettings.autoBackupHours())) {
            return;
        }
        Uri folder = Uri.parse(tree);
        if (!BackupFolder.hasAccess(context.getContentResolver(), folder)) {
            PatchSettings.recordAutoBackup(now, AutoBackupResult.FOLDER_ACCESS_LOST.key());
            return;
        }
        ChatBackup.startFolderBackup(folder);
    }

    static boolean saveToFolder(Context context, Uri source, Uri tree) {
        ContentResolver resolver = context.getContentResolver();
        String name = new SimpleDateFormat(AutoBackupPolicy.FILE_NAME_FORMAT, Locale.ROOT).format(new Date());
        AutoBackupResult result = store(resolver, source, tree, name);
        PatchSettings.recordAutoBackup(System.currentTimeMillis(), result.key());
        if (result == AutoBackupResult.SAVED) {
            deleteExpired(resolver, tree, name);
        }
        return result == AutoBackupResult.SAVED;
    }

    private static AutoBackupResult store(ContentResolver resolver, Uri source, Uri tree, String name) {
        Uri file;
        try {
            file = BackupFolder.create(resolver, tree, ChatBackup.BACKUP_TYPE, name);
        } catch (FileNotFoundException | SecurityException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cannot create the backup file in the folder", ex);
            return AutoBackupResult.FOLDER_ACCESS_LOST;
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Document provider failed to create the backup file", ex);
            return AutoBackupResult.FAILED;
        }
        if (file == null) {
            return AutoBackupResult.FAILED;
        }
        if (ChatBackup.copy(resolver, source, file)) {
            return AutoBackupResult.SAVED;
        }
        BackupFolder.delete(resolver, file);
        return AutoBackupResult.FAILED;
    }

    private static void deleteExpired(ContentResolver resolver, Uri tree, String newest) {
        if (PatchSettings.autoBackupKeep() <= 0) {
            return;
        }
        Map<String, Uri> children = BackupFolder.children(resolver, tree);
        List<String> expired = AutoBackupPolicy.expired(children.keySet(), PatchSettings.autoBackupKeep(), newest);
        for (String name : expired) {
            BackupFolder.delete(resolver, children.get(name));
        }
    }

}
