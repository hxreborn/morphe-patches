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
package app.hxreborn.extension.kick.download;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import android.util.Log;

import app.hxreborn.extension.kick.PatchSettings;

final class VideoDownload {

    private static final String MP4 = ".mp4";

    private static final int MP4_PART_BYTES = 8 << 20;

    private static final int BUFFER_BYTES = 1 << 16;

    private static final int TIMEOUT_MS = 20_000;

    private static final int ATTEMPTS = 30;

    private final String url;

    private final int maxQuality;

    private final long retryDelayMs;

    private final CountDownLatch cancelled = new CountDownLatch(1);

    VideoDownload(String url, int maxQuality, long retryDelayMs) {
        this.url = url;
        this.maxQuality = maxQuality;
        this.retryDelayMs = retryDelayMs;
    }

    boolean isMp4() {
        return URI.create(this.url).getPath().endsWith(MP4);
    }

    void cancel() {
        this.cancelled.countDown();
    }

    boolean isCancelled() {
        return this.cancelled.getCount() == 0;
    }

    List<Segment> segments() throws IOException {
        return isMp4() ? mp4Parts() : playlistSegments();
    }

    private List<Segment> playlistSegments() throws IOException {
        Playlist playlist = playlist(this.url);
        String rendition = playlist.renditionUrl(this.maxQuality);
        if (rendition != null) {
            playlist = playlist(rendition);
        }
        if (!playlist.isComplete()) {
            throw new IOException("The broadcast has not ended");
        }
        List<Segment> segments = playlist.segments();
        if (segments.isEmpty()) {
            throw new IOException("The playlist has no segments");
        }
        return segments;
    }

    private Playlist playlist(String playlistUrl) throws IOException {
        ByteArrayOutputStream text = fetch(new Segment(playlistUrl, 0, Segment.WHOLE_FILE));
        return new Playlist(playlistUrl, text.toString(StandardCharsets.UTF_8.name()));
    }

    private List<Segment> mp4Parts() throws IOException {
        HttpURLConnection connection = connect(this.url);
        connection.setRequestMethod("HEAD");
        int size = connection.getContentLength();
        connection.disconnect();
        if (size <= 0) {
            throw new IOException("The clip has no size");
        }
        List<Segment> parts = new ArrayList<>();
        for (int offset = 0; offset < size; offset += MP4_PART_BYTES) {
            parts.add(new Segment(this.url, offset, Math.min(MP4_PART_BYTES, size - offset)));
        }
        return parts;
    }

    ByteArrayOutputStream fetch(Segment segment) throws IOException {
        for (int attempt = 1;; attempt++) {
            try {
                return read(segment);
            } catch (FileNotFoundException ex) {
                throw ex;
            } catch (IOException ex) {
                if (attempt == ATTEMPTS || isCancelledWithin(this.retryDelayMs)) {
                    throw ex;
                }
                Log.w(PatchSettings.LOG_TAG, "Video segment failed on attempt " + attempt, ex);
            }
        }
    }

    private boolean isCancelledWithin(long delayMs) {
        try {
            return this.cancelled.await(delayMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException ex) {
            return true;
        }
    }

    private ByteArrayOutputStream read(Segment segment) throws IOException {
        HttpURLConnection connection = connect(segment.url);
        int expectedStatus = HttpURLConnection.HTTP_OK;
        if (segment.length != Segment.WHOLE_FILE) {
            long end = segment.offset + segment.length - 1;
            connection.setRequestProperty("Range", "bytes=" + segment.offset + "-" + end);
            expectedStatus = HttpURLConnection.HTTP_PARTIAL;
        }
        try (InputStream input = connection.getInputStream()) {
            if (connection.getResponseCode() != expectedStatus) {
                throw new IOException("Video server answered " + connection.getResponseCode());
            }
            ByteArrayOutputStream bytes = new ByteArrayOutputStream(
                    Math.max(BUFFER_BYTES, connection.getContentLength()));
            byte[] buffer = new byte[BUFFER_BYTES];
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (isCancelled()) {
                    throw new IOException("Cancelled");
                }
                bytes.write(buffer, 0, count);
            }
            return bytes;
        } finally {
            connection.disconnect();
        }
    }

    private static HttpURLConnection connect(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        return connection;
    }

}
