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

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Locale;

import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class WebsiteHeadersTest {

    private static final String PAGE = "https://site.example.com/detail/abc";

    @Test
    public void namesThePageAsOriginOfARequestToAnotherHost() throws MalformedURLException {
        Assertions
            .assertThat(WebsiteHeaders.ofPlayer(new URL("https://api.example.com/play"), new URL(PAGE),
                    PublishedHeaders.BUILT_IN))
            .contains("sec-fetch-site: cross-site", "Origin: https://site.example.com", "Referer: " + PAGE);
    }

    @Test
    public void sendsNoOriginToTheHostOfThePage() throws MalformedURLException {
        Assertions
            .assertThat(WebsiteHeaders.ofPlayer(new URL("https://site.example.com/play"), new URL(PAGE),
                    PublishedHeaders.BUILT_IN))
            .contains("sec-fetch-site: same-origin")
            .noneMatch((header) -> header.startsWith("Origin:"));
    }

    @Test
    public void readsTheChromeVersionOfTheInstalledWebView() {
        Assertions
            .assertThat(WebsiteHeaders.chromeVersionIn(
                    "Mozilla/5.0 (Linux; Android 13; Phone; wv) Version/4.0 Chrome/143.0.7499.34 Mobile Safari/537.36"))
            .isEqualTo("143");
        Assertions.assertThat(WebsiteHeaders.chromeVersionIn("unknown")).isEqualTo("159");
    }

    @Test
    public void listsTheLanguageOfThePhoneBeforeEnglish() {
        Assertions.assertThat(WebsiteHeaders.languages(new Locale("hi", "IN"))).isEqualTo("hi-IN,hi;q=0.9,en;q=0.8");
        Assertions.assertThat(WebsiteHeaders.languages(Locale.UK)).isEqualTo("en-GB,en;q=0.9");
    }

}
