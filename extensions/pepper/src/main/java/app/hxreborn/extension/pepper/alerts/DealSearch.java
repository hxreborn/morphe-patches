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
package app.hxreborn.extension.pepper.alerts;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.pepper.auth.AtolHeader;
import app.hxreborn.extension.pepper.auth.OAuthSigner;
import app.hxreborn.extension.pepper.auth.SigningCredentials;

final class DealSearch implements DealSource {

    private static final String LOG_TAG = "hxPepper";

    private static final String API_PATH = "/rest_api/v2/";

    private static final String THREAD_ROUTE = "thread";

    private static final String JSON_FORMAT = "thread=list,group=ids,type=light,event=list,user=list,"
            + "formatted_text=html,message=with_code";

    private static final int RESULT_LIMIT = 20;

    private static final int CONNECT_TIMEOUT_MS = 15000;

    private static final int READ_TIMEOUT_MS = 20000;

    private static final int MAX_RESPONSE_BYTES = 4 * 1024 * 1024;

    private static final long MILLIS_PER_SECOND = 1000L;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final SigningCredentials credentials;

    private final String origin;

    private final String userAgent;

    DealSearch(Context context, SigningCredentials credentials, String domain) {
        this.credentials = credentials;
        this.origin = "https://" + domain;
        this.userAgent = userAgent(context);
    }

    @Override
    public List<Deal> search(LocalAlert alert) throws IOException {
        String baseUrl = this.origin + API_PATH + THREAD_ROUTE;
        Map<String, String> parameters = queryParameters(alert);
        long seconds = System.currentTimeMillis() / MILLIS_PER_SECOND;
        String nonce = Long.toString(RANDOM.nextLong() & Long.MAX_VALUE);
        String authorization = OAuthSigner.authorizationHeader("GET", baseUrl, parameters,
                this.credentials.getConsumerKey(), this.credentials.getConsumerSecret(), null, null, nonce,
                Long.toString(seconds));
        HttpURLConnection connection = (HttpURLConnection) new URL(baseUrl + "?" + encodeQuery(parameters))
            .openConnection();
        try {
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("Authorization", authorization);
            connection.setRequestProperty("X-ATOL",
                    AtolHeader.value(API_PATH + THREAD_ROUTE, seconds, this.credentials.getCloudflareSecret()));
            connection.setRequestProperty("User-Agent", this.userAgent);
            connection.setRequestProperty("Origin", this.origin);
            connection.setRequestProperty("Accept-Language", Locale.getDefault().toString());
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Pepper-JSON-Format", JSON_FORMAT);
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("Deal search returned HTTP " + status);
            }
            try {
                return DealResponse.parse(readBody(connection.getInputStream()));
            } catch (JSONException ex) {
                throw new IOException("Deal search returned a response that is not a thread list", ex);
            }
        } finally {
            connection.disconnect();
        }
    }

    static Map<String, String> queryParameters(LocalAlert alert) {
        Map<String, String> parameters = new HashMap<>();
        parameters.put("criteria", criteria(alert).toString());
        parameters.put("limit", Integer.toString(RESULT_LIMIT));
        parameters.put("history_item_needed", "false");
        return parameters;
    }

    static JSONObject criteria(LocalAlert alert) {
        try {
            JSONObject criteria = new JSONObject();
            criteria.put("query", alert.getKeyword());
            criteria.put("sort_by", "new");
            criteria.put("only_non_expired", true);
            if (alert.getMinTemperature() > 0) {
                criteria.put("min_temperature", alert.getMinTemperature());
            }
            if (alert.getMinPrice() != null) {
                criteria.put("min_price", alert.getMinPrice().intValue());
            }
            if (alert.getMaxPrice() != null) {
                criteria.put("max_price", alert.getMaxPrice().intValue());
            }
            return criteria;
        } catch (JSONException ex) {
            throw new IllegalStateException("Search criteria could not be built", ex);
        }
    }

    static String encodeQuery(Map<String, String> parameters) {
        return OAuthSigner.normalize(parameters);
    }

    static String userAgent(Context context) {
        String versionName = "";
        try {
            String installed = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
            versionName = (installed != null) ? installed : "";
        } catch (PackageManager.NameNotFoundException ex) {
            Log.w(LOG_TAG, "Package info lookup failed", ex);
        }
        float density = context.getResources().getDisplayMetrics().density;
        return context.getPackageName() + " ANDROID [v" + versionName + "] [" + Build.VERSION.SDK_INT + " | "
                + Build.MODEL + "] [@" + density + "x]";
    }

    static String readBody(InputStream stream) throws IOException {
        try {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[8192];
            int read;
            while ((read = stream.read(chunk)) != -1) {
                buffer.write(chunk, 0, read);
                if (buffer.size() > MAX_RESPONSE_BYTES) {
                    throw new IOException("Response is too large");
                }
            }
            return buffer.toString("UTF-8");
        } finally {
            stream.close();
        }
    }

}
