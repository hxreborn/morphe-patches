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

import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

final class HeaderFields {

    private static final int MAX_FIELDS = 100;

    private static final char DELETE = 0x7F;

    private final Map<String, String> values = new TreeMap<>();

    private int count;

    void add(String line) throws RequestRejectedException {
        this.count++;
        if (this.count > MAX_FIELDS) {
            throw new RequestRejectedException(HttpStatus.HEADERS_TOO_LARGE, "The request has too many headers");
        }
        int colon = line.indexOf(':');
        if (colon < 0 || !HttpToken.isToken(line.substring(0, colon))) {
            throw RequestRejectedException.malformed("A header name is malformed");
        }
        String name = line.substring(0, colon).toLowerCase(Locale.ROOT);
        String value = trimmedValue(line, colon + 1);
        String earlier = this.values.get(name);
        this.values.put(name, (earlier != null) ? earlier + ", " + value : value);
    }

    String value(String lowerCaseName) {
        return this.values.get(lowerCaseName);
    }

    Map<String, String> values() {
        return this.values;
    }

    static boolean isValueCharacter(char value) {
        return value == '\t' || (value >= ' ' && value != DELETE);
    }

    private static String trimmedValue(String line, int start) throws RequestRejectedException {
        for (int index = start; index < line.length(); index++) {
            if (!isValueCharacter(line.charAt(index))) {
                throw RequestRejectedException.malformed("A header value has an invalid character");
            }
        }
        return line.substring(start).trim();
    }

}
