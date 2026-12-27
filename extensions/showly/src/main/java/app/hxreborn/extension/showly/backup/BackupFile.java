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

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

import android.util.JsonReader;
import android.util.JsonToken;
import android.util.JsonWriter;

final class BackupFile {

    private static final String LIBRARY = "showlyOss";

    final OfficialBackup official;

    final LibraryBackup library;

    final boolean fromThisApp;

    private BackupFile(OfficialBackup official, LibraryBackup library, boolean fromThisApp) {
        this.official = official;
        this.library = library;
        this.fromThisApp = fromThisApp;
    }

    static void write(LibraryBackup library, int databaseVersion, long createdAt, OutputStream output)
            throws IOException {
        JsonWriter writer = new JsonWriter(new BufferedWriter(new OutputStreamWriter(output, StandardCharsets.UTF_8)));
        writer.beginObject();
        new OfficialBackupWriter(writer, library).write(createdAt);
        writer.name(LIBRARY);
        LibraryFormat.write(writer, library, databaseVersion);
        writer.endObject();
        writer.flush();
    }

    static BackupFile read(InputStream input, int databaseVersion) throws InvalidBackupException {
        JsonReader reader = new JsonReader(new InputStreamReader(input, StandardCharsets.UTF_8));
        try {
            BackupFile file = readFile(reader, databaseVersion);
            if (reader.peek() != JsonToken.END_DOCUMENT) {
                throw InvalidBackupException.damaged("The backup continues after its end");
            }
            return file;
        } catch (InvalidBackupException ex) {
            throw ex;
        } catch (IOException | IllegalStateException | NumberFormatException ex) {
            throw InvalidBackupException.damaged("The backup cannot be read", ex);
        }
    }

    private static BackupFile readFile(JsonReader reader, int databaseVersion) throws IOException {
        OfficialBackup official = new OfficialBackup();
        LibraryBackup library = null;
        boolean fromThisApp = false;
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            if (LIBRARY.equals(name)) {
                fromThisApp = true;
                library = LibraryFormat.read(reader, databaseVersion);
            } else {
                official.read(reader, name);
            }
        }
        reader.endObject();
        official.requireReadable();
        return new BackupFile(official, library, fromThisApp);
    }

}
