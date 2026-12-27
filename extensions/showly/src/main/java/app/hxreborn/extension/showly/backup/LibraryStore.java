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
import java.util.Map;

import android.content.Context;

final class LibraryStore {

    private final Context context;

    private final StoredPreferences preferences;

    LibraryStore(Context context) {
        this.context = context;
        this.preferences = new StoredPreferences(context);
    }

    int databaseVersion() {
        try (LibraryDatabase database = LibraryDatabase.open(this.context)) {
            return database.version();
        }
    }

    BackupSummary summary() {
        try (LibraryDatabase database = LibraryDatabase.open(this.context)) {
            return database.summary();
        }
    }

    boolean isSignedInToTrakt() {
        return this.preferences.hasTraktToken();
    }

    LibraryBackup read() {
        try (LibraryDatabase database = LibraryDatabase.open(this.context)) {
            return new LibraryBackup(database.read(), this.preferences.readForBackup());
        }
    }

    boolean accepts(LibraryBackup backup) {
        try (LibraryDatabase database = LibraryDatabase.open(this.context)) {
            return database.fit(backup.tables()) != null;
        }
    }

    void restore(LibraryBackup backup, ImportMode mode) throws IOException {
        Map<String, Map<String, Object>> previous = this.preferences.read();
        boolean restored = false;
        try (LibraryDatabase database = LibraryDatabase.open(this.context)) {
            database.restore(backup.tables(), mode, () -> this.preferences.restore(backup.preferences(), mode));
            restored = true;
        } finally {
            if (!restored) {
                this.preferences.replace(previous);
            }
        }
    }

}
