/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */

package app.hxreborn.extension.shared.patchesmenu.update;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;

final class HttpsTransport implements Transport {

    private static final String HTTPS_PREFIX = "https://";

    private static final String USER_AGENT = "hxreborn-patches-update-check";

    private static final String ACCEPT = "text/plain, application/json, text/markdown";

    private static final int TIMEOUT_MS = 10000;

    @Override
    public TransportResponse get(String url, String etag) throws IOException {
        if (!url.startsWith(HTTPS_PREFIX)) {
            throw new IOException("Update URL is not HTTPS");
        }
        HttpsURLConnection connection = (HttpsURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("User-Agent", USER_AGENT);
            connection.setRequestProperty("Accept", ACCEPT);
            if (etag != null) {
                connection.setRequestProperty("If-None-Match", etag);
            }
            int status = connection.getResponseCode();
            InputStream body = (status == HttpURLConnection.HTTP_OK) ? connection.getInputStream() : null;
            return new TransportResponse(status, connection.getContentType(), connection.getHeaderField("ETag"),
                    parseRetryAfter(connection.getHeaderField("Retry-After")), body, connection::disconnect);
        } catch (IOException ex) {
            connection.disconnect();
            throw ex;
        }
    }

    private static long parseRetryAfter(String header) {
        if (header == null) {
            return TransportResponse.NO_RETRY_AFTER;
        }
        try {
            return Long.parseLong(header.trim());
        } catch (NumberFormatException ex) {
            return TransportResponse.NO_RETRY_AFTER;
        }
    }

}
