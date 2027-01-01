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
package hx.testing;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import android.annotation.SuppressLint;

@SuppressLint("NewApi")
public final class LocalCdn implements AutoCloseable {

    private static final long STALL_MS = 60_000L;

    private static final long HOLD_LIMIT_MS = 60_000L;

    private static final long HOLD_CHECK_MS = 10L;

    private static final long KEEP_ALIVE_MS = 1000L;

    private static final Pattern RANGE = Pattern.compile("bytes=(\\d+)-(\\d+)");

    private final ServerSocket socket;

    private final ExecutorService workers = Executors.newCachedThreadPool();

    private final Map<String, byte[]> files = new ConcurrentHashMap<>();

    private final Map<String, String> requiredHeaders = new ConcurrentHashMap<>();

    private final Map<String, byte[]> refusals = new ConcurrentHashMap<>();

    private final Map<String, String> redirects = new ConcurrentHashMap<>();

    private final Map<String, AtomicInteger> droppedRequests = new ConcurrentHashMap<>();

    private final Map<String, AtomicInteger> hits = new ConcurrentHashMap<>();

    private final Map<String, List<String>> headers = new ConcurrentHashMap<>();

    private final Map<String, String> queries = new ConcurrentHashMap<>();

    private final Map<String, List<String>> ranges = new ConcurrentHashMap<>();

    private final AtomicInteger active = new AtomicInteger();

    private final AtomicInteger peakActive = new AtomicInteger();

    private final String requiredCookie;

    private volatile long rangeDelayMs;

    private volatile int overlapToRelease;

    private volatile long releaseDelayMs;

    private final AtomicLong heldUntilNs = new AtomicLong();

    private volatile boolean rangesIgnored;

    private volatile int refusedAbove = Integer.MAX_VALUE;

    private volatile String refusalStatus;

    private final AtomicInteger refusedRanges = new AtomicInteger();

    private final AtomicLong stalledRangeStart = new AtomicLong(-1);

    public LocalCdn(String requiredCookie) throws IOException {
        this.requiredCookie = requiredCookie;
        this.socket = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        this.workers.execute(this::acceptLoop);
    }

    public void put(String path, byte[] body) {
        this.files.put(path, body);
    }

    public void requireReferer(String path, String referer, byte[] refusal) {
        requireHeader(path, "Referer: " + referer, refusal);
    }

    public void requireHeader(String path, String header, byte[] refusal) {
        this.requiredHeaders.put(path, header);
        this.refusals.put(path, refusal);
    }

    public void redirect(String path, String location) {
        this.redirects.put(path, location);
    }

    public void dropRequests(String path, int count) {
        this.droppedRequests.put(path, new AtomicInteger(count));
    }

    public String url(String path) {
        return "http://127.0.0.1:" + this.socket.getLocalPort() + path;
    }

    public int hitsOn(String path) {
        AtomicInteger count = this.hits.get(path);
        return (count != null) ? count.get() : 0;
    }

    public List<String> lastHeadersOn(String path) {
        return this.headers.getOrDefault(path, Collections.emptyList());
    }

    public String lastQueryOn(String path) {
        return this.queries.getOrDefault(path, "");
    }

    public void ignoreRanges() {
        this.rangesIgnored = true;
    }

    public void delayRanges(long delayMs) {
        this.rangeDelayMs = delayMs;
    }

    public void holdRangesUntilOverlap(int overlap, long releaseDelayMs) {
        this.heldUntilNs.set(System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(HOLD_LIMIT_MS));
        this.releaseDelayMs = releaseDelayMs;
        this.overlapToRelease = overlap;
    }

    public void stallRangeOnce(long start) {
        this.stalledRangeStart.set(start);
    }

    public void refuseRangesAbove(int concurrentRanges, String status) {
        this.refusalStatus = status;
        this.refusedAbove = concurrentRanges;
    }

    public int refusedRanges() {
        return this.refusedRanges.get();
    }

    public List<String> rangesOn(String path) {
        List<String> served = this.ranges.get(path);
        return (served != null) ? new ArrayList<>(served) : Collections.emptyList();
    }

    public int peakConcurrentRanges() {
        return this.peakActive.get();
    }

    public void forgetRanges() {
        this.ranges.clear();
        this.peakActive.set(0);
    }

    @Override
    public void close() {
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

    @SuppressWarnings("UnnecessaryReturnStatement")
    private void serve(Socket client) {
        try (Socket connection = client) {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.ISO_8859_1));
            String requestLine = in.readLine();
            String range = null;
            String cookie = null;
            List<String> received = new ArrayList<>();
            for (String line = in.readLine(); line != null && !line.isEmpty(); line = in.readLine()) {
                received.add(line);
                String lower = line.toLowerCase(java.util.Locale.ROOT);
                if (lower.startsWith("range:")) {
                    range = line.substring("range:".length()).trim();
                } else if (lower.startsWith("cookie:")) {
                    cookie = line.substring("cookie:".length()).trim();
                }
            }
            if (requestLine != null) {
                this.headers.put(pathOf(requestLine), received);
                this.queries.put(pathOf(requestLine), queryOf(requestLine));
                answer(connection.getOutputStream(), pathOf(requestLine), range, cookie, received);
            }
        } catch (IOException ex) {
            return;
        }
    }

    private void answer(OutputStream out, String path, String range, String cookie, List<String> received)
            throws IOException {
        this.hits.computeIfAbsent(path, (key) -> new AtomicInteger()).incrementAndGet();
        AtomicInteger dropped = this.droppedRequests.get(path);
        if (dropped != null && dropped.getAndDecrement() > 0) {
            return;
        }
        byte[] body = this.files.get(path);
        String requiredHeader = this.requiredHeaders.get(path);
        String location = this.redirects.get(path);
        if (location != null) {
            respond(out, "301 Moved Permanently", new byte[0], "Location: " + location);
        } else if (requiredHeader != null && !received.contains(requiredHeader)) {
            respond(out, "403 Forbidden", this.refusals.get(path), null);
        } else if (body == null) {
            respond(out, "404 Not Found", new byte[0], null);
        } else if (this.requiredCookie != null && !this.requiredCookie.equals(cookie)) {
            respond(out, "403 Forbidden", new byte[0], null);
        } else {
            answerWithRange(out, path, body, range);
        }
    }

    @SuppressWarnings("DataFlowIssue")
    private void answerWithRange(OutputStream out, String path, byte[] body, String range) throws IOException {
        Matcher matcher = (range != null) ? RANGE.matcher(range) : null;
        if (this.rangesIgnored || matcher == null || !matcher.matches()) {
            respond(out, "200 OK", body, null);
            return;
        }
        int start = Integer.parseInt(matcher.group(1));
        int end = Math.min(Integer.parseInt(matcher.group(2)), body.length - 1);
        this.ranges.computeIfAbsent(path, (key) -> new CopyOnWriteArrayList<>()).add(start + "-" + end);
        int inFlight = this.active.incrementAndGet();
        this.peakActive.accumulateAndGet(inFlight, Math::max);
        try {
            if (this.stalledRangeStart.compareAndSet(start, -1)) {
                holdUntilClosed();
                return;
            }
            pauseBeforeAnswering();
            if (this.overlapToRelease > 0 && start > 0) {
                holdUntilOverlap(out, inFlight);
            }
        } finally {
            this.active.decrementAndGet();
        }
        if (inFlight > this.refusedAbove) {
            this.refusedRanges.incrementAndGet();
            respond(out, this.refusalStatus, new byte[0], null);
            return;
        }
        respond(out, "206 Partial Content", Arrays.copyOfRange(body, start, end + 1),
                "Content-Range: bytes " + start + "-" + end + "/" + body.length);
    }

    private void holdUntilOverlap(OutputStream out, int inFlight) throws IOException {
        long nowNs = System.nanoTime();
        if (inFlight >= this.overlapToRelease) {
            this.heldUntilNs.accumulateAndGet(nowNs + TimeUnit.MILLISECONDS.toNanos(this.releaseDelayMs), Math::min);
        }
        long keepAliveNs = nowNs;
        try {
            while (nowNs < this.heldUntilNs.get()) {
                if (nowNs - keepAliveNs >= TimeUnit.MILLISECONDS.toNanos(KEEP_ALIVE_MS)) {
                    out.write("HTTP/1.1 100 Continue\r\n\r\n".getBytes(StandardCharsets.ISO_8859_1));
                    out.flush();
                    keepAliveNs = nowNs;
                }
                Thread.sleep(HOLD_CHECK_MS);
                nowNs = System.nanoTime();
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private static void holdUntilClosed() {
        try {
            Thread.sleep(STALL_MS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private void pauseBeforeAnswering() {
        try {
            Thread.sleep(this.rangeDelayMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private static String targetOf(String requestLine) {
        return requestLine.split(" ")[1];
    }

    private static String pathOf(String requestLine) {
        String target = targetOf(requestLine);
        int query = target.indexOf('?');
        return (query >= 0) ? target.substring(0, query) : target;
    }

    private static String queryOf(String requestLine) {
        String target = targetOf(requestLine);
        int query = target.indexOf('?');
        return (query >= 0) ? target.substring(query + 1) : "";
    }

    private static void respond(OutputStream out, String status, byte[] body, String header) throws IOException {
        StringBuilder head = new StringBuilder("HTTP/1.1 ").append(status).append("\r\n");
        head.append("Content-Length: ").append(body.length).append("\r\n");
        if (header != null) {
            head.append(header).append("\r\n");
        }
        head.append("Connection: close\r\n\r\n");
        out.write(head.toString().getBytes(StandardCharsets.ISO_8859_1));
        out.write(body);
        out.flush();
    }

}
