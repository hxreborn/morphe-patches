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
package hx.dash;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;

public final class CdnRelay implements AutoCloseable {

    private static final int BUFFER_BYTES = 1 << 16;

    private static final int READ_TIMEOUT_MS = 60000;

    public final long length;

    private final HttpURLConnection connection;

    private CdnRelay(HttpURLConnection connection, long length) {
        this.connection = connection;
        this.length = length;
    }

    public static CdnRelay open(String url, String range, CdnCookies cookies, String referer) throws IOException {
        HttpURLConnection connection = CdnClient.connect(url, range, cookies, referer, null, READ_TIMEOUT_MS);
        try {
            return new CdnRelay(connection, CdnFile.totalLength(connection, url));
        } catch (IOException ex) {
            connection.disconnect();
            throw ex;
        }
    }

    public void write(OutputStream out) throws IOException {
        try (InputStream in = this.connection.getInputStream()) {
            byte[] buffer = new byte[BUFFER_BYTES];
            for (int count = in.read(buffer); count >= 0; count = in.read(buffer)) {
                out.write(buffer, 0, count);
                out.flush();
            }
        }
    }

    @Override
    public void close() {
        this.connection.disconnect();
    }

}
