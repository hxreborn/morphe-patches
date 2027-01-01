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

import java.util.List;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public final class PlaylistTest {

    private static final String MASTER_URL = "https://stream.kick.com/hls/master.m3u8";

    private static final String MASTER = "#EXTM3U\n" + rendition(1920, 1080) + rendition(852, 480)
            + rendition(284, 160);

    private static final String CLIP = "#EXTM3U\n#EXTINF:4.0,\n#EXT-X-BYTERANGE:200@100\n45.ts\n"
            + "#EXTINF:4.0,\n#EXT-X-BYTERANGE:300@0\n46.ts\n#EXT-X-ENDLIST";

    @Test
    public void unlimitedQualityTakesTheBestRendition() {
        assertEquals("https://stream.kick.com/hls/1080p/playlist.m3u8", renditionUrl(Integer.MAX_VALUE));
    }

    @Test
    public void chosenQualityLimitsTheRendition() {
        assertEquals("https://stream.kick.com/hls/480p/playlist.m3u8", renditionUrl(720));
    }

    @Test
    public void qualityBelowEveryRenditionTakesTheLowest() {
        assertEquals("https://stream.kick.com/hls/160p/playlist.m3u8", renditionUrl(100));
    }

    @Test
    public void mediaPlaylistHasNoRendition() {
        assertNull(new Playlist(MASTER_URL, CLIP).renditionUrl(Integer.MAX_VALUE));
    }

    @Test
    public void clipSegmentsKeepTheirByteRanges() {
        List<Segment> segments = new Playlist(MASTER_URL, CLIP).segments();

        assertEquals(2, segments.size());
        assertEquals("https://stream.kick.com/hls/45.ts", segments.get(0).url);
        assertEquals(100, segments.get(0).offset);
        assertEquals(200, segments.get(0).length);
        assertEquals("https://stream.kick.com/hls/46.ts", segments.get(1).url);
    }

    @Test
    public void broadcastSegmentsAreWholeFiles() {
        List<Segment> segments = new Playlist(MASTER_URL, "#EXTM3U\n#EXTINF:10.0,\n0.ts\n").segments();

        assertEquals(Segment.WHOLE_FILE, segments.get(0).length);
    }

    @Test
    public void onlyAnEndedBroadcastIsComplete() {
        assertTrue(new Playlist(MASTER_URL, CLIP).isComplete());
        assertFalse(new Playlist(MASTER_URL, "#EXTM3U\n#EXTINF:10.0,\n0.ts\n").isComplete());
    }

    private static String renditionUrl(int maxQuality) {
        return new Playlist(MASTER_URL, MASTER).renditionUrl(maxQuality);
    }

    private static String rendition(int width, int height) {
        return "#EXT-X-STREAM-INF:BANDWIDTH=1,RESOLUTION=" + width + "x" + height + ",FRAME-RATE=30\n" + height
                + "p/playlist.m3u8\n";
    }

}
