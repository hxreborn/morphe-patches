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

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

final class FakeResponse implements HostResponse {

    private static final int OK = 200;

    private final int status;

    private final String contentType;

    private final InputStream body;

    private FakeResponse(int status, String contentType, InputStream body) {
        this.status = status;
        this.contentType = contentType;
        this.body = body;
    }

    static FakeResponse json(String text) {
        return new FakeResponse(OK, "application/json", bytes(text));
    }

    static FakeResponse status(int status) {
        return new FakeResponse(status, "text/html", bytes("<html>private</html>"));
    }

    static FakeResponse stream(String text) {
        return stream(bytes(text));
    }

    static FakeResponse stream(InputStream body) {
        return new FakeResponse(OK, "text/event-stream; charset=utf-8", body);
    }

    @Override
    public int status() {
        return this.status;
    }

    @Override
    public String header(String name) {
        return "Content-Type".equals(name) ? this.contentType : null;
    }

    @Override
    public InputStream body() {
        return this.body;
    }

    private static InputStream bytes(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

}
