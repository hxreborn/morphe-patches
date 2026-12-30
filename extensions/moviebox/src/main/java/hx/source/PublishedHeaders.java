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

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.util.Log;
import hx.platform.InstalledApp;
import hx.util.Logs;
import org.json.JSONException;
import org.json.JSONObject;

final class PublishedHeaders {

    static final String ADDRESS = "https://raw.githubusercontent.com/hxreborn/morphe-patches/"
            + "moviebox-headers/moviebox-headers.json";

    static final List<String> BUILT_IN = Collections.unmodifiableList(Arrays.asList("x-fetc-url: h5sec\u00a0",
            "x-fetch-thief: everyday\u00a0", "x-fetch-thief1: everyday1\u00a0", "x-play-query: seep=all"));

    static final String PREFERENCES = "hx_website_headers";

    static final String ACCEPTED = "accepted";

    static final String REPLACED_BUILT_IN = "replaced_built_in";

    private static final String NAME_END = ": ";

    private static final String PLAY_QUERY = "x-play-query";

    private static final String PLAY_QUERY_START = PLAY_QUERY + NAME_END;

    private static final long REFRESH_INTERVAL_MS = 600000L;

    private static final int MAX_HEADERS = 10;

    private static final Pattern NAME = Pattern.compile("x-[a-z0-9-]{1,40}");

    private static final Pattern VALUE = Pattern.compile("[\\x20-\\x7e\\xa0]{0,200}");

    private static final Pattern QUERY = Pattern.compile("[\\w.%=&-]{1,200}");

    private final String address;

    private volatile List<String> published;

    private volatile List<String> saved;

    private boolean requested;

    private long requestedAtMs;

    PublishedHeaders(String address) {
        this.address = address;
    }

    List<String> latest() {
        List<String> current = this.published;
        return (current != null) ? current : saved();
    }

    synchronized List<String> refresh() {
        long nowMs = SystemClock.elapsedRealtime();
        if (this.requested && nowMs - this.requestedAtMs < REFRESH_INTERVAL_MS) {
            return latest();
        }
        this.requested = true;
        this.requestedAtMs = nowMs;
        try {
            WebsiteAnswer answer = WebsiteClient.get(this.address, Collections.singletonList("Accept: */*"));
            if (answer.code != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + answer.code);
            }
            this.published = parse(answer.body);
            Log.i(Logs.TAG, "published website headers read: " + this.published.size());
        } catch (IOException | JSONException ex) {
            Logs.warn("published website headers not read", ex);
        }
        return latest();
    }

    void saveAccepted(List<String> headers) {
        if (!headers.equals(latest()) || headers.equals(saved())) {
            return;
        }
        try {
            preferences().edit()
                .putString(ACCEPTED, toJson(headers))
                .putString(REPLACED_BUILT_IN, BUILT_IN.toString())
                .apply();
            this.saved = headers;
            Log.i(Logs.TAG, "accepted website headers saved: " + headers.size());
        } catch (ReflectiveOperationException | JSONException ex) {
            Logs.warn("accepted website headers not saved", ex);
        }
    }

    static List<String> withoutPlayQuery(List<String> headers) {
        List<String> sent = new ArrayList<>();
        for (String header : headers) {
            if (!header.startsWith(PLAY_QUERY_START)) {
                sent.add(header);
            }
        }
        return sent;
    }

    static String playQueryIn(List<String> headers) {
        for (String header : headers) {
            if (header.startsWith(PLAY_QUERY_START)) {
                return "&" + header.substring(PLAY_QUERY_START.length());
            }
        }
        return "";
    }

    private List<String> saved() {
        if (this.saved == null) {
            this.saved = readSaved();
        }
        return this.saved;
    }

    private static List<String> readSaved() {
        try {
            SharedPreferences preferences = preferences();
            String accepted = preferences.getString(ACCEPTED, null);
            if (accepted != null && BUILT_IN.toString().equals(preferences.getString(REPLACED_BUILT_IN, null))) {
                List<String> headers = parse(accepted);
                Log.i(Logs.TAG, "saved website headers used: " + headers.size());
                return headers;
            }
        } catch (ReflectiveOperationException | IOException | JSONException ex) {
            Logs.warn("saved website headers not used", ex);
        }
        return BUILT_IN;
    }

    private static SharedPreferences preferences() throws ReflectiveOperationException {
        return InstalledApp.context().getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    private static String toJson(List<String> headers) throws JSONException {
        JSONObject json = new JSONObject();
        for (String header : headers) {
            int nameEnd = header.indexOf(NAME_END);
            json.put(header.substring(0, nameEnd), header.substring(nameEnd + NAME_END.length()));
        }
        return json.toString();
    }

    private static List<String> parse(String body) throws IOException, JSONException {
        JSONObject published = new JSONObject(body);
        List<String> headers = new ArrayList<>();
        Iterator<String> names = published.keys();
        while (names.hasNext()) {
            String name = names.next();
            String value = published.getString(name);
            Pattern allowed = PLAY_QUERY.equals(name) ? QUERY : VALUE;
            if (!NAME.matcher(name).matches() || !allowed.matcher(value).matches()) {
                throw new IOException("published header is not allowed");
            }
            headers.add(name + NAME_END + value);
        }
        if (headers.isEmpty() || headers.size() > MAX_HEADERS) {
            throw new IOException(headers.size() + " published headers");
        }
        return Collections.unmodifiableList(headers);
    }

}
