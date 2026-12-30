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

import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.webkit.WebSettings;
import hx.platform.InstalledApp;
import hx.util.Logs;

final class WebsiteHeaders {

    private static final String FALLBACK_BROWSER_VERSION = "159";

    private static final Pattern CHROME_VERSION = Pattern.compile("Chrome/(\\d+)");

    private static final String BROWSER_VERSION = installedBrowserVersion();

    private static final String VISITOR_ID = UUID.randomUUID().toString();

    private WebsiteHeaders() {
    }

    static List<String> required(String referer, List<String> siteHeaders) {
        List<String> headers = new ArrayList<>(Arrays.asList("Accept: application/json", "Referer: " + referer));
        headers.addAll(PublishedHeaders.withoutPlayQuery(siteHeaders));
        return headers;
    }

    static List<String> ofPlayer(URL url, URL page, List<String> siteHeaders) {
        boolean sameOrigin = url.getAuthority().equals(page.getAuthority());
        List<String> headers = required(page.toString(), siteHeaders);
        headers.addAll(Arrays.asList(
                "User-Agent: Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/"
                        + BROWSER_VERSION + ".0.0.0 Mobile Safari/537.36",
                "Accept-Language: " + languages(Locale.getDefault()),
                "sec-ch-ua: \"Chromium\";v=\"" + BROWSER_VERSION + "\", \"Not/A)Brand\";v=\"8\"",
                "sec-ch-ua-mobile: ?1", "sec-ch-ua-platform: \"Android\"", "sec-fetch-dest: empty",
                "sec-fetch-mode: cors", "sec-fetch-site: " + (sameOrigin ? "same-origin" : "cross-site"),
                "x-client-info: {\"timezone\":\"" + TimeZone.getDefault().getID() + "\"}", "x-no-high-risk-restrict: 0",
                "x-request-lang: en", "x-source: ", "x-u-aid: " + VISITOR_ID, "x-vip-restrict: 0"));
        if (!sameOrigin) {
            headers.add("Origin: " + page.getProtocol() + "://" + page.getAuthority());
        }
        return headers;
    }

    static String chromeVersionIn(String userAgent) {
        Matcher version = CHROME_VERSION.matcher(userAgent);
        return version.find() ? version.group(1) : FALLBACK_BROWSER_VERSION;
    }

    static String languages(Locale locale) {
        String tag = locale.toLanguageTag();
        String language = locale.getLanguage();
        if (tag.equals("en")) {
            return tag;
        }
        String preferred = tag.equals(language) ? tag : tag + "," + language + ";q=0.9";
        return "en".equals(language) ? preferred : preferred + ",en;q=0.8";
    }

    private static String installedBrowserVersion() {
        try {
            return chromeVersionIn(WebSettings.getDefaultUserAgent(InstalledApp.context()));
        } catch (ReflectiveOperationException | RuntimeException ex) {
            Logs.warn("installed browser version not read", ex);
            return FALLBACK_BROWSER_VERSION;
        }
    }

}
