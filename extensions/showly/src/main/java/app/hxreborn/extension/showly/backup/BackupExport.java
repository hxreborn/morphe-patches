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
package app.hxreborn.extension.showly.backup;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import android.app.Activity;
import android.content.ContentResolver;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.util.Log;

import app.hxreborn.extension.shared.patchesmenu.storage.DocumentRequest;
import app.hxreborn.extension.showly.PatchSettings;

final class BackupExport extends BackupFlow {

    private static final String JSON_TYPE = "application/json";

    private static final String FILE_NAME_FORMAT = "'showly_oss_export_'yyyyMMddHHmmss'.json'";

    private static final String NOT_WRITTEN = "The file can't be written. Check the free space or use another folder.";

    private BackupExport(Activity activity) {
        super(activity);
    }

    static void start(Activity activity) {
        String fileName = new SimpleDateFormat(FILE_NAME_FORMAT, Locale.ROOT).format(new Date());
        DocumentRequest.create(activity, JSON_TYPE, fileName,
                (current, document) -> new BackupExport(current).save(document));
    }

    private void save(Uri document) {
        if (document == null) {
            this.dialogs.showResult("Backup not saved", "No app on this device can save files.");
            return;
        }
        this.dialogs.showProgress("Saving your backup");
        runInBackground(NOT_WRITTEN, () -> {
            boolean complete = false;
            try {
                BackupSummary summary = write(document);
                complete = true;
                continueOnScreen(() -> showSaved(summary));
            } finally {
                if (!complete) {
                    discard(document);
                }
            }
        });
    }

    private BackupSummary write(Uri document) throws IOException {
        ContentResolver resolver = this.context.getContentResolver();
        int databaseVersion = this.store.databaseVersion();
        try (OutputStream output = resolver.openOutputStream(document, "wt")) {
            if (output == null) {
                throw new IOException("The chosen document has no output stream");
            }
            BackupFile.write(this.store.read(), databaseVersion, System.currentTimeMillis(), output);
        }
        try (InputStream input = resolver.openInputStream(document)) {
            if (input == null) {
                throw new IOException("The chosen document has no input stream");
            }
            return BackupFile.read(input, databaseVersion).official.summary();
        }
    }

    private void showSaved(BackupSummary summary) {
        String content = summary.isEmpty() ? "your app settings" : summary.describe() + ", plus your app settings";
        this.dialogs.showResult("Backup saved",
                "It has " + content + ".\n\nYour Trakt sign-in isn't included.\n\n"
                        + "You can import the file here, or in Showly from Google Play and IzzyOnDroid. "
                        + "Those versions leave out the app settings and custom images.");
    }

    private void discard(Uri document) {
        try {
            DocumentsContract.deleteDocument(this.context.getContentResolver(), document);
        } catch (FileNotFoundException | RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "The unfinished backup file was not deleted", ex);
        }
    }

    @Override
    protected void showFailure(Exception failure, String reason) {
        this.dialogs.showResult("Backup not saved", reason);
    }

}
