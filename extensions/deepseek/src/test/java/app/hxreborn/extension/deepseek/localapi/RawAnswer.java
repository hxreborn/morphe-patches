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
package app.hxreborn.extension.deepseek.localapi;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.json.JSONException;
import org.json.JSONObject;

final class RawAnswer {

    private static final String LINE_END = "\r\n";

    private static final String HEAD_END = "\r\n\r\n";

    private static final String DATA_FIELD = "data: ";

    private static final int HEX_RADIX = 16;

    final int status;

    final String body;

    private final String[] headLines;

    private RawAnswer(String[] headLines, String encodedBody) {
        this.headLines = headLines;
        this.status = Integer.parseInt(headLines[0].split(" ")[1]);
        this.body = "chunked".equals(header("Transfer-Encoding")) ? joinChunks(encodedBody) : encodedBody;
    }

    static RawAnswer parse(String answer) {
        int headEnd = answer.indexOf(HEAD_END);
        return new RawAnswer(answer.substring(0, headEnd).split(LINE_END),
                answer.substring(headEnd + HEAD_END.length()));
    }

    String header(String name) {
        String prefix = name.toLowerCase(Locale.ROOT) + ": ";
        for (String line : this.headLines) {
            if (line.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                return line.substring(prefix.length());
            }
        }
        return null;
    }

    JSONObject error() throws JSONException {
        return new JSONObject(this.body).getJSONObject("error");
    }

    List<String> events() {
        List<String> events = new ArrayList<>();
        for (String line : this.body.split("\n")) {
            if (line.startsWith(DATA_FIELD)) {
                events.add(line.substring(DATA_FIELD.length()));
            }
        }
        return events;
    }

    private static String joinChunks(String text) {
        byte[] encoded = text.getBytes(StandardCharsets.UTF_8);
        String bytes = new String(encoded, StandardCharsets.ISO_8859_1);
        StringBuilder joined = new StringBuilder();
        int sizeEnd = bytes.indexOf(LINE_END);
        int size = Integer.parseInt(bytes.substring(0, sizeEnd), HEX_RADIX);
        while (size > 0) {
            int start = sizeEnd + LINE_END.length();
            joined.append(bytes, start, start + size);
            int next = start + size + LINE_END.length();
            sizeEnd = bytes.indexOf(LINE_END, next);
            size = Integer.parseInt(bytes.substring(next, sizeEnd), HEX_RADIX);
        }
        return new String(joined.toString().getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
    }

}
