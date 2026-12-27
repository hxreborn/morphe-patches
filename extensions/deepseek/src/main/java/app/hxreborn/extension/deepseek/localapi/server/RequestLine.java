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

final class RequestLine {

    private static final String VERSION_PREFIX = "HTTP/";

    private static final String VERSION_1_0 = "HTTP/1.0";

    private static final String VERSION_1_1 = "HTTP/1.1";

    private static final char FIRST_VISIBLE = '!';

    private static final char LAST_VISIBLE = '~';

    final String method;

    final String path;

    final boolean http10;

    private RequestLine(String method, String path, boolean http10) {
        this.method = method;
        this.path = path;
        this.http10 = http10;
    }

    static RequestLine parse(String line) throws RequestRejectedException {
        int methodEnd = line.indexOf(' ');
        int targetEnd = line.lastIndexOf(' ');
        if (methodEnd < 0 || methodEnd == targetEnd) {
            throw RequestRejectedException.malformed("The request line is malformed");
        }
        String method = line.substring(0, methodEnd);
        String target = line.substring(methodEnd + 1, targetEnd);
        String version = line.substring(targetEnd + 1);
        if (!HttpToken.isToken(method)) {
            throw RequestRejectedException.malformed("The request method is malformed");
        }
        requireSupportedVersion(version);
        requireOriginForm(target);
        int queryStart = target.indexOf('?');
        String path = (queryStart < 0) ? target : target.substring(0, queryStart);
        return new RequestLine(method, PathDecoder.decode(path), VERSION_1_0.equals(version));
    }

    private static void requireSupportedVersion(String version) throws RequestRejectedException {
        if (!version.startsWith(VERSION_PREFIX)) {
            throw RequestRejectedException.malformed("The request line is malformed");
        }
        if (!VERSION_1_0.equals(version) && !VERSION_1_1.equals(version)) {
            throw new RequestRejectedException(HttpStatus.VERSION_NOT_SUPPORTED,
                    "Only HTTP/1.0 and HTTP/1.1 are supported");
        }
    }

    private static void requireOriginForm(String target) throws RequestRejectedException {
        if (!target.startsWith("/")) {
            throw RequestRejectedException.malformed("The request target must be a path");
        }
        for (int index = 0; index < target.length(); index++) {
            char value = target.charAt(index);
            if (value < FIRST_VISIBLE || value > LAST_VISIBLE || value == '#') {
                throw RequestRejectedException.malformed("The request target has an invalid character");
            }
        }
    }

}
