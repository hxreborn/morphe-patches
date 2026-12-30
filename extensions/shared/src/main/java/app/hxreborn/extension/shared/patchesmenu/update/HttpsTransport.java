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
package app.hxreborn.extension.shared.patchesmenu.update;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import javax.net.ssl.HttpsURLConnection;

final class HttpsTransport implements Transport {

    private static final String HTTPS_PREFIX = "https://";

    private static final String USER_AGENT = "hxreborn-patches-update-check";

    private static final String ACCEPT = "text/plain, application/json, text/markdown";

    private static final String FORM_USER_AGENT = "hxreborn-patches";

    private static final String FORM_CONTENT_TYPE = "application/x-www-form-urlencoded; charset=utf-8";

    private static final int TIMEOUT_MS = 10000;

    private static final int FORM_CONNECT_TIMEOUT_MS = 2000;

    private static final int REACHABLE_TIMEOUT_MS = 1500;

    private static final int HTTPS_PORT = 443;

    @Override
    public TransportResponse get(String url, String etag) throws IOException {
        HttpsURLConnection connection = open(url, USER_AGENT);
        try {
            connection.setRequestProperty("Accept", ACCEPT);
            if (etag != null) {
                connection.setRequestProperty("If-None-Match", etag);
            }
            return response(connection);
        } catch (IOException ex) {
            connection.disconnect();
            throw ex;
        }
    }

    @Override
    public TransportResponse post(String url, String form) throws IOException {
        byte[] body = form.getBytes(StandardCharsets.UTF_8);
        requireReachable(url);
        HttpsURLConnection connection = open(url, FORM_USER_AGENT);
        connection.setConnectTimeout(FORM_CONNECT_TIMEOUT_MS);
        try {
            connection.setRequestProperty("Content-Type", FORM_CONTENT_TYPE);
            connection.setDoOutput(true);
            connection.setFixedLengthStreamingMode(body.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body);
            }
            return response(connection);
        } catch (IOException ex) {
            connection.disconnect();
            throw ex;
        }
    }

    private static void requireReachable(String url) throws IOException {
        URI address = URI.create(url);
        ProxySelector proxies = ProxySelector.getDefault();
        if (proxies != null && proxies.select(address).get(0).type() != Proxy.Type.DIRECT) {
            return;
        }
        IOException failure = null;
        for (InetAddress candidate : firstOfEachFamily(InetAddress.getAllByName(address.getHost()))) {
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(candidate, HTTPS_PORT), REACHABLE_TIMEOUT_MS);
                return;
            } catch (IOException ex) {
                if (failure == null || ex instanceof SocketTimeoutException) {
                    failure = ex;
                }
            }
        }
        throw failure;
    }

    static List<InetAddress> firstOfEachFamily(InetAddress[] addresses) {
        List<InetAddress> first = new ArrayList<>();
        for (InetAddress address : addresses) {
            if (first.isEmpty() || (first.size() == 1 && first.get(0).getClass() != address.getClass())) {
                first.add(address);
            }
        }
        return first;
    }

    private static HttpsURLConnection open(String url, String userAgent) throws IOException {
        if (!url.startsWith(HTTPS_PREFIX)) {
            throw new IOException("Request URL is not HTTPS");
        }
        HttpsURLConnection connection = (HttpsURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("User-Agent", userAgent);
        return connection;
    }

    private static TransportResponse response(HttpsURLConnection connection) throws IOException {
        int status = connection.getResponseCode();
        InputStream body = (status == HttpURLConnection.HTTP_OK) ? connection.getInputStream() : null;
        return new TransportResponse(status, connection.getContentType(), connection.getHeaderField("ETag"),
                parseRetryAfter(connection.getHeaderField("Retry-After")), body, connection::disconnect);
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
