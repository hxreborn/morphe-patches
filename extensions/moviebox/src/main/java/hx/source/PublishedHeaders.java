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
package hx.source;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import android.os.SystemClock;
import android.util.Log;
import hx.util.Logs;
import org.json.JSONException;
import org.json.JSONObject;

final class PublishedHeaders {

    static final String ADDRESS = "https://raw.githubusercontent.com/hxreborn/morphe-patches/"
            + "moviebox-headers/moviebox-headers.json";

    static final List<String> BUILT_IN = Collections.unmodifiableList(Arrays.asList("x-fetc-url: h5sec\u00a0",
            "x-fetch-thief: everyday\u00a0", "x-fetch-thief1: everyday1\u00a0"));

    private static final long REFRESH_INTERVAL_MS = 600000L;

    private static final int MAX_HEADERS = 10;

    private static final Pattern NAME = Pattern.compile("x-[a-z0-9-]{1,40}");

    private static final Pattern VALUE = Pattern.compile("[\\x20-\\x7e\\xa0]{0,200}");

    private final String address;

    private volatile List<String> latest = BUILT_IN;

    private boolean requested;

    private long requestedAtMs;

    PublishedHeaders(String address) {
        this.address = address;
    }

    List<String> latest() {
        return this.latest;
    }

    synchronized List<String> refresh() {
        long nowMs = SystemClock.elapsedRealtime();
        if (this.requested && nowMs - this.requestedAtMs < REFRESH_INTERVAL_MS) {
            return this.latest;
        }
        this.requested = true;
        this.requestedAtMs = nowMs;
        try {
            WebsiteAnswer answer = WebsiteClient.get(this.address, Collections.singletonList("Accept: */*"));
            if (answer.code != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + answer.code);
            }
            this.latest = parse(answer.body);
            Log.i(Logs.TAG, "published website headers read: " + this.latest.size());
        } catch (IOException | JSONException ex) {
            Logs.warn("published website headers not read", ex);
        }
        return this.latest;
    }

    private static List<String> parse(String body) throws IOException, JSONException {
        JSONObject published = new JSONObject(body);
        List<String> headers = new ArrayList<>();
        Iterator<String> names = published.keys();
        while (names.hasNext()) {
            String name = names.next();
            String value = published.getString(name);
            if (!NAME.matcher(name).matches() || !VALUE.matcher(value).matches()) {
                throw new IOException("published header is not allowed");
            }
            headers.add(name + ": " + value);
        }
        if (headers.isEmpty() || headers.size() > MAX_HEADERS) {
            throw new IOException(headers.size() + " published headers");
        }
        return Collections.unmodifiableList(headers);
    }

}
