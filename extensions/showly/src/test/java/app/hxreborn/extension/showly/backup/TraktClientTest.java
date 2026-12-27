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
package app.hxreborn.extension.showly.backup;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.json.JSONException;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class TraktClientTest {

    private static final String FOUND = "HTTP/1.1 200 OK\r\nContent-Length: 13\r\nConnection: close\r\n\r\n{\"title\":\"a\"}";

    private static final String BUSY = "HTTP/1.1 429 Busy\r\nRetry-After: 0\r\nContent-Length: 0\r\nConnection: close\r\n\r\n";

    private static final String REFUSED = "HTTP/1.1 403 No\r\nContent-Length: 0\r\nConnection: close\r\n\r\n";

    private static final String MISSING = "HTTP/1.1 404 No\r\nContent-Length: 0\r\nConnection: close\r\n\r\n";

    private static final String DROPPED = "";

    private final List<Integer> pauses = Collections.synchronizedList(new ArrayList<>());

    private ServerSocket server;

    private TraktClient client;

    @Before
    public void setUp() throws IOException {
        this.server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        this.client = new TraktClient("http://localhost:" + this.server.getLocalPort() + "/", this.pauses::add);
    }

    @After
    public void tearDown() throws IOException {
        this.server.close();
    }

    private void answer(String... answers) {
        new Thread(() -> {
            try {
                for (String answer : answers) {
                    try (Socket connection = this.server.accept()) {
                        connection.getInputStream().read(new byte[4096]);
                        connection.getOutputStream().write(answer.getBytes(StandardCharsets.UTF_8));
                    }
                }
            } catch (IOException ex) {
                this.pauses.add(-1);
            }
        }).start();
    }

    @Test
    public void busyServerIsAskedAgain() throws IOException, JSONException {
        answer(BUSY, BUSY, FOUND);
        Assert.assertEquals("a", this.client.movie(1).getString("title"));
        Assert.assertEquals(Arrays.asList(0, 0), this.pauses);
    }

    @Test
    public void serverThatStaysBusyIsReported() {
        answer(BUSY, BUSY, BUSY, BUSY);
        Assert.assertTrue(Assert.assertThrows(TraktUnavailableException.class, () -> this.client.movie(1)).isBusy());
    }

    @Test
    public void refusedRequestIsNotRepeated() {
        answer(REFUSED);
        Assert.assertFalse(Assert.assertThrows(TraktUnavailableException.class, () -> this.client.show(1)).isBusy());
        Assert.assertTrue(this.pauses.isEmpty());
    }

    @Test
    public void missingTitleIsNull() throws IOException, JSONException {
        answer(MISSING);
        Assert.assertNull(this.client.seasons(1));
    }

    @Test
    public void connectionLostAfterTheFirstAnswerIsRetried() throws IOException, JSONException {
        answer(FOUND, DROPPED, DROPPED, FOUND);
        this.client.movie(1);
        Assert.assertEquals("a", this.client.movie(2).getString("title"));
        Assert.assertFalse(this.pauses.isEmpty());
    }

    @Test
    public void unreachableServerFailsAtOnce() throws IOException {
        this.server.close();
        Assert.assertThrows(IOException.class, () -> this.client.movie(1));
        Assert.assertTrue(this.pauses.isEmpty());
    }

}
