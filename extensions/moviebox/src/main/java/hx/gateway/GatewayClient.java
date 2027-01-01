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
package hx.gateway;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import hx.util.Streams;
import org.json.JSONException;
import org.json.JSONObject;

final class GatewayClient {

    private static final int REQUEST_TIMEOUT_MS = 5000;

    private final GatewayHeaders headers;

    private final byte[] signingKey;

    private final String visitorLoginPath;

    private final ConcurrentMap<String, String> tokens = new ConcurrentHashMap<>();

    GatewayClient(GatewayHeaders headers, byte[] signingKey, String visitorLoginPath) {
        this.headers = headers;
        this.signingKey = signingKey;
        this.visitorLoginPath = visitorLoginPath;
    }

    String get(URL url) throws IOException {
        return requestWithVisitorToken("GET", url, null);
    }

    String post(URL url, String body) throws IOException {
        return requestWithVisitorToken("POST", url, body);
    }

    private String requestWithVisitorToken(String method, URL url, String body) throws IOException {
        if (this.signingKey == null) {
            throw new IOException("no gateway signing key");
        }
        String token = visitorToken(url);
        try {
            return sendRequest(method, url, body, token);
        } catch (IOException ex) {
            this.tokens.remove(url.getAuthority(), token);
            throw ex;
        }
    }

    private String visitorToken(URL url) throws IOException {
        String token = this.tokens.get(url.getAuthority());
        if (token != null) {
            return token;
        }
        String login = sendRequest("POST", new URL(url, this.visitorLoginPath), "{}", null);
        try {
            token = new JSONObject(login).getJSONObject("data").getString("token");
        } catch (JSONException ex) {
            throw new IOException("visitor login on " + url.getHost() + " is unreadable");
        }
        this.tokens.put(url.getAuthority(), token);
        return token;
    }

    private String sendRequest(String method, URL url, String body, String token) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        try {
            connection.setConnectTimeout(REQUEST_TIMEOUT_MS);
            connection.setReadTimeout(REQUEST_TIMEOUT_MS);
            connection.setRequestMethod(method);
            addHeaders(connection, method, url.getFile(), body, token);
            if (body != null) {
                connection.setDoOutput(true);
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }
            return readSuccessful(connection, url.getHost());
        } finally {
            connection.disconnect();
        }
    }

    private void addHeaders(HttpURLConnection connection, String method, String pathAndQuery, String body, String token)
            throws IOException {
        for (Map.Entry<String, String> header : this.headers.create(this.signingKey, method, pathAndQuery, body, token)
            .entrySet()) {
            connection.setRequestProperty(header.getKey(), header.getValue());
        }
    }

    private static String readSuccessful(HttpURLConnection connection, String host) throws IOException {
        int code = connection.getResponseCode();
        if (code < HttpURLConnection.HTTP_OK || code >= HttpURLConnection.HTTP_MULT_CHOICE) {
            throw new IOException("HTTP " + code + " from " + host);
        }
        try (InputStream in = connection.getInputStream()) {
            return new String(Streams.readAll(in), StandardCharsets.UTF_8);
        }
    }

}
