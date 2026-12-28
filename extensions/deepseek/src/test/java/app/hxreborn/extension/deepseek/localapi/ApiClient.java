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
package app.hxreborn.extension.deepseek.localapi;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;

final class ApiClient {

    private static final int TIMEOUT_MS = 10_000;

    private static final int FIRST_ERROR_STATUS = 400;

    private final int port;

    private final String key;

    ApiClient(int port, String key) {
        this.port = port;
        this.key = key;
    }

    ApiAnswer get(String path) throws IOException {
        return read(open(path));
    }

    ApiAnswer post(String path, String body) throws IOException {
        return read(send(path, body));
    }

    BufferedReader stream(String path, String body) throws IOException {
        return reader(send(path, body).getInputStream());
    }

    private HttpURLConnection send(String path, String body) throws IOException {
        HttpURLConnection connection = open(path);
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);
        try (OutputStream output = connection.getOutputStream()) {
            output.write(body.getBytes(StandardCharsets.UTF_8));
        }
        return connection;
    }

    private HttpURLConnection open(String path) throws IOException {
        URI address = URI.create("http://127.0.0.1:" + this.port + path);
        HttpURLConnection connection = (HttpURLConnection) address.toURL().openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        if (this.key != null) {
            connection.setRequestProperty("Authorization", "Bearer " + this.key);
        }
        return connection;
    }

    private static ApiAnswer read(HttpURLConnection connection) throws IOException {
        int status = connection.getResponseCode();
        InputStream source = (status >= FIRST_ERROR_STATUS) ? connection.getErrorStream() : connection.getInputStream();
        StringBuilder body = new StringBuilder();
        try (BufferedReader lines = reader(source)) {
            String line = lines.readLine();
            while (line != null) {
                body.append(line).append('\n');
                line = lines.readLine();
            }
        }
        return new ApiAnswer(status, connection.getHeaderField("Retry-After"), body.toString());
    }

    private static BufferedReader reader(InputStream source) {
        return new BufferedReader(new InputStreamReader(source, StandardCharsets.UTF_8));
    }

}
