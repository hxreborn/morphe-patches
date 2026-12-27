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
package app.hxreborn.extension.deepseek.localapi.access;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.hxreborn.extension.deepseek.localapi.server.HttpRequest;

public final class AccessGate {

    private static final Pattern LOCAL_HOST = Pattern.compile("(?:127\\.0\\.0\\.1|localhost)(?::([1-9][0-9]{0,4}))?");

    private static final int HIGHEST_PORT = 65535;

    private static final String BEARER_PREFIX = "Bearer ";

    private static final String DIGEST_ALGORITHM = "SHA-256";

    private final ApiKeySource keys;

    public AccessGate(ApiKeySource keys) {
        this.keys = keys;
    }

    public AccessDecision check(HttpRequest request) {
        if (!isLocalHost(request.header("Host"))) {
            return AccessDecision.FOREIGN_HOST;
        }
        if (request.header("Origin") != null || "OPTIONS".equalsIgnoreCase(request.method)) {
            return AccessDecision.CROSS_ORIGIN;
        }
        return checkKey(bearerKey(request.header("Authorization")), request.header("x-api-key"));
    }

    private static boolean isLocalHost(String host) {
        if (host == null) {
            return false;
        }
        Matcher authority = LOCAL_HOST.matcher(host.toLowerCase(Locale.ROOT));
        if (!authority.matches()) {
            return false;
        }
        String port = authority.group(1);
        return port == null || Integer.parseInt(port) <= HIGHEST_PORT;
    }

    private AccessDecision checkKey(String bearerKey, String headerKey) {
        if (isNullOrEmpty(bearerKey) && isNullOrEmpty(headerKey)) {
            return AccessDecision.MISSING_KEY;
        }
        String storedKey = this.keys.currentKey();
        if (isNullOrEmpty(storedKey)) {
            return AccessDecision.WRONG_KEY;
        }
        byte[] storedDigest = digest(storedKey);
        boolean bearerAccepted = bearerKey == null || MessageDigest.isEqual(storedDigest, digest(bearerKey));
        boolean headerAccepted = headerKey == null || MessageDigest.isEqual(storedDigest, digest(headerKey));
        return (bearerAccepted && headerAccepted) ? AccessDecision.ALLOWED : AccessDecision.WRONG_KEY;
    }

    private static String bearerKey(String authorization) {
        if (authorization == null) {
            return null;
        }
        if (!authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            return "";
        }
        int start = BEARER_PREFIX.length();
        while (start < authorization.length() && authorization.charAt(start) == ' ') {
            start++;
        }
        return authorization.substring(start);
    }

    private static boolean isNullOrEmpty(String value) {
        return value == null || value.isEmpty();
    }

    private static byte[] digest(String key) {
        try {
            return MessageDigest.getInstance(DIGEST_ALGORITHM).digest(key.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }

}
