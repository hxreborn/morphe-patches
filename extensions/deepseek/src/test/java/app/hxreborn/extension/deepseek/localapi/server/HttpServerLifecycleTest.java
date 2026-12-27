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
package app.hxreborn.extension.deepseek.localapi.server;

import java.io.IOException;
import java.net.BindException;
import java.net.ConnectException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.After;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.Timeout;

public final class HttpServerLifecycleTest {

    private static final String GET = "GET / HTTP/1.1\r\n\r\n";

    private static final int RESTARTS = 50;

    private static final int WORKER_EXIT_MS = 5_000;

    @Rule
    public final Timeout timeout = new Timeout(20, TimeUnit.SECONDS);

    private final RecordingLog log = new RecordingLog();

    private final HttpServer server = new HttpServer((head) -> null, HttpServerLifecycleTest::accept,
            ServerLimits.defaults(), this.log);

    @After
    public void stopServer() {
        this.server.stop();
    }

    @Test
    public void bindsLoopbackAddress() throws IOException {
        this.server.start(0);
        Assert.assertEquals("127.0.0.1", this.server.boundAddress().getHostAddress());
    }

    @Test
    public void refusesConnectionToOtherLocalAddress() throws IOException {
        InetAddress external = externalAddress();
        Assume.assumeNotNull(external);
        int port = this.server.start(0);
        Assert.assertThrows(ConnectException.class, () -> new Socket(external, port).close());
    }

    @Test
    public void bindsTheRequestedPort() throws IOException {
        int port = freePort();
        Assert.assertEquals(port, this.server.start(port));
    }

    @Test
    public void staysStoppedWhenThePortIsTaken() throws IOException {
        try (ServerSocket taken = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            Assert.assertThrows(BindException.class, () -> this.server.start(taken.getLocalPort()));
            Assert.assertFalse(this.server.isRunning());
        }
    }

    @Test
    public void reportsPortWhileRunning() throws IOException {
        int port = this.server.start(0);
        Assert.assertTrue(this.server.isRunning());
        Assert.assertEquals(port, this.server.port());
    }

    @Test
    public void reportsStoppedAfterStop() throws IOException {
        this.server.start(0);
        this.server.stop();
        this.server.stop();
        Assert.assertFalse(this.server.isRunning());
        Assert.assertEquals(0, this.server.port());
    }

    @Test
    public void rejectsSecondStart() throws IOException {
        this.server.start(0);
        Assert.assertThrows(IllegalStateException.class, () -> this.server.start(0));
    }

    @Test
    public void refusesConnectionsAfterStop() throws IOException {
        int port = this.server.start(0);
        this.server.stop();
        Assert.assertThrows(ConnectException.class, () -> new RawClient(port).close());
    }

    @Test
    public void reusesPortAfterEveryStop() throws IOException {
        int port = this.server.start(0);
        for (int restart = 0; restart < RESTARTS; restart++) {
            Assert.assertTrue(RawClient.exchange(port, GET).startsWith("HTTP/1.1 200 "));
            this.server.stop();
            Assert.assertEquals(port, this.server.start(port));
        }
    }

    @Test
    public void closesOpenStreamOnStop() throws Exception {
        CountDownLatch gone = new CountDownLatch(1);
        HttpServer streaming = new HttpServer((head) -> null, (request, exchange) -> {
            exchange.openEventStream().data("a");
            while (!exchange.clientGone()) {
                Thread.yield();
            }
            gone.countDown();
        }, ServerLimits.defaults(), this.log);
        try (RawClient client = new RawClient(streaming.start(0))) {
            client.send(GET);
            client.readUntil("data: a\n\n\r\n");
            streaming.stop();
            Assert.assertEquals("", client.readToEnd());
        }
        Assert.assertTrue(gone.await(5, TimeUnit.SECONDS));
    }

    @Test
    public void closesUnfinishedRequestOnStop() throws IOException {
        try (RawClient client = new RawClient(this.server.start(0))) {
            client.send("POST / HTTP/1.1\r\nContent-Length: 2\r\nExpect: 100-continue\r\n\r\n");
            client.readUntil("\r\n\r\n");
            this.server.stop();
            Assert.assertEquals("", client.readToEnd());
        }
    }

    @Test
    public void endsDaemonWorkerAfterAnswer() throws Exception {
        AtomicReference<Thread> worker = new AtomicReference<>();
        HttpServer observed = new HttpServer((head) -> null, (request, exchange) -> {
            worker.set(Thread.currentThread());
            accept(request, exchange);
        }, ServerLimits.defaults(), this.log);
        try {
            RawClient.exchange(observed.start(0), GET);
            worker.get().join(WORKER_EXIT_MS);
            Assert.assertTrue(worker.get().isDaemon());
            Assert.assertFalse(worker.get().isAlive());
        } finally {
            observed.stop();
        }
    }

    private static void accept(HttpRequest request, HttpExchange exchange) throws IOException {
        exchange.send(HttpResponse.json(HttpStatus.OK, "{}"));
    }

    private static int freePort() throws IOException {
        try (ServerSocket probe = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            return probe.getLocalPort();
        }
    }

    private static InetAddress externalAddress() throws IOException {
        for (NetworkInterface network : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            for (InetAddress address : Collections.list(network.getInetAddresses())) {
                if (network.isUp() && address.isSiteLocalAddress()) {
                    return address;
                }
            }
        }
        return null;
    }

}
