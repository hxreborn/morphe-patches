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
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public final class HttpRequest {

    public final String method;

    public final String path;

    public final byte[] body;

    private final Map<String, String> headers;

    public HttpRequest(String method, String path, Map<String, String> headers, byte[] body) {
        this.method = method;
        this.path = path;
        Map<String, String> lowered = new TreeMap<>();
        for (Map.Entry<String, String> header : headers.entrySet()) {
            lowered.put(header.getKey().toLowerCase(Locale.ROOT), header.getValue());
        }
        this.headers = Collections.unmodifiableMap(lowered);
        this.body = body;
    }

    public String header(String name) {
        return this.headers.get(name.toLowerCase(Locale.ROOT));
    }

    public String bodyText() {
        return new String(this.body, StandardCharsets.UTF_8);
    }

}
