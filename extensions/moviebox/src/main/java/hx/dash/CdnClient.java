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
import java.io.InterruptedIOException;
import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;
import java.net.URL;

import android.util.Log;
import hx.util.Logs;
import hx.util.Streams;

final class CdnClient {

    private static final int CONNECT_TIMEOUT_MS = 15000;

    private static final int READ_TIMEOUT_MS = 30000;

    private static final int ATTEMPTS = 5;

    private static final long RETRY_DELAY_MS = 2000L;

    private CdnClient() {
    }

    static <T> T withRetries(CdnRequest<T> request) throws IOException {
        return withRetries(request, false);
    }

    static <T> T withRetries(CdnRequest<T> request, boolean stopWhenRefused) throws IOException {
        for (int attempt = 1;; attempt++) {
            try {
                return request.send();
            } catch (IOException ex) {
                if (attempt == ATTEMPTS || isCancelled(ex) || (stopWhenRefused && isRefusal(ex))) {
                    throw ex;
                }
                TransferLog.SHARED.retry();
                Log.w(Logs.TAG, "CDN read attempt " + attempt + " of " + ATTEMPTS + " failed", ex);
                pauseBeforeRetry();
            }
        }
    }

    static byte[] fetch(String url, CdnCookies cookies) throws IOException {
        try (InputStream in = connect(url, null, cookies, null).getInputStream()) {
            return Streams.readAll(in);
        }
    }

    static HttpURLConnection connect(String url, String range, CdnCookies cookies, ReadGroup reads) throws IOException {
        return connect(url, range, cookies, null, reads, READ_TIMEOUT_MS);
    }

    static HttpURLConnection connect(String url, String range, CdnCookies cookies, String referer, ReadGroup reads,
            int readTimeoutMs) throws IOException {
        String cookie = cookies.current();
        HttpURLConnection connection = request(url, range, cookie, referer, reads, readTimeoutMs);
        if (connection.getResponseCode() == HttpURLConnection.HTTP_FORBIDDEN) {
            connection.disconnect();
            if (reads != null) {
                reads.remove(connection);
            }
            connection = request(url, range, cookies.refresh(cookie), referer, reads, readTimeoutMs);
        }
        int code = connection.getResponseCode();
        if (code != HttpURLConnection.HTTP_OK && code != HttpURLConnection.HTTP_PARTIAL) {
            connection.disconnect();
            throw new HttpStatusException(code, url);
        }
        return connection;
    }

    private static boolean isRefusal(IOException failure) {
        return failure instanceof HttpStatusException && ((HttpStatusException) failure).asksToSlowDown();
    }

    private static boolean isCancelled(IOException failure) {
        return failure instanceof InterruptedIOException && !(failure instanceof SocketTimeoutException);
    }

    static void pauseBeforeRetry() throws IOException {
        try {
            Thread.sleep(RETRY_DELAY_MS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IOException(ex);
        }
    }

    private static HttpURLConnection request(String url, String range, String cookie, String referer, ReadGroup reads,
            int readTimeoutMs) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
        connection.setReadTimeout(readTimeoutMs);
        if (cookie != null) {
            connection.setRequestProperty("Cookie", cookie);
        }
        if (referer != null) {
            connection.setRequestProperty("Referer", referer);
        }
        if (range != null) {
            connection.setRequestProperty("Range", range);
        }
        if (reads != null) {
            reads.add(connection);
        }
        return connection;
    }

}
