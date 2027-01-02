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
package hx.dash;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.util.ArrayDeque;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import hx.util.Logs;
import hx.util.Tasks;

public final class CdnFile {

    public static final int MP4_PARALLEL_READS = 8;

    private static final int CHUNK_READ_TIMEOUT_MS = 5000;

    private static final int MP4_READ_CHUNK_BYTES = 1024 * 1024;

    public final long length;

    private final String url;

    private final CdnCookies cookies;

    private final String referer;

    private final long start;

    private final byte[] firstChunk;

    private final int readChunkBytes;

    private final int parallelReads;

    private final ConnectionLimit limit;

    private final PlayedBlocks playedBlocks;

    private CdnFile(String url, CdnCookies cookies, String referer, long start, byte[] firstChunk, long length,
            int readChunkBytes, int parallelReads, ConnectionLimit limit, PlayedBlocks playedBlocks) {
        this.url = url;
        this.cookies = cookies;
        this.referer = referer;
        this.start = start;
        this.firstChunk = firstChunk;
        this.length = length;
        this.readChunkBytes = readChunkBytes;
        this.parallelReads = parallelReads;
        this.limit = limit;
        this.playedBlocks = playedBlocks;
    }

    public static CdnFile open(String url, long start, CdnCookies cookies, String referer) throws IOException {
        return open(url, start, cookies, referer, DashFile.PACED_READ_CHUNK_BYTES, DashFile.PACED_PARALLEL_READS, null,
                null);
    }

    public static CdnFile openMp4File(String url, long start, CdnCookies cookies, String referer, ConnectionLimit limit)
            throws IOException {
        return open(url, start, cookies, referer, MP4_READ_CHUNK_BYTES, MP4_PARALLEL_READS, limit, null);
    }

    public static CdnFile openPlayedMp4File(String url, long start, CdnCookies cookies, String referer,
            PlayedBlocks playedBlocks) throws IOException {
        return open(url, start, cookies, referer, MP4_READ_CHUNK_BYTES, MP4_PARALLEL_READS, null, playedBlocks);
    }

    private static CdnFile open(String url, long start, CdnCookies cookies, String referer, int readChunkBytes,
            int parallelReads, ConnectionLimit limit, PlayedBlocks playedBlocks) throws IOException {
        long end = start + DashFile.PACED_READ_CHUNK_BYTES - 1;
        return CdnClient.withRetries(() -> {
            HttpURLConnection connection = CdnClient.connect(url, "bytes=" + start + "-" + end, cookies, referer, null,
                    CHUNK_READ_TIMEOUT_MS);
            try (InputStream in = connection.getInputStream()) {
                long length = totalLength(connection, url);
                byte[] firstChunk = new byte[(int) (Math.min(end, length - 1) - start + 1)];
                DashFile.readFully(in, firstChunk, url);
                return new CdnFile(url, cookies, referer, start, firstChunk, length, readChunkBytes, parallelReads,
                        limit, playedBlocks);
            }
        });
    }

    public void write(OutputStream out, long end) throws IOException {
        int firstCount = (int) Math.min(this.firstChunk.length, end - this.start + 1);
        out.write(this.firstChunk, 0, firstCount);
        out.flush();
        long next = this.start + firstCount;
        if (this.playedBlocks != null) {
            copyPlayedBlocks(out, next, end);
            return;
        }
        int connections = (this.limit != null) ? this.limit.current() : this.parallelReads;
        if (connections > this.parallelReads) {
            next = copy(out, next, end, connections);
            if (next > end) {
                return;
            }
            CdnClient.pauseBeforeRetry();
            connections = this.parallelReads;
        }
        copy(out, next, end, connections);
    }

    private long copy(OutputStream out, long from, long end, int connections) throws IOException {
        if (from > end) {
            return from;
        }
        boolean raised = connections > this.parallelReads;
        int chunkBytes = Math.min(this.readChunkBytes, this.parallelReads * this.readChunkBytes / connections);
        long next = from;
        long written = from;
        ExecutorService pool = raised ? this.limit.sharedReads() : Executors.newFixedThreadPool(connections);
        ReadGroup reads = new ReadGroup();
        ArrayDeque<Future<byte[]>> pending = new ArrayDeque<>();
        try {
            while (written <= end) {
                while (pending.size() < connections && next <= end) {
                    long first = next;
                    long last = Math.min(end, first + chunkBytes - 1);
                    pending.add(pool.submit(() -> CdnClient.withRetries(() -> read(first, last, reads), raised)));
                    next = last + 1;
                }
                byte[] chunk;
                try {
                    chunk = Tasks.await(pending.peek());
                    pending.remove();
                } catch (IOException ex) {
                    if (!raised || Thread.currentThread().isInterrupted()) {
                        throw ex;
                    }
                    this.limit.lower(connections, ex);
                    break;
                }
                out.write(chunk);
                out.flush();
                written += chunk.length;
            }
        } finally {
            reads.close();
            for (Future<byte[]> read : pending) {
                read.cancel(true);
            }
            if (!raised) {
                pool.shutdownNow();
            }
        }
        return written;
    }

    private void copyPlayedBlocks(OutputStream out, long from, long end) throws IOException {
        long lastBlock = end / PlayedBlocks.BLOCK_BYTES;
        for (long next = from; next <= end;) {
            long index = next / PlayedBlocks.BLOCK_BYTES;
            Future<byte[]> current = playedBlock(index);
            for (long ahead = index + 1; ahead <= Math.min(lastBlock, index + this.parallelReads - 1); ahead++) {
                playedBlock(ahead);
            }
            byte[] block = Tasks.await(current);
            int offset = (int) (next % PlayedBlocks.BLOCK_BYTES);
            int count = (int) Math.min(block.length - offset, end - next + 1);
            out.write(block, offset, count);
            out.flush();
            next += count;
        }
    }

    private Future<byte[]> playedBlock(long index) {
        long first = index * PlayedBlocks.BLOCK_BYTES;
        long last = Math.min(this.length, first + PlayedBlocks.BLOCK_BYTES) - 1;
        return this.playedBlocks.read(this.url + "#" + index,
                () -> CdnClient.withRetries(() -> read(first, last, new ReadGroup())));
    }

    private byte[] read(long from, long to, ReadGroup reads) throws IOException {
        HttpURLConnection connection = CdnClient.connect(this.url, "bytes=" + from + "-" + to, this.cookies,
                this.referer, reads, CHUNK_READ_TIMEOUT_MS);
        try (InputStream in = connection.getInputStream()) {
            DashFile.requireContentRange(connection, this.url, from, to);
            byte[] bytes = new byte[(int) (to - from + 1)];
            DashFile.readFully(in, bytes, this.url);
            return bytes;
        } finally {
            reads.remove(connection);
        }
    }

    static long totalLength(HttpURLConnection connection, String url) throws IOException {
        String contentRange = connection.getHeaderField("Content-Range");
        int slash = (contentRange != null) ? contentRange.lastIndexOf('/') : -1;
        if (connection.getResponseCode() != HttpURLConnection.HTTP_PARTIAL || slash < 0) {
            throw new IOException("no Content-Range length for " + Logs.hostAndPath(url));
        }
        try {
            return Long.parseLong(contentRange.substring(slash + 1));
        } catch (NumberFormatException ex) {
            throw new IOException("unreadable Content-Range " + contentRange + " for " + Logs.hostAndPath(url), ex);
        }
    }

}
