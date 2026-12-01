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
package app.hxreborn.extension.pepper.links;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class DealLinkUrl {

    private static final String VISIT_PATH_PREFIX = "/visit/";

    private static final String MERCHANT_URL_PARAMETER = "url";

    private static final String UTM_PREFIX = "utm_";

    private static final Set<String> AFFILIATE_PARAMETERS = Collections
        .unmodifiableSet(new HashSet<>(Arrays.asList("gclid", "gbraid", "wbraid", "dclid", "fbclid", "msclkid",
                "ttclid", "twclid", "yclid", "igshid", "mc_cid", "mc_eid", "awc", "awinmid", "awinaffid", "clickref",
                "tduid", "tdpeh", "admitad_uid", "cjevent", "cjdata", "irclickid", "irgwc", "ranmid", "raneaid",
                "ransiteid", "wmlspartner", "affiliates_ad_id", "campaign_id", "sharedid", "veh")));

    private static final Set<String> AMAZON_AFFILIATE_PARAMETERS = Collections.unmodifiableSet(new HashSet<>(Arrays
        .asList("tag", "ascsubtag", "linkcode", "linkid", "creative", "creativeasin", "camp", "ref_", "ref")));

    private DealLinkUrl() {
    }

    public static boolean isVisitLink(String url, String domains) {
        return isFirstParty(url, domains) && path(url).startsWith(VISIT_PATH_PREFIX);
    }

    public static boolean isFirstParty(String url, String domains) {
        if (!isWebUrl(url)) {
            return false;
        }
        final String host = host(url);
        for (String domain : domains.split(",")) {
            if (host.equals(domain) || host.endsWith("." + domain)) {
                return true;
            }
        }
        return false;
    }

    public static String embeddedMerchantUrl(String redirect) {
        final String query = query(redirect);
        for (String pair : query.split("&")) {
            final int separator = pair.indexOf('=');
            if (separator > 0 && MERCHANT_URL_PARAMETER.equals(pair.substring(0, separator))) {
                final String value = decode(pair.substring(separator + 1));
                return isWebUrl(value) ? value : null;
            }
        }
        return null;
    }

    public static String withoutAffiliateParameters(String url) {
        final int fragmentStart = url.indexOf('#');
        final String fragment = (fragmentStart < 0) ? "" : url.substring(fragmentStart);
        final String beforeFragment = (fragmentStart < 0) ? url : url.substring(0, fragmentStart);
        final int queryStart = beforeFragment.indexOf('?');
        if (queryStart < 0) {
            return url;
        }
        final boolean amazon = isAmazonHost(host(url));
        final StringBuilder kept = new StringBuilder();
        for (String pair : beforeFragment.substring(queryStart + 1).split("&")) {
            if (pair.isEmpty() || isAffiliateParameter(name(pair), amazon)) {
                continue;
            }
            kept.append((kept.length() == 0) ? "?" : "&").append(pair);
        }
        return beforeFragment.substring(0, queryStart) + kept + fragment;
    }

    private static boolean isAffiliateParameter(String name, boolean amazon) {
        final String lowerCaseName = name.toLowerCase(Locale.ROOT);
        return lowerCaseName.startsWith(UTM_PREFIX) || AFFILIATE_PARAMETERS.contains(lowerCaseName)
                || (amazon && AMAZON_AFFILIATE_PARAMETERS.contains(lowerCaseName));
    }

    private static boolean isAmazonHost(String host) {
        return host.startsWith("amazon.") || host.contains(".amazon.");
    }

    private static boolean isWebUrl(String url) {
        return url != null && (url.startsWith("https://") || url.startsWith("http://"));
    }

    private static String name(String pair) {
        final int separator = pair.indexOf('=');
        return (separator < 0) ? pair : pair.substring(0, separator);
    }

    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, "UTF-8");
        } catch (UnsupportedEncodingException | IllegalArgumentException ex) {
            return "";
        }
    }

    private static String authority(String url) {
        final int start = url.indexOf("://") + 3;
        int end = url.length();
        for (char delimiter : new char[] { '/', '?', '#' }) {
            final int index = url.indexOf(delimiter, start);
            if (index >= 0 && index < end) {
                end = index;
            }
        }
        return url.substring(start, end);
    }

    private static String host(String url) {
        String authority = authority(url);
        authority = authority.substring(authority.lastIndexOf('@') + 1);
        final int port = authority.indexOf(':');
        return ((port < 0) ? authority : authority.substring(0, port)).toLowerCase(Locale.ROOT);
    }

    private static String path(String url) {
        final String afterAuthority = url.substring(url.indexOf("://") + 3 + authority(url).length());
        int end = afterAuthority.length();
        for (char delimiter : new char[] { '?', '#' }) {
            final int index = afterAuthority.indexOf(delimiter);
            if (index >= 0 && index < end) {
                end = index;
            }
        }
        return afterAuthority.substring(0, end);
    }

    private static String query(String url) {
        final int start = url.indexOf('?');
        if (start < 0) {
            return "";
        }
        final int fragment = url.indexOf('#', start);
        return url.substring(start + 1, (fragment < 0) ? url.length() : fragment);
    }

}
