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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FakeTransport implements Transport {

    static final String DEV_BUNDLE = "https://raw.githubusercontent.com/hxreborn/morphe-patches/dev/patches-bundle.json";

    static final String DEV_CHANGELOG = "https://raw.githubusercontent.com/hxreborn/morphe-patches/dev/CHANGELOG.md";

    static final String MAIN_BUNDLE = "https://raw.githubusercontent.com/hxreborn/morphe-patches/main/patches-bundle.json";

    static final String MAIN_CHANGELOG = "https://raw.githubusercontent.com/hxreborn/morphe-patches/main/CHANGELOG.md";

    static final String PLAIN = "text/plain; charset=utf-8";

    public final List<String> requests = new ArrayList<>();

    private final Map<String, Deque<Object>> script = new HashMap<>();

    public void enqueue(String url, TransportResponse response) {
        queue(url).add(response);
    }

    public void enqueue(String url, IOException failure) {
        queue(url).add(failure);
    }

    @Override
    public TransportResponse get(String url, String etag) throws IOException {
        return answer(url, etag);
    }

    @Override
    public TransportResponse post(String url, String form) throws IOException {
        return answer(url, form);
    }

    private TransportResponse answer(String url, String sent) throws IOException {
        this.requests.add(url + " " + sent);
        Object next = queue(url).poll();
        if (next == null) {
            throw new AssertionError("Unexpected request " + url);
        }
        if (next instanceof IOException) {
            throw (IOException) next;
        }
        return (TransportResponse) next;
    }

    static TransportResponse bundle(String version, String etag) {
        return typed(200, PLAIN, etag, "{\"version\":\"" + version + "\",\"download_url\":\"x\"}");
    }

    public static TransportResponse typed(int status, String contentType, String etag, String body) {
        return new TransportResponse(status, contentType, etag, TransportResponse.NO_RETRY_AFTER, stream(body), null);
    }

    static TransportResponse markdown(String body) {
        return typed(200, PLAIN, null, body);
    }

    public static TransportResponse status(int status) {
        return new TransportResponse(status, null, null, TransportResponse.NO_RETRY_AFTER, null, null);
    }

    public static TransportResponse status(int status, long retryAfterSeconds) {
        return new TransportResponse(status, null, null, retryAfterSeconds, null, null);
    }

    static TransportResponse withBody(int status, String contentType, InputStream body) {
        return new TransportResponse(status, contentType, null, TransportResponse.NO_RETRY_AFTER, body, null);
    }

    static InputStream stream(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    private Deque<Object> queue(String url) {
        Deque<Object> queue = this.script.get(url);
        if (queue == null) {
            queue = new ArrayDeque<>();
            this.script.put(url, queue);
        }
        return queue;
    }

}
