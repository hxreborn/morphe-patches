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
package hx.gateway;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import hx.testing.LocalCdn;
import hx.testing.PrivateLogs;
import org.assertj.core.api.Assertions;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class TvApiClientTest {

    private static final byte[] SIGNING_KEY = "test-signing-key".getBytes(StandardCharsets.UTF_8);

    private static final String LOGIN = "/wefeed-tv-bff/user/visitor-login";

    private static final String PLAY_INFO = "wefeed-tv-bff/subject/play-info/v2";

    private static final String ANSWER = "{\"data\":{\"resources\":[]}}";

    private LocalCdn server;

    @Before
    public void startServer() throws IOException {
        this.server = new LocalCdn(null);
        this.server.put(LOGIN, "{\"data\":{\"token\":\"visitor\"}}".getBytes(StandardCharsets.UTF_8));
        this.server.put("/" + PLAY_INFO, ANSWER.getBytes(StandardCharsets.UTF_8));
    }

    @After
    public void stopServer() {
        this.server.close();
    }

    @Test
    public void readsAnAnswerAfterOneVisitorLogin() throws IOException {
        // given
        TvApiClient client = client(SIGNING_KEY);

        // when
        String first = client.get(client.url(PLAY_INFO + "?subjectId=77"));
        String second = client.get(client.url(PLAY_INFO + "?subjectId=78"));

        // then
        Assertions.assertThat(first).isEqualTo(ANSWER);
        Assertions.assertThat(second).isEqualTo(ANSWER);
        Assertions.assertThat(this.server.hitsOn(LOGIN)).isEqualTo(1);
    }

    @Test
    public void logsInAgainAfterARefusedRequest() throws IOException {
        // given
        TvApiClient client = client(SIGNING_KEY);
        Throwable refusal = Assertions.catchThrowable(() -> client.get(client.url("missing")));

        // when
        client.get(client.url(PLAY_INFO));

        // then
        Assertions.assertThat(refusal).isInstanceOf(IOException.class);
        Assertions.assertThat(this.server.hitsOn(LOGIN)).isEqualTo(2);
    }

    @Test
    public void failsWithoutContentsWhenTheLoginIsUnreadable() {
        // given
        this.server.put(LOGIN, PrivateLogs.UNTERMINATED_JSON.getBytes(StandardCharsets.UTF_8));
        TvApiClient client = client(SIGNING_KEY);

        // when
        Throwable failure = Assertions.catchThrowable(() -> client.get(client.url(PLAY_INFO)));

        // then
        Assertions.assertThat(failure)
            .isInstanceOf(IOException.class)
            .hasMessage("visitor login on 127.0.0.1 is unreadable")
            .hasNoCause();
        Assertions.assertThat(this.server.hitsOn("/" + PLAY_INFO)).isZero();
    }

    @Test
    public void sendsNothingWithoutASigningKey() {
        // given
        TvApiClient client = client(null);

        // when
        Throwable failure = Assertions.catchThrowable(() -> client.get(client.url(PLAY_INFO)));

        // then
        Assertions.assertThat(failure).isInstanceOf(IOException.class);
        Assertions.assertThat(this.server.hitsOn(LOGIN)).isZero();
    }

    @Test
    public void identifiesAsTheTvApp() throws JSONException {
        // when
        JSONObject info = new JSONObject(ClientInfo.forTvApp());

        // then
        Assertions.assertThat(info.getString("package_name")).isEqualTo("com.community.mbox.tv");
        Assertions.assertThat(info.getInt("version_code")).isEqualTo(50040023);
        Assertions.assertThat(info.getString("device_id")).matches("[0-9a-f]{32}");
    }

    private TvApiClient client(byte[] signingKey) {
        return new TvApiClient(new GatewayHeaders(ClientInfo.forTvApp(), null), signingKey, this.server.url("/"));
    }

}
