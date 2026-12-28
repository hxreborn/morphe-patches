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
package app.hxreborn.extension.deepseek.localapi.host;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

final class EventStreamReader {

    static final int MAX_LINE_BYTES = 4 * 1024 * 1024;

    private static final int BUFFER_BYTES = 8 * 1024;

    private static final String NAME_FIELD = "event:";

    private static final String DATA_FIELD = "data:";

    private final InputStream input;

    private final StreamEvents events;

    private final ByteArrayOutputStream line = new ByteArrayOutputStream();

    private String eventName;

    EventStreamReader(InputStream input, StreamEvents events) {
        this.input = input;
        this.events = events;
    }

    void readToEnd() throws IOException {
        byte[] buffer = new byte[BUFFER_BYTES];
        int count = this.input.read(buffer);
        while (count != -1) {
            readLines(buffer, count);
            count = this.input.read(buffer);
        }
        endLine();
    }

    private void readLines(byte[] buffer, int count) throws IOException {
        int start = 0;
        for (int index = 0; index < count; index++) {
            if (buffer[index] == '\n') {
                extendLine(buffer, start, index - start);
                endLine();
                start = index + 1;
            }
        }
        extendLine(buffer, start, count - start);
    }

    private void extendLine(byte[] buffer, int start, int length) throws IOException {
        if (this.line.size() + length > MAX_LINE_BYTES) {
            throw new IOException("A line of the event stream is longer than " + MAX_LINE_BYTES + " bytes");
        }
        this.line.write(buffer, start, length);
    }

    private void endLine() {
        String text = new String(this.line.toByteArray(), StandardCharsets.UTF_8);
        this.line.reset();
        if (text.endsWith("\r")) {
            text = text.substring(0, text.length() - 1);
        }
        if (text.startsWith(NAME_FIELD)) {
            String name = value(text, NAME_FIELD);
            this.eventName = name.isEmpty() ? null : name;
        } else if (text.startsWith(DATA_FIELD)) {
            String name = this.eventName;
            this.eventName = null;
            this.events.event(name, value(text, DATA_FIELD));
        }
    }

    private static String value(String text, String field) {
        int start = field.length();
        return text.substring(text.startsWith(" ", start) ? start + 1 : start);
    }

}
