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
package app.hxreborn.extension.deepseek.localapi.server;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

final class SocketEventStream implements EventStream {

    private static final Pattern LINE_BREAK = Pattern.compile("\r\n|\r|\n");

    private static final String HEAD = "HTTP/1.1 200 OK\r\nContent-Type: text/event-stream; charset=utf-8\r\n"
            + "Cache-Control: no-store\r\nX-Content-Type-Options: nosniff\r\n";

    private static final String CHUNKED_HEADER = "Transfer-Encoding: chunked\r\n";

    private static final String HEAD_END = "Connection: close\r\n\r\n";

    private static final String LAST_CHUNK = "0\r\n\r\n";

    private final OutputStream output;

    private final boolean chunked;

    private boolean ended;

    SocketEventStream(OutputStream output, boolean chunked) {
        this.output = output;
        this.chunked = chunked;
    }

    void open(String requestId) throws IOException {
        this.output.write(ascii(
                HEAD + RequestId.HEADER + ": " + requestId + "\r\n" + (this.chunked ? CHUNKED_HEADER : "") + HEAD_END));
        this.output.flush();
    }

    @Override
    public void data(String payload) throws IOException {
        writeLines("data: ", payload);
    }

    @Override
    public void comment(String text) throws IOException {
        writeLines(": ", text);
    }

    void end() throws IOException {
        if (this.ended) {
            return;
        }
        this.ended = true;
        if (this.chunked) {
            this.output.write(ascii(LAST_CHUNK));
            this.output.flush();
        }
    }

    void abort() {
        this.ended = true;
    }

    private void writeLines(String prefix, String text) throws IOException {
        if (this.ended) {
            throw new IOException("The event stream has ended");
        }
        byte[] frame = frame(prefix, text).getBytes(StandardCharsets.UTF_8);
        if (this.chunked) {
            ByteArrayOutputStream chunk = new ByteArrayOutputStream();
            chunk.write(ascii(Integer.toHexString(frame.length) + "\r\n"));
            chunk.write(frame);
            chunk.write(ascii("\r\n"));
            this.output.write(chunk.toByteArray());
        } else {
            this.output.write(frame);
        }
        this.output.flush();
    }

    private static String frame(String prefix, String text) {
        StringBuilder frame = new StringBuilder();
        for (String line : LINE_BREAK.split(text, -1)) {
            frame.append(prefix).append(line).append('\n');
        }
        return frame.append('\n').toString();
    }

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

}
