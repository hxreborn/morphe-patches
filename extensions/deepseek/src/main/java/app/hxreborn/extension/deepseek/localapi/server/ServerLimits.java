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

public final class ServerLimits {

    private static final int DEFAULT_OPEN_CONNECTIONS = 8;

    private static final int DEFAULT_HEADER_BYTES = 16 * 1024;

    private static final int DEFAULT_BODY_BYTES = 8 * 1024 * 1024;

    private static final int DEFAULT_REQUEST_MS = 15_000;

    final int openConnections;

    final int headerBytes;

    final int bodyBytes;

    final int requestMs;

    ServerLimits(int openConnections, int headerBytes, int bodyBytes, int requestMs) {
        this.openConnections = openConnections;
        this.headerBytes = headerBytes;
        this.bodyBytes = bodyBytes;
        this.requestMs = requestMs;
    }

    public static ServerLimits defaults() {
        return new ServerLimits(DEFAULT_OPEN_CONNECTIONS, DEFAULT_HEADER_BYTES, DEFAULT_BODY_BYTES, DEFAULT_REQUEST_MS);
    }

}
