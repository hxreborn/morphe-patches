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
import java.util.Arrays;

final class BodyReader {

    private static final int FIRST_BUFFER_BYTES = 8 * 1024;

    private static final int CHUNK_LINE_BYTES = 256;

    private static final int MAX_LENGTH_DIGITS = 15;

    private static final int DECIMAL_RADIX = 10;

    private static final int HEX_RADIX = 16;

    private static final int LAST_ASCII = 0x7F;

    private final RequestInput input;

    private final ServerLimits limits;

    private byte[] buffer = new byte[0];

    private int size;

    BodyReader(RequestInput input, ServerLimits limits) {
        this.input = input;
        this.limits = limits;
    }

    int declaredLength(String contentLength) throws RequestRejectedException {
        String[] lengths = contentLength.split(",", -1);
        String first = lengths[0].trim();
        for (String length : lengths) {
            if (!first.equals(length.trim())) {
                throw RequestRejectedException.malformed("The Content-Length headers differ");
            }
        }
        return boundedLength(first, DECIMAL_RADIX);
    }

    byte[] readFixed(int length) throws IOException {
        receive(length, length);
        return this.buffer;
    }

    byte[] readChunked() throws IOException {
        int chunkBytes = nextChunkLength();
        while (chunkBytes > 0) {
            receive(chunkBytes, this.limits.bodyBytes);
            if (this.input.readCharacter() != '\r') {
                throw RequestRejectedException.malformed("A chunk is longer than its size");
            }
            this.input.requireLineFeed();
            chunkBytes = nextChunkLength();
        }
        skipTrailers();
        return Arrays.copyOf(this.buffer, this.size);
    }

    private int nextChunkLength() throws IOException {
        String line = this.input.readLine(CHUNK_LINE_BYTES, HttpStatus.BAD_REQUEST);
        int extension = line.indexOf(';');
        return boundedLength((extension < 0) ? line : line.substring(0, extension), HEX_RADIX);
    }

    private int boundedLength(String digits, int radix) throws RequestRejectedException {
        for (int index = 0; index < digits.length(); index++) {
            char digit = digits.charAt(index);
            if (digit > LAST_ASCII || Character.digit(digit, radix) < 0) {
                throw RequestRejectedException.malformed("The body length is malformed");
            }
        }
        if (digits.isEmpty()) {
            throw RequestRejectedException.malformed("The body length is malformed");
        }
        if (digits.length() > MAX_LENGTH_DIGITS || Long.parseLong(digits, radix) > this.limits.bodyBytes - this.size) {
            throw new RequestRejectedException(HttpStatus.CONTENT_TOO_LARGE, "The request body is too large");
        }
        return Integer.parseInt(digits, radix);
    }

    private void receive(int length, int capacityLimit) throws IOException {
        int end = this.size + length;
        while (this.size < end) {
            if (this.size == this.buffer.length) {
                long doubled = Math.max(FIRST_BUFFER_BYTES, 2L * this.buffer.length);
                this.buffer = Arrays.copyOf(this.buffer, (int) Math.min(doubled, capacityLimit));
            }
            this.size += this.input.read(this.buffer, this.size, Math.min(end, this.buffer.length) - this.size);
        }
    }

    private void skipTrailers() throws IOException {
        HeaderLines trailers = new HeaderLines(this.input, this.limits.headerBytes);
        String line = trailers.next();
        while (!line.isEmpty()) {
            line = trailers.next();
        }
    }

}
