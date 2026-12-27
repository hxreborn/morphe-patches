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

import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.concurrent.TimeUnit;

final class RequestInput {

    static final int LINE_END_BYTES = 2;

    private static final int BUFFER_BYTES = 8 * 1024;

    private static final int BYTE_MASK = 0xFF;

    private final Socket socket;

    private final InputStream source;

    private final long deadlineNanos;

    private final byte[] buffer = new byte[BUFFER_BYTES];

    private int position;

    private int filled;

    RequestInput(Socket socket, int timeLimitMs) throws IOException {
        this.socket = socket;
        this.source = socket.getInputStream();
        this.deadlineNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeLimitMs);
    }

    boolean awaitMore() throws IOException {
        if (this.position < this.filled) {
            return true;
        }
        long remainingNanos = this.deadlineNanos - System.nanoTime();
        if (remainingNanos <= 0) {
            throw tooSlow();
        }
        this.socket.setSoTimeout((int) TimeUnit.NANOSECONDS.toMillis(remainingNanos) + 1);
        try {
            this.filled = this.source.read(this.buffer, 0, BUFFER_BYTES);
        } catch (SocketTimeoutException ex) {
            throw tooSlow();
        }
        this.position = 0;
        return this.filled > 0;
    }

    int read(byte[] target, int offset, int length) throws IOException {
        requireMore();
        int count = Math.min(length, this.filled - this.position);
        System.arraycopy(this.buffer, this.position, target, offset, count);
        this.position += count;
        return count;
    }

    String readLine(int limitBytes, int overflowStatus) throws IOException {
        StringBuilder line = new StringBuilder();
        while (true) {
            char next = readCharacter();
            if (next == '\r') {
                requireLineFeed();
                return line.toString();
            }
            if (next == '\n') {
                throw RequestRejectedException.malformed("A line must end with CRLF");
            }
            if (line.length() + LINE_END_BYTES >= limitBytes) {
                throw new RequestRejectedException(overflowStatus, "A request line or header is too long");
            }
            line.append(next);
        }
    }

    void requireLineFeed() throws IOException {
        if (readCharacter() != '\n') {
            throw RequestRejectedException.malformed("A line must end with CRLF");
        }
    }

    char readCharacter() throws IOException {
        requireMore();
        char next = (char) (this.buffer[this.position] & BYTE_MASK);
        this.position++;
        return next;
    }

    private void requireMore() throws IOException {
        if (!awaitMore()) {
            throw RequestRejectedException.malformed("The request ended early");
        }
    }

    private static RequestRejectedException tooSlow() {
        return new RequestRejectedException(HttpStatus.REQUEST_TIMEOUT, "The request took too long to arrive");
    }

}
