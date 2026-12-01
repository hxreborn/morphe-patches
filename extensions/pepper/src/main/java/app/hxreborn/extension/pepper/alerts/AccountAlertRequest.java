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

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.Locale;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.pepper.auth.AccountToken;
import app.hxreborn.extension.pepper.auth.AtolHeader;
import app.hxreborn.extension.pepper.auth.OAuthSigner;
import app.hxreborn.extension.pepper.auth.SigningCredentials;

final class AccountAlertRequest {

    private static final String GRAPHQL_PATH = "/graphql";

    private static final String OPERATION_NAME = "subscribeOrUpdateKeywordAlert";

    private static final int CONNECT_TIMEOUT_MS = 15000;

    private static final int READ_TIMEOUT_MS = 20000;

    private static final long MILLIS_PER_SECOND = 1000L;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final SigningCredentials credentials;

    private final AccountToken token;

    private final String origin;

    private final String userAgent;

    AccountAlertRequest(Context context, SigningCredentials credentials, AccountToken token, String domain) {
        this.credentials = credentials;
        this.token = token;
        this.origin = "https://" + domain;
        this.userAgent = DealSearch.userAgent(context);
    }

    boolean add(LocalAlert alert) throws IOException {
        String url = this.origin + GRAPHQL_PATH;
        long seconds = System.currentTimeMillis() / MILLIS_PER_SECOND;
        String nonce = Long.toString(RANDOM.nextLong() & Long.MAX_VALUE);
        String authorization = OAuthSigner.authorizationHeader("POST", url, Collections.<String, String>emptyMap(),
                this.credentials.getConsumerKey(), this.credentials.getConsumerSecret(), this.token.getToken(),
                this.token.getSecret(), nonce, Long.toString(seconds));
        byte[] body = requestBody(LocalAlerts.keywordAlertMutation(), alert).toString()
            .getBytes(StandardCharsets.UTF_8);
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Authorization", authorization);
            connection.setRequestProperty("X-ATOL",
                    AtolHeader.value(GRAPHQL_PATH, seconds, this.credentials.getCloudflareSecret()));
            connection.setRequestProperty("User-Agent", this.userAgent);
            connection.setRequestProperty("Origin", this.origin);
            connection.setRequestProperty("Accept-Language", Locale.getDefault().toString());
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json");
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body);
            }
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("Keyword alert request returned HTTP " + status);
            }
            return confirmsKeyword(DealSearch.readBody(connection.getInputStream()), alert);
        } finally {
            connection.disconnect();
        }
    }

    static JSONObject requestBody(String document, LocalAlert alert) {
        try {
            JSONObject input = new JSONObject();
            input.put("keyword", alert.getKeyword());
            if (alert.getMinTemperature() > 0) {
                input.put("temperature", alert.getMinTemperature());
            }
            if (alert.getMinPrice() != null) {
                input.put("minPrice", alert.getMinPrice().intValue());
            }
            if (alert.getMaxPrice() != null) {
                input.put("maxPrice", alert.getMaxPrice().intValue());
            }
            JSONObject body = new JSONObject();
            body.put("operationName", OPERATION_NAME);
            body.put("query", document);
            body.put("variables", new JSONObject().put("input", input));
            return body;
        } catch (JSONException ex) {
            throw new IllegalStateException("Keyword alert request could not be built", ex);
        }
    }

    static boolean confirmsKeyword(String response, LocalAlert alert) throws IOException {
        try {
            JSONObject root = new JSONObject(response);
            if (root.has("errors")) {
                return false;
            }
            JSONObject data = root.optJSONObject("data");
            JSONObject result = (data != null) ? data.optJSONObject(OPERATION_NAME) : null;
            JSONObject subscriptions = (result != null) ? result.optJSONObject("userKeywordSubscriptionsV2") : null;
            JSONArray items = (subscriptions != null) ? subscriptions.optJSONArray("subscriptions") : null;
            if (items == null) {
                return false;
            }
            for (int index = 0; index < items.length(); index++) {
                JSONObject item = items.optJSONObject(index);
                if (item != null && alert.normalizedKeyword()
                    .equals(item.optString("keyword").trim().toLowerCase(Locale.ROOT))) {
                    return true;
                }
            }
            return false;
        } catch (JSONException ex) {
            throw new IOException("Keyword alert response is not JSON", ex);
        }
    }

}
