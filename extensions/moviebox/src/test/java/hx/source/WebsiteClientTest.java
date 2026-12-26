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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import hx.testing.LocalCdn;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public final class WebsiteClientTest {

    private static final String PLAY = "/play";

    private static final List<String> HEADERS = Collections.singletonList("Accept: application/json");

    private static final int LONG_BODY_BYTES = 60000;

    private static final int OVERSIZED_BODY_BYTES = 65537;

    private LocalCdn server;

    @Before
    public void startServer() throws IOException {
        this.server = new LocalCdn(null);
    }

    @After
    public void stopServer() {
        this.server.close();
    }

    @Test
    public void readsALongAnswerInFull() throws IOException {
        // given
        byte[] body = bodyOf(LONG_BODY_BYTES);
        this.server.put(PLAY, body);

        // when
        WebsiteAnswer answer = WebsiteClient.get(this.server.url(PLAY), HEADERS);

        // then
        Assertions.assertThat(answer.code).isEqualTo(200);
        Assertions.assertThat(answer.body).isEqualTo(new String(body, StandardCharsets.UTF_8));
    }

    @Test
    public void refusesAnAnswerPastTheSizeLimit() {
        this.server.put(PLAY, bodyOf(OVERSIZED_BODY_BYTES));

        Assertions.assertThatThrownBy(() -> WebsiteClient.get(this.server.url(PLAY), HEADERS))
            .isInstanceOf(IOException.class)
            .hasMessage("HTTP answer exceeds 65536 bytes");
    }

    private static byte[] bodyOf(int length) {
        byte[] body = new byte[length];
        Arrays.fill(body, (byte) 'a');
        return body;
    }

}
