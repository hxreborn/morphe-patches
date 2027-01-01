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
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import hx.testing.LocalCdn;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 24)
public final class VideoDownloadTest {

    private static final String BROADCAST = "#EXTM3U\n#EXTINF:10.0,\na.ts\n#EXTINF:10.0,\nb.ts\n#EXT-X-ENDLIST\n";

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
    public void joinsTheSegmentsInOrder() throws IOException {
        serve("/video.m3u8", BROADCAST);
        serve("/a.ts", "first");
        serve("/b.ts", "second");

        assertEquals("firstsecond", save(download("/video.m3u8")));
    }

    @Test
    public void continuesAfterALostConnection() throws IOException {
        serve("/video.m3u8", BROADCAST);
        serve("/a.ts", "first");
        serve("/b.ts", "second");
        this.server.dropRequests("/a.ts", 2);

        assertEquals("firstsecond", save(download("/video.m3u8")));
    }

    @Test
    public void readsTheByteRangeOfAClip() throws IOException {
        serve("/clip.m3u8", "#EXTM3U\n#EXTINF:4.0,\n#EXT-X-BYTERANGE:3@2\na.ts\n#EXT-X-ENDLIST\n");
        serve("/a.ts", "0123456789");

        assertEquals("234", save(download("/clip.m3u8")));
    }

    @Test
    public void savesAnMp4Clip() throws IOException {
        serve("/clip.mp4", "0123456789");

        assertTrue(download("/clip.mp4").isMp4());
        assertEquals("0123456789", save(download("/clip.mp4")));
    }

    @Test
    public void refusesARunningBroadcast() {
        serve("/live.m3u8", "#EXTM3U\n#EXTINF:10.0,\na.ts\n");

        assertThrows(IOException.class, () -> save(download("/live.m3u8")));
    }

    @Test
    public void refusesAPlaylistWithoutSegments() {
        serve("/empty.m3u8", "#EXTM3U\n#EXT-X-ENDLIST\n");

        assertThrows(IOException.class, () -> save(download("/empty.m3u8")));
    }

    @Test
    public void missingSegmentFails() {
        serve("/video.m3u8", BROADCAST);

        assertThrows(IOException.class, () -> save(download("/video.m3u8")));
    }

    @Test
    public void cancelStopsTheDownload() throws IOException {
        serve("/video.m3u8", BROADCAST);
        serve("/b.ts", "second");
        VideoDownload download = download("/video.m3u8");
        Segment lastSegment = download.segments().get(1);

        download.cancel();

        assertThrows(IOException.class, () -> download.fetch(lastSegment));
    }

    private VideoDownload download(String path) {
        return new VideoDownload(this.server.url(path), Integer.MAX_VALUE, 1);
    }

    private String save(VideoDownload download) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (Segment segment : download.segments()) {
            download.fetch(segment).writeTo(output);
        }
        return output.toString(StandardCharsets.UTF_8.name());
    }

    private void serve(String path, String body) {
        this.server.put(path, body.getBytes(StandardCharsets.UTF_8));
    }

}
