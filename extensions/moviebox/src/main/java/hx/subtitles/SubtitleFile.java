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
package hx.subtitles;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import hx.util.Streams;

final class SubtitleFile {

    private static final int MAX_BYTES = 5 << 20;

    private static final String DIRECTORY = "hx_subtitles";

    private static final String EXTENSION = ".srt";

    private static final Pattern NUMBERED_TIME = Pattern.compile("\\d\\s+\\d{2}:\\d{2}:\\d{2}[,.]\\d{3}\\s*-->");

    private static final String UNNAMED = "Subtitle file";

    final String name;

    private final String text;

    private SubtitleFile(String name, String text) {
        this.name = name;
        this.text = text;
    }

    static SubtitleFile read(Context context, Uri uri) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        try (InputStream input = resolver.openInputStream(uri)) {
            if (input == null) {
                throw new FileNotFoundException("the document has no content");
            }
            return parse(displayName(resolver, uri), Streams.readAll(input, MAX_BYTES));
        }
    }

    static SubtitleFile parse(String fileName, byte[] content) {
        return new SubtitleFile(withoutExtension(fileName), SubtitleText.decode(content));
    }

    boolean hasCues() {
        return NUMBERED_TIME.matcher(this.text).find();
    }

    String idFor(String resourceId) {
        return UUID
            .nameUUIDFromBytes((resourceId + '\n' + this.name + '\n' + this.text).getBytes(StandardCharsets.UTF_8))
            .toString();
    }

    File save(File filesDirectory, String id) throws IOException {
        File directory = new File(filesDirectory, DIRECTORY);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("the subtitle folder was not created");
        }
        File file = new File(directory, id + EXTENSION);
        try (OutputStream output = new FileOutputStream(file)) {
            output.write(this.text.getBytes(StandardCharsets.UTF_8));
        }
        return file;
    }

    private static String displayName(ContentResolver resolver, Uri uri) {
        String[] columns = { OpenableColumns.DISPLAY_NAME };
        try (Cursor cursor = resolver.query(uri, columns, null, null, null)) {
            String name = (cursor != null && cursor.moveToFirst()) ? cursor.getString(0) : null;
            return (name != null) ? name : UNNAMED;
        }
    }

    private static String withoutExtension(String fileName) {
        return fileName.toLowerCase(Locale.ROOT).endsWith(EXTENSION)
                ? fileName.substring(0, fileName.length() - EXTENSION.length()) : fileName;
    }

}
