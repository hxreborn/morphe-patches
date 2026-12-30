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
import java.nio.charset.StandardCharsets;
import java.util.List;

import android.content.Context;
import android.content.SharedPreferences;
import hx.testing.LocalCdn;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class PublishedHeadersTest {

    private static final String PUBLISHED = "/published.json";

    private final SharedPreferences preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences(PublishedHeaders.PREFERENCES, Context.MODE_PRIVATE);

    private LocalCdn server;

    @Before
    public void startServer() throws IOException {
        this.server = new LocalCdn(null);
    }

    @After
    public void stopServer() {
        this.server.close();
        this.preferences.edit().clear().commit();
    }

    @Test
    public void keepsTheBuiltInHeadersWhenAPublishedValueHoldsALineBreak() {
        // given
        publish("{\"x-new-check\":\"open\\r\\nCookie: a\"}");

        // when
        List<String> headers = start().refresh();

        // then
        Assertions.assertThat(headers).isEqualTo(PublishedHeaders.BUILT_IN);
    }

    @Test
    public void keepsTheBuiltInHeadersWhenThePublishedQueryIsNotAllowed() {
        for (String query : new String[] { "", "a=b c", "a=b#c", "a=b\\r\\nCookie: a" }) {
            // given
            publish("{\"x-play-query\":\"" + query + "\"}");

            // when
            List<String> headers = start().refresh();

            // then
            Assertions.assertThat(headers).as(query).isEqualTo(PublishedHeaders.BUILT_IN);
        }
    }

    @Test
    public void readsThePublishedHeadersOnceForSeveralRefusals() {
        // given
        PublishedHeaders published = start();
        publish("{\"x-new-check\":\"open\"}");

        // when
        published.refresh();
        List<String> headers = published.refresh();

        // then
        Assertions.assertThat(headers).containsExactly("x-new-check: open");
        Assertions.assertThat(this.server.hitsOn(PUBLISHED)).isEqualTo(1);
    }

    @Test
    public void startsWithTheAcceptedHeadersWithoutReadingTheFile() {
        // given
        acceptPublished("{\"x-new-check\":\"open: \\u00a0\",\"x-second\":\"\"}");

        // when
        List<String> headers = start().latest();

        // then
        Assertions.assertThat(headers).containsExactly("x-new-check: open: \u00a0", "x-second: ");
        Assertions.assertThat(this.server.hitsOn(PUBLISHED)).isEqualTo(1);
    }

    @Test
    public void replacesTheSavedHeadersWithNewerAcceptedOnes() {
        // given
        acceptPublished("{\"x-new-check\":\"open\"}");

        // when
        acceptPublished("{\"x-newer-check\":\"open\"}");

        // then
        Assertions.assertThat(start().latest()).containsExactly("x-newer-check: open");
    }

    @Test
    public void keepsTheSavedHeadersWhenTheFileIsUnreadable() {
        // given
        acceptPublished("{\"x-new-check\":\"open\"}");
        publish("{");

        // when
        List<String> headers = start().refresh();

        // then
        Assertions.assertThat(headers).containsExactly("x-new-check: open");
    }

    @Test
    public void savesNothingWhenTheBuiltInHeadersAreAccepted() {
        // given
        PublishedHeaders published = start();

        // when
        published.saveAccepted(published.latest());

        // then
        Assertions.assertThat(this.preferences.getAll()).isEmpty();
    }

    @Test
    public void ignoresALateAnswerToOlderHeaders() {
        // given
        acceptPublished("{\"x-new-check\":\"open\"}");

        // when
        start().saveAccepted(PublishedHeaders.BUILT_IN);

        // then
        Assertions.assertThat(start().latest()).containsExactly("x-new-check: open");
    }

    @Test
    public void prefersTheBuiltInHeadersOfANewerPatch() {
        // given
        acceptPublished("{\"x-new-check\":\"open\"}");

        // when
        this.preferences.edit().putString(PublishedHeaders.REPLACED_BUILT_IN, "{\"x-old-check\":\"open\"}").commit();

        // then
        Assertions.assertThat(start().latest()).isEqualTo(PublishedHeaders.BUILT_IN);
    }

    @Test
    public void startsWithTheBuiltInHeadersWhenTheSavedOnesAreUnusable() {
        for (String damaged : new String[] { "", "{", "{}", "[]", "{\"Cookie\":\"a\"}",
                "{\"x-new-check\":\"open\\r\\nCookie: a\"}" }) {
            // given
            acceptPublished("{\"x-new-check\":\"open\"}");
            this.preferences.edit().putString(PublishedHeaders.ACCEPTED, damaged).commit();

            // when
            List<String> headers = start().latest();

            // then
            Assertions.assertThat(headers).as(damaged).isEqualTo(PublishedHeaders.BUILT_IN);
        }
    }

    private PublishedHeaders start() {
        return new PublishedHeaders(this.server.url(PUBLISHED));
    }

    private void acceptPublished(String json) {
        publish(json);
        PublishedHeaders published = start();
        published.saveAccepted(published.refresh());
    }

    private void publish(String json) {
        this.server.put(PUBLISHED, json.getBytes(StandardCharsets.UTF_8));
    }

}
