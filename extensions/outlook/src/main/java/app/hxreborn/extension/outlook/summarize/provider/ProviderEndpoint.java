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
package app.hxreborn.extension.outlook.summarize.provider;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.regex.Pattern;

public final class ProviderEndpoint {

    public static final String HTTP = "http";

    static final String HTTPS = "https";

    private static final String COMPLETIONS_PATH = "/chat/completions";

    private static final String MODELS_PATH = "/models";

    private static final String SCHEME_SEPARATOR = "://";

    private static final int HTTP_DEFAULT_PORT = 80;

    private static final int HTTPS_DEFAULT_PORT = 443;

    private static final int MAX_PORT = 65_535;

    private static final int IPV4_LENGTH = 4;

    private static final int IPV6_LENGTH = 16;

    private static final int BYTE_MASK = 0xFF;

    private static final int LOOPBACK_FIRST_OCTET = 127;

    private static final int PRIVATE_10_FIRST_OCTET = 10;

    private static final int PRIVATE_172_FIRST_OCTET = 172;

    private static final int PRIVATE_172_SECOND_OCTET_MASK = 0xF0;

    private static final int PRIVATE_172_SECOND_OCTET = 16;

    private static final int PRIVATE_192_FIRST_OCTET = 192;

    private static final int PRIVATE_192_SECOND_OCTET = 168;

    private static final int LINK_LOCAL_FIRST_OCTET = 169;

    private static final int LINK_LOCAL_SECOND_OCTET = 254;

    private static final int SHARED_ADDRESS_FIRST_OCTET = 100;

    private static final int SHARED_ADDRESS_SECOND_OCTET_MASK = 0xC0;

    private static final int SHARED_ADDRESS_SECOND_OCTET = 64;

    private static final int UNIQUE_LOCAL_FIRST_BYTE_MASK = 0xFE;

    private static final int UNIQUE_LOCAL_FIRST_BYTE = 0xFC;

    private static final int IPV6_LINK_LOCAL_FIRST_BYTE = 0xFE;

    private static final int IPV6_LINK_LOCAL_SECOND_BYTE_MASK = 0xC0;

    private static final int IPV6_LINK_LOCAL_SECOND_BYTE = 0x80;

    private static final String OPENCODE_HOST = "opencode.ai";

    private static final Pattern IPV4_LITERAL = Pattern.compile("\\d{1,3}(\\.\\d{1,3}){3}");

    private ProviderEndpoint() {
    }

    public static String normalize(String baseUrl) {
        if (baseUrl == null) {
            return "";
        }
        String trimmed = baseUrl.trim();
        int query = trimmed.indexOf('?');
        trimmed = (query < 0) ? withoutTrailingSlashes(trimmed)
                : withoutTrailingSlashes(trimmed.substring(0, query)) + trimmed.substring(query);
        if (trimmed.isEmpty() || hasScheme(trimmed)) {
            return trimmed;
        }
        return HTTPS + SCHEME_SEPARATOR + trimmed;
    }

    public static String requestUrl(String baseUrl) {
        URI uri = parse(baseUrl);
        if (uri == null) {
            return null;
        }
        String path = basePath(uri);
        if (!path.toLowerCase(Locale.ROOT).endsWith(COMPLETIONS_PATH)) {
            path = path + COMPLETIONS_PATH;
        }
        return withPath(uri, path);
    }

    public static String modelsUrl(String baseUrl) {
        URI uri = parse(baseUrl);
        if (uri == null) {
            return null;
        }
        String path = basePath(uri);
        if (path.toLowerCase(Locale.ROOT).endsWith(COMPLETIONS_PATH)) {
            path = path.substring(0, path.length() - COMPLETIONS_PATH.length());
        }
        return withPath(uri, path + MODELS_PATH);
    }

    public static boolean hasWebScheme(String url) {
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.startsWith(HTTPS + SCHEME_SEPARATOR) || lower.startsWith(HTTP + SCHEME_SEPARATOR);
    }

    public static boolean allowsCleartext(String url) {
        URI uri = parse(url);
        if (uri == null) {
            return false;
        }
        if (!HTTP.equals(uri.getScheme().toLowerCase(Locale.ROOT))) {
            return true;
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        if (IPV4_LITERAL.matcher(host).matches()) {
            String[] octets = host.split("\\.");
            return isPrivateIpv4(Integer.parseInt(octets[0]), Integer.parseInt(octets[1]));
        }
        if (host.startsWith("[")) {
            try {
                return isPrivateAddress(InetAddress.getByName(hostForLookup(host)));
            } catch (UnknownHostException ex) {
                return false;
            }
        }
        return true;
    }

    public static boolean hasPath(String url) {
        URI uri = parse(url);
        return uri != null && !basePath(uri).isEmpty();
    }

    public static boolean endsWithCompletionsPath(String url) {
        URI uri = parse(url);
        return uri != null && basePath(uri).toLowerCase(Locale.ROOT).endsWith(COMPLETIONS_PATH);
    }

    static String origin(String baseUrl) {
        URI uri = parse(baseUrl);
        if (uri == null) {
            return null;
        }
        String scheme = uri.getScheme().toLowerCase(Locale.ROOT);
        int port = uri.getPort();
        if (port < 0) {
            port = HTTPS.equals(scheme) ? HTTPS_DEFAULT_PORT : HTTP_DEFAULT_PORT;
        }
        return scheme + SCHEME_SEPARATOR + uri.getHost().toLowerCase(Locale.ROOT) + ":" + port;
    }

    public static String host(String baseUrl) {
        URI uri = parse(baseUrl);
        if (uri == null) {
            return null;
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        return (uri.getPort() < 0) ? host : host + ":" + uri.getPort();
    }

    public static boolean isPrivateAddress(InetAddress address) {
        byte[] bytes = address.getAddress();
        if (bytes.length == IPV4_LENGTH) {
            return isPrivateIpv4(bytes[0] & BYTE_MASK, bytes[1] & BYTE_MASK);
        }
        return bytes.length == IPV6_LENGTH && isPrivateIpv6(bytes);
    }

    public static boolean isOpencode(String baseUrl) {
        URI uri = parse(baseUrl);
        if (uri == null) {
            return false;
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        return host.equals(OPENCODE_HOST) || host.endsWith("." + OPENCODE_HOST);
    }

    public static String hostForLookup(String host) {
        if (host.length() > 1 && host.charAt(0) == '[' && host.charAt(host.length() - 1) == ']') {
            return host.substring(1, host.length() - 1);
        }
        return host;
    }

    static String withoutTrailingSlashes(String url) {
        int end = url.length();
        while (end > 0 && url.charAt(end - 1) == '/') {
            end--;
        }
        return url.substring(0, end);
    }

    private static String basePath(URI uri) {
        return withoutTrailingSlashes((uri.getRawPath() != null) ? uri.getRawPath() : "");
    }

    private static String withPath(URI uri, String path) {
        String query = (uri.getRawQuery() != null) ? "?" + uri.getRawQuery() : "";
        return uri.getScheme().toLowerCase(Locale.ROOT) + SCHEME_SEPARATOR + uri.getRawAuthority() + path + query;
    }

    private static URI parse(String baseUrl) {
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            return null;
        }
        URI uri;
        try {
            uri = new URI(baseUrl.trim());
        } catch (URISyntaxException ex) {
            return null;
        }
        String scheme = uri.getScheme();
        if (scheme == null) {
            return null;
        }
        String lowerScheme = scheme.toLowerCase(Locale.ROOT);
        if (!HTTP.equals(lowerScheme) && !HTTPS.equals(lowerScheme)) {
            return null;
        }
        if (uri.getRawUserInfo() != null || uri.getRawFragment() != null) {
            return null;
        }
        String host = uri.getHost();
        if (host == null || host.isEmpty() || uri.getPort() > MAX_PORT || uri.getPort() == 0) {
            return null;
        }
        return uri;
    }

    private static boolean hasScheme(String text) {
        int separator = text.indexOf(SCHEME_SEPARATOR);
        if (separator <= 0) {
            return false;
        }
        for (int index = 0; index < separator; index++) {
            char current = text.charAt(index);
            boolean letter = (current >= 'a' && current <= 'z') || (current >= 'A' && current <= 'Z');
            boolean other = index > 0
                    && ((current >= '0' && current <= '9') || current == '+' || current == '-' || current == '.');
            if (!letter && !other) {
                return false;
            }
        }
        return true;
    }

    private static boolean isPrivateIpv4(int first, int second) {
        return first == LOOPBACK_FIRST_OCTET || first == PRIVATE_10_FIRST_OCTET
                || (first == PRIVATE_172_FIRST_OCTET
                        && (second & PRIVATE_172_SECOND_OCTET_MASK) == PRIVATE_172_SECOND_OCTET)
                || (first == PRIVATE_192_FIRST_OCTET && second == PRIVATE_192_SECOND_OCTET)
                || (first == LINK_LOCAL_FIRST_OCTET && second == LINK_LOCAL_SECOND_OCTET)
                || (first == SHARED_ADDRESS_FIRST_OCTET
                        && (second & SHARED_ADDRESS_SECOND_OCTET_MASK) == SHARED_ADDRESS_SECOND_OCTET);
    }

    private static boolean isPrivateIpv6(byte[] bytes) {
        int first = bytes[0] & BYTE_MASK;
        int second = bytes[1] & BYTE_MASK;
        if ((first & UNIQUE_LOCAL_FIRST_BYTE_MASK) == UNIQUE_LOCAL_FIRST_BYTE || (first == IPV6_LINK_LOCAL_FIRST_BYTE
                && (second & IPV6_LINK_LOCAL_SECOND_BYTE_MASK) == IPV6_LINK_LOCAL_SECOND_BYTE)) {
            return true;
        }
        for (int index = 0; index < IPV6_LENGTH - 1; index++) {
            if (bytes[index] != 0) {
                return false;
            }
        }
        return bytes[IPV6_LENGTH - 1] == 1;
    }

}
