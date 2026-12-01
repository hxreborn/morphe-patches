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
package app.hxreborn.extension.pepper.auth;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public final class OAuthSigner {

    private static final String SIGNATURE_METHOD = "HMAC-SHA1";

    private static final String MAC_ALGORITHM = "HmacSHA1";

    private static final String VERSION = "1.0";

    private OAuthSigner() {
    }

    public static String authorizationHeader(String method, String baseUrl, Map<String, String> parameters,
            String consumerKey, String consumerSecret, String token, String tokenSecret, String nonce,
            String timestamp) {
        TreeMap<String, String> oauthParameters = new TreeMap<>();
        oauthParameters.put("oauth_consumer_key", consumerKey);
        oauthParameters.put("oauth_nonce", nonce);
        oauthParameters.put("oauth_signature_method", SIGNATURE_METHOD);
        oauthParameters.put("oauth_timestamp", timestamp);
        oauthParameters.put("oauth_version", VERSION);
        if (token != null) {
            oauthParameters.put("oauth_token", token);
        }
        oauthParameters.put("oauth_signature",
                signature(method, baseUrl, parameters, oauthParameters, consumerSecret, tokenSecret));
        StringBuilder header = new StringBuilder("OAuth ");
        boolean first = true;
        for (Map.Entry<String, String> entry : oauthParameters.entrySet()) {
            if (!first) {
                header.append(", ");
            }
            first = false;
            header.append(entry.getKey()).append("=\"").append(percentEncode(entry.getValue())).append('"');
        }
        return header.toString();
    }

    static String signature(String method, String baseUrl, Map<String, String> parameters,
            Map<String, String> oauthParameters, String consumerSecret, String tokenSecret) {
        Map<String, String> all = new HashMap<>(parameters);
        all.putAll(oauthParameters);
        String base = method.toUpperCase(Locale.ROOT) + '&' + percentEncode(baseUrl) + '&'
                + percentEncode(normalize(all));
        String key = percentEncode(consumerSecret) + '&' + ((tokenSecret != null) ? percentEncode(tokenSecret) : "");
        return Hmac.base64(MAC_ALGORITHM, key, base);
    }

    public static String normalize(Map<String, String> parameters) {
        TreeMap<String, String> encoded = new TreeMap<>();
        for (Map.Entry<String, String> entry : parameters.entrySet()) {
            encoded.put(percentEncode(entry.getKey()), percentEncode(entry.getValue()));
        }
        StringBuilder normalized = new StringBuilder();
        for (Map.Entry<String, String> entry : encoded.entrySet()) {
            if (normalized.length() > 0) {
                normalized.append('&');
            }
            normalized.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return normalized.toString();
    }

    static String percentEncode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20").replace("*", "%2A").replace("%7E", "~");
        } catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException("UTF-8 is unavailable", ex);
        }
    }

}
