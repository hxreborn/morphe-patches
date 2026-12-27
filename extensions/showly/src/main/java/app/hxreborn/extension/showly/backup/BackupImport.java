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

import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;

import app.hxreborn.extension.shared.patchesmenu.storage.DocumentRequest;

final class BackupImport extends BackupFlow {

    private static final String ANY_TYPE = "*/*";

    private static final String LOADING_TITLES = "Loading titles from Trakt";

    private static final int LISTED_TITLES = 10;

    private static final int SECONDS_PER_MINUTE = 60;

    private BackupImport(Activity activity) {
        super(activity);
    }

    static void start(Activity activity) {
        DocumentRequest.open(activity, ANY_TYPE, (current, document) -> new BackupImport(current).load(document));
    }

    private void load(Uri document) {
        if (document == null) {
            showReason("No app on this device can open files.");
            return;
        }
        this.dialogs.showProgress("Checking the backup");
        runInBackground("The file can't be opened. Copy it to this device and try again.", () -> {
            try (InputStream input = this.context.getContentResolver().openInputStream(document)) {
                if (input == null) {
                    throw new IOException("The chosen document has no input stream");
                }
                BackupFile file = BackupFile.read(input, this.store.databaseVersion());
                boolean offline = file.library != null && this.store.accepts(file.library);
                ImportPrompt prompt = ImportPrompt.of(file, offline, this.store.summary(),
                        this.store.isSignedInToTrakt());
                continueOnScreen(() -> confirm(file, offline, prompt));
            }
        });
    }

    private void confirm(BackupFile file, boolean offline, ImportPrompt prompt) {
        if (!offline && file.official.summary().isEmpty()) {
            showReason("This backup has no shows, movies or lists.");
            return;
        }
        if (offline) {
            LibraryBackup library = file.library;
            this.dialogs.confirmImport(prompt, (mode) -> restore(library, mode));
        } else {
            OfficialBackup official = file.official;
            this.dialogs.confirmImport(prompt, (mode) -> loadTitles(official, mode));
        }
    }

    private void loadTitles(OfficialBackup backup, ImportMode mode) {
        this.dialogs.showProgress(LOADING_TITLES, this::cancel);
        runInBackground("Trakt can't be reached. Check the connection and try again.", () -> {
            ConvertedBackup converted = new OfficialBackupConverter(backup, new TraktClient(this::reportPause),
                    this::reportTitle, System.currentTimeMillis())
                .convert();
            continueOnScreen(() -> reviewMissing(converted, mode));
        });
    }

    private void reportTitle(int position, int total) throws InterruptedIOException {
        if (isCancelled() || isScreenGone()) {
            throw new InterruptedIOException("The import was stopped");
        }
        runOnMainThread(
                () -> this.dialogs.updateProgress(LOADING_TITLES + "\n" + position + " of " + total, position, total));
    }

    private void reportPause(int seconds) {
        if (seconds >= SECONDS_PER_MINUTE) {
            int minutes = (seconds + SECONDS_PER_MINUTE - 1) / SECONDS_PER_MINUTE;
            runOnMainThread(() -> this.dialogs.updateProgress(LOADING_TITLES + "\nTrakt is busy. Continuing in "
                    + minutes + ((minutes == 1) ? " minute" : " minutes")));
        }
    }

    private void reviewMissing(ConvertedBackup converted, ImportMode mode) {
        if (converted.isComplete()) {
            restore(converted.library, mode);
            return;
        }
        StringBuilder message = new StringBuilder("Trakt no longer has these, so they can't be imported:\n");
        int listed = Math.min(converted.missingTitles.size(), LISTED_TITLES);
        if (listed > 0) {
            message.append('\n').append(TextUtils.join("\n", converted.missingTitles.subList(0, listed)));
        }
        if (converted.missingTitles.size() > listed) {
            message.append("\nOther titles: ").append(converted.missingTitles.size() - listed);
        }
        if (converted.missingEpisodes > 0) {
            message.append("\nWatched episodes: ").append(converted.missingEpisodes);
        }
        this.dialogs.confirm("Import the rest?", message.toString(), "Import the rest",
                () -> restore(converted.library, mode));
    }

    private void restore(LibraryBackup backup, ImportMode mode) {
        this.dialogs.showProgress("Importing your library");
        runInBackground("The library can't be saved. Check the free space and try again.", () -> {
            this.store.restore(backup, mode);
            BackupSummary library = this.store.summary();
            runOnMainThread(() -> showImported(library));
        });
    }

    private void showImported(BackupSummary library) {
        if (isScreenGone()) {
            restart();
            return;
        }
        this.dialogs.dismissProgress();
        String result = library.isEmpty() ? "Your app settings are restored."
                : "Showly now has " + library.describe() + ".";
        this.dialogs.showFinal("Backup imported", result + "\n\nRestart the app to see the changes.", "Restart",
                this::restart);
    }

    private void restart() {
        Intent launch = this.context.getPackageManager().getLaunchIntentForPackage(this.context.getPackageName());
        if (launch != null) {
            this.context
                .startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        }
        Runtime.getRuntime().exit(0);
    }

    @Override
    protected void showFailure(Exception failure, String reason) {
        if (failure instanceof InvalidBackupException) {
            showReason(((InvalidBackupException) failure).isNewer()
                    ? "This backup comes from a newer version of Showly that this app can't read."
                    : "This file isn't a Showly backup, or it's damaged. Choose a .json file exported from Showly.");
        } else if (failure instanceof TraktUnavailableException) {
            showReason(((TraktUnavailableException) failure).isBusy()
                    ? "Trakt is busy right now. Try again in a few minutes."
                    : "Trakt refused the request. Try again later.");
        } else {
            showReason(reason);
        }
    }

    private void showReason(String reason) {
        this.dialogs.showResult("Nothing was imported", reason + "\n\nYour library is unchanged.");
    }

}
