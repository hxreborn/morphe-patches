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
package app.hxreborn.extension.showly.backup;

import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.shared.streams.Streams;

final class TraktClient implements TitleSource {

    private static final String BASE_URL = "https://api.trakt.tv/";

    private static final String API_VERSION = "2";

    private static final int TIMEOUT_MS = 20_000;

    private static final int TOO_MANY_REQUESTS = 429;

    private static final int ATTEMPTS = 4;

    private static final int DEFAULT_RETRY_SECONDS = 5;

    private static final int RECONNECT_SECONDS = 3;

    private static final int LONGEST_RETRY_SECONDS = 300;

    private final String baseUrl;

    private final TraktPause pause;

    private boolean reached;

    TraktClient(TraktPause pause) {
        this(BASE_URL, pause);
    }

    TraktClient(String baseUrl, TraktPause pause) {
        this.baseUrl = baseUrl;
        this.pause = pause;
    }

    static String clientId() {
        return "";
    }

    @Override
    public JSONObject show(long id) throws IOException, JSONException {
        String body = get("shows/" + id + "?extended=full");
        return (body != null) ? new JSONObject(body) : null;
    }

    @Override
    public JSONArray seasons(long showId) throws IOException, JSONException {
        String body = get("shows/" + showId + "/seasons?extended=full,episodes");
        return (body != null) ? new JSONArray(body) : null;
    }

    @Override
    public JSONObject movie(long id) throws IOException, JSONException {
        String body = get("movies/" + id + "?extended=full");
        return (body != null) ? new JSONObject(body) : null;
    }

    private String get(String path) throws IOException {
        for (int attempt = 1;; attempt++) {
            int retrySeconds = RECONNECT_SECONDS;
            try {
                HttpURLConnection connection = open(path);
                int status = connection.getResponseCode();
                if (status == HttpURLConnection.HTTP_OK) {
                    String text = readText(connection);
                    this.reached = true;
                    return text;
                }
                retrySeconds = connection.getHeaderFieldInt("Retry-After", DEFAULT_RETRY_SECONDS);
                connection.disconnect();
                if (status == HttpURLConnection.HTTP_NOT_FOUND) {
                    return null;
                }
                boolean busy = status == TOO_MANY_REQUESTS || status >= HttpURLConnection.HTTP_INTERNAL_ERROR;
                if (!busy || attempt == ATTEMPTS) {
                    throw new TraktUnavailableException(status, busy);
                }
            } catch (TraktUnavailableException ex) {
                throw ex;
            } catch (IOException ex) {
                if (!this.reached || attempt == ATTEMPTS) {
                    throw ex;
                }
            }
            pause(Math.min(retrySeconds, LONGEST_RETRY_SECONDS));
        }
    }

    private HttpURLConnection open(String path) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(this.baseUrl + path).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("trakt-api-key", clientId());
        connection.setRequestProperty("trakt-api-version", API_VERSION);
        return connection;
    }

    private static String readText(HttpURLConnection connection) throws IOException {
        try (InputStream input = connection.getInputStream()) {
            return new String(Streams.readAll(input), StandardCharsets.UTF_8);
        }
    }

    private void pause(int seconds) throws InterruptedIOException {
        this.pause.started(seconds);
        try {
            TimeUnit.SECONDS.sleep(seconds);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("Interrupted while waiting for Trakt");
        }
    }

}
