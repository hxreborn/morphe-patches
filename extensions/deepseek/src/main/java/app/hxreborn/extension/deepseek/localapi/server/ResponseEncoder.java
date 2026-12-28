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

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class ResponseEncoder {

    private static final String LINE_END = "\r\n";

    private static final String CORS_PREFIX = "access-control-";

    private static final char LAST_LATIN_1 = 0xFF;

    private static final Set<String> SERVER_HEADERS = Set.of("connection", "content-length", "transfer-encoding",
            RequestId.HEADER);

    private ResponseEncoder() {
    }

    static byte[] encode(HttpResponse response, String requestId, boolean withBody) {
        StringBuilder head = new StringBuilder("HTTP/1.1 ").append(response.status)
            .append(' ')
            .append(HttpStatus.reason(response.status))
            .append(LINE_END);
        for (Map.Entry<String, String> header : response.headers.entrySet()) {
            requireAllowed(header.getKey(), header.getValue());
            head.append(header.getKey()).append(": ").append(header.getValue()).append(LINE_END);
        }
        head.append(RequestId.HEADER).append(": ").append(requestId).append(LINE_END);
        head.append("Content-Length: ").append(response.body.length).append(LINE_END);
        head.append("Connection: close").append(LINE_END).append(LINE_END);
        byte[] headBytes = head.toString().getBytes(StandardCharsets.ISO_8859_1);
        if (!withBody) {
            return headBytes;
        }
        byte[] encoded = Arrays.copyOf(headBytes, headBytes.length + response.body.length);
        System.arraycopy(response.body, 0, encoded, headBytes.length, response.body.length);
        return encoded;
    }

    private static void requireAllowed(String name, String value) {
        String lowered = name.toLowerCase(Locale.ROOT);
        if (!HttpToken.isToken(name) || SERVER_HEADERS.contains(lowered) || lowered.startsWith(CORS_PREFIX)) {
            throw new IllegalArgumentException("A response header name is not allowed");
        }
        for (int index = 0; index < value.length(); index++) {
            char next = value.charAt(index);
            if (next > LAST_LATIN_1 || !HeaderFields.isValueCharacter(next)) {
                throw new IllegalArgumentException("A response header value has an invalid character");
            }
        }
    }

}
