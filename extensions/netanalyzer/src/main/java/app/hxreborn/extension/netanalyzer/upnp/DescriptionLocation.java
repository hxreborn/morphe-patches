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
package app.hxreborn.extension.netanalyzer.upnp;

import java.net.URI;
import java.net.URISyntaxException;

final class DescriptionLocation {

    private static final String HTTP_SCHEME = "http";

    private static final int DEFAULT_HTTP_PORT = 80;

    private static final int HIGHEST_PORT = 65535;

    final String host;

    final int port;

    final String file;

    private DescriptionLocation(String host, int port, String file) {
        this.host = host;
        this.port = port;
        this.file = file;
    }

    static DescriptionLocation parse(String location) {
        final URI uri;
        try {
            uri = new URI(location);
        } catch (URISyntaxException ex) {
            return null;
        }
        if (!HTTP_SCHEME.equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getPort() > HIGHEST_PORT) {
            return null;
        }
        final int port = (uri.getPort() >= 0) ? uri.getPort() : DEFAULT_HTTP_PORT;
        final String path = (uri.getRawPath() == null || uri.getRawPath().isEmpty()) ? "/" : uri.getRawPath();
        final String file = (uri.getRawQuery() != null) ? path + "?" + uri.getRawQuery() : path;
        return new DescriptionLocation(uri.getHost(), port, file);
    }

}
