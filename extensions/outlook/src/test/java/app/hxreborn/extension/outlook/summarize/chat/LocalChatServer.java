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
package app.hxreborn.extension.outlook.summarize.chat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class LocalChatServer implements AutoCloseable {

    private final ServerSocket socket;

    private final ExecutorService workers = Executors.newCachedThreadPool();

    private final Map<String, String> headers = new ConcurrentHashMap<>();

    private final Map<String, String> responseHeaders = Collections.synchronizedMap(new LinkedHashMap<>());

    private final List<String> requestLines = Collections.synchronizedList(new ArrayList<>());

    private final List<Map<String, String>> requestHeaders = Collections.synchronizedList(new ArrayList<>());

    private final AtomicInteger requests = new AtomicInteger();

    private final CountDownLatch firstRequest = new CountDownLatch(1);

    private final CountDownLatch release = new CountDownLatch(1);

    private final CountDownLatch heldEvents = new CountDownLatch(1);

    private volatile int status = 200;

    private volatile String reason = "Status";

    private volatile byte[] responseBody = new byte[0];

    private volatile boolean unknownLength;

    private volatile boolean holdResponse;

    private volatile List<String> events;

    private volatile long eventDelayMs;

    private volatile boolean breakAfterEvents;

    private volatile boolean holdAfterFirstEvent;

    private volatile boolean holdAfterEvents;

    private volatile String requestLine = "";

    private volatile String requestBody = "";

    public LocalChatServer() throws IOException {
        this.socket = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        this.workers.execute(this::acceptLoop);
    }

    public void respondWith(int status, String body) {
        this.status = status;
        this.responseBody = body.getBytes(StandardCharsets.UTF_8);
        this.events = null;
    }

    public void respondWithReason(int status, String reason, String body) {
        respondWith(status, body);
        this.reason = reason;
    }

    void respondWithEvents(String... events) {
        this.status = 200;
        this.events = Arrays.asList(events);
    }

    void respondWithHeldBody(int status, String start) {
        this.status = status;
        this.events = Arrays.asList(start);
        this.holdAfterEvents = true;
    }

    void delayEventsBy(long delayMs) {
        this.eventDelayMs = delayMs;
    }

    void breakAfterEvents() {
        this.breakAfterEvents = true;
    }

    void holdAfterEvents() {
        this.holdAfterEvents = true;
    }

    void holdAfterFirstEvent() {
        this.holdAfterFirstEvent = true;
    }

    void releaseHeldEvents() {
        this.heldEvents.countDown();
    }

    void addResponseHeader(String name, String value) {
        this.responseHeaders.put(name, value);
    }

    void useUnknownLength() {
        this.unknownLength = true;
    }

    void holdResponses() {
        this.holdResponse = true;
    }

    boolean awaitFirstRequest() throws InterruptedException {
        return this.firstRequest.await(10, TimeUnit.SECONDS);
    }

    public String baseUrl() {
        return "http://127.0.0.1:" + this.socket.getLocalPort() + "/v1";
    }

    int port() {
        return this.socket.getLocalPort();
    }

    public String requestLine() {
        return this.requestLine;
    }

    List<String> requestLines() {
        synchronized (this.requestLines) {
            return new ArrayList<>(this.requestLines);
        }
    }

    List<Map<String, String>> requestHeaders() {
        synchronized (this.requestHeaders) {
            return new ArrayList<>(this.requestHeaders);
        }
    }

    public String requestBody() {
        return this.requestBody;
    }

    public String header(String name) {
        return this.headers.get(name.toLowerCase(Locale.ROOT));
    }

    public int requestCount() {
        return this.requests.get();
    }

    @Override
    public void close() {
        this.release.countDown();
        this.heldEvents.countDown();
        try {
            this.socket.close();
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
        this.workers.shutdownNow();
    }

    private void acceptLoop() {
        while (!this.socket.isClosed()) {
            try {
                Socket client = this.socket.accept();
                this.workers.execute(() -> serve(client));
            } catch (IOException ex) {
                return;
            }
        }
    }

    private void serve(Socket client) {
        try (Socket connection = client) {
            InputStream input = connection.getInputStream();
            String[] head = readHead(input).split("\r\n");
            Map<String, String> received = new LinkedHashMap<>();
            for (int index = 1; index < head.length; index++) {
                int colon = head[index].indexOf(':');
                received.put(head[index].substring(0, colon).toLowerCase(Locale.ROOT),
                        head[index].substring(colon + 1).trim());
            }
            this.headers.clear();
            this.headers.putAll(received);
            String length = received.get("content-length");
            byte[] body = readBytes(input, (length != null) ? Integer.parseInt(length) : 0);
            this.requestBody = new String(body, StandardCharsets.UTF_8);
            this.requestLine = head[0];
            this.requestLines.add(head[0]);
            this.requestHeaders.add(received);
            this.requests.incrementAndGet();
            this.firstRequest.countDown();
            if (this.holdResponse) {
                this.release.await();
                return;
            }
            if (this.events != null) {
                writeEvents(connection.getOutputStream());
                return;
            }
            write(connection.getOutputStream());
        } catch (IOException ex) {
            return;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private void write(OutputStream out) throws IOException {
        byte[] body = this.responseBody;
        StringBuilder head = new StringBuilder("HTTP/1.1 ").append(this.status)
            .append(' ')
            .append(this.reason)
            .append("\r\nContent-Type: application/json\r\n");
        if (!this.unknownLength) {
            head.append("Content-Length: ").append(body.length).append("\r\n");
        }
        synchronized (this.responseHeaders) {
            for (Map.Entry<String, String> extra : this.responseHeaders.entrySet()) {
                head.append(extra.getKey()).append(": ").append(extra.getValue()).append("\r\n");
            }
        }
        head.append("Connection: close\r\n\r\n");
        out.write(head.toString().getBytes(StandardCharsets.ISO_8859_1));
        out.write(body);
        out.flush();
    }

    private void writeEvents(OutputStream out) throws IOException, InterruptedException {
        String head = "HTTP/1.1 " + this.status + " Status\r\nContent-Type: text/event-stream; charset=utf-8\r\n"
                + "Transfer-Encoding: chunked\r\nConnection: close\r\n\r\n";
        out.write(head.getBytes(StandardCharsets.ISO_8859_1));
        out.flush();
        List<String> written = this.events;
        for (int index = 0; index < written.size(); index++) {
            if (index > 0 && this.eventDelayMs > 0) {
                Thread.sleep(this.eventDelayMs);
            }
            if (index == 1 && this.holdAfterFirstEvent) {
                this.heldEvents.await();
            }
            byte[] bytes = written.get(index).getBytes(StandardCharsets.UTF_8);
            out.write((Integer.toHexString(bytes.length) + "\r\n").getBytes(StandardCharsets.ISO_8859_1));
            out.write(bytes);
            out.write("\r\n".getBytes(StandardCharsets.ISO_8859_1));
            out.flush();
        }
        if (this.holdAfterEvents) {
            this.release.await();
            return;
        }
        if (!this.breakAfterEvents) {
            out.write("0\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));
            out.flush();
        }
    }

    private static String readHead(InputStream input) throws IOException {
        ByteArrayOutputStream head = new ByteArrayOutputStream();
        int matched = 0;
        while (matched < 4) {
            int next = input.read();
            if (next < 0) {
                throw new IOException("Request ended inside the head");
            }
            head.write(next);
            boolean expectedLineFeed = matched % 2 == 1;
            matched = (next == (expectedLineFeed ? '\n' : '\r')) ? matched + 1 : (next == '\r') ? 1 : 0;
        }
        return head.toString("ISO-8859-1");
    }

    private static byte[] readBytes(InputStream input, int length) throws IOException {
        byte[] bytes = new byte[length];
        int read = 0;
        while (read < length) {
            int count = input.read(bytes, read, length - read);
            if (count < 0) {
                throw new IOException("Request ended inside the body");
            }
            read += count;
        }
        return bytes;
    }

}
