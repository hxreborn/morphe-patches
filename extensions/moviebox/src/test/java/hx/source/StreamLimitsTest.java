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
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import hx.loopback.DashServer;
import hx.okhttp.ApiClient;
import hx.testing.LocalCdn;
import hx.testing.PlayInfoFixtures;
import okhttp3.OkHttpClient;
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
public final class StreamLimitsTest {

    private static final String LISTING = "/" + Endpoints.RESOURCE_LIST_V2;

    private static final String DIRECTORY = "https://cdn.example.com/dash/77_1_2_480_h265/";

    private static final String OTHER_DIRECTORY = "https://cdn.example.com/dash/77_1_2_720_h265/";

    private static final String LOW_DIRECTORY = "https://cdn.example.com/low/480p/627637/v1/677901/";

    private static final int EPISODE_SECONDS = 2608;

    private static final long SIZE_OF_360P = 84_273_490L;

    private static final long SIZE_OF_480P = 115_323_855L;

    private static final long SIZE_OF_CALM_720P = 127_000_000L;

    private static final long SIZE_OF_720P = 252_499_886L;

    private static final long SIZE_OF_1080P = 1_806_719_217L;

    private final List<String> manifestReads = new CopyOnWriteArrayList<>();

    private LocalCdn server;

    private EpisodeLengths lengths;

    private DirectFiles directFiles;

    @Before
    public void startServer() throws IOException {
        this.server = new LocalCdn(null);
        this.lengths = new EpisodeLengths();
        ApiClient api = new ApiClient(getClass().getClassLoader(), new OkHttpClient(), this.server.url(""));
        this.directFiles = new DirectFiles(api, this.lengths);
        this.server.put(LISTING, "{\"data\":{\"list\":[]}}".getBytes(StandardCharsets.UTF_8));
    }

    @After
    public void stopServer() {
        this.server.close();
    }

    @Test
    public void replacesADashListedAt480WithTheTallerWebsiteFile() throws JSONException {
        // given
        putWebsite(websiteStream(480, SIZE_OF_480P), websiteStream(1080, SIZE_OF_1080P));

        // when
        String playInfo = playInfoBeyond(limitOf(480, dash("480", DIRECTORY)));

        // then
        JSONObject data = new JSONObject(playInfo).getJSONObject("data");
        Assertions.assertThat(data.getString("displayResolutions")).isEqualTo("480,1080");
        Assertions.assertThat(data.getJSONArray("streams").getJSONObject(1).getString("url"))
            .isEqualTo(DashServer.buildCdnUrl("77", 1, 2, "web1080.mp4"));
    }

    @Test
    public void replacesTwoStreamsOfA480ManifestWithTheTallerWebsiteFile() throws JSONException {
        // given
        putWebsite(websiteStream(480, SIZE_OF_480P), websiteStream(1080, SIZE_OF_1080P));

        // when
        PlayAnswer limited = limitOf(480, dash("720,480", DIRECTORY), dash("720,480", DIRECTORY));

        // then
        Assertions.assertThat(limited.height).isEqualTo(480);
        Assertions.assertThat(this.manifestReads).containsExactly(DIRECTORY + "index.mpd");
        Assertions.assertThat(displayedIn(playInfoBeyond(limited))).isEqualTo("480,1080");
    }

    @Test
    public void takesTheTallestOfSeveralManifests() {
        // when
        PlayAnswer limited = limitReading((manifest) -> manifest.manifestUrl.startsWith(OTHER_DIRECTORY) ? 720 : 480,
                dash("1080,480", DIRECTORY), dash("1080,720", OTHER_DIRECTORY));

        // then
        Assertions.assertThat(limited.height).isEqualTo(720);
    }

    @Test
    public void readsTheHeightOfALowStreamBesideTheDashFromItsPath() {
        // when
        PlayAnswer limited = limitOf(720, dash("720,480", OTHER_DIRECTORY), dash("1080,720,480", LOW_DIRECTORY));

        // then
        Assertions.assertThat(limited.height).isEqualTo(720);
        Assertions.assertThat(this.manifestReads).containsExactly(OTHER_DIRECTORY + "index.mpd");
    }

    @Test
    public void loadsNoOtherTabWhenTheAppListsNoneAboveTheDash() {
        // given
        this.server.put(LISTING, ("{\"data\":{\"collectionResolutions\":[{\"resolution\":480},{\"resolution\":720}],"
                + "\"list\":[" + appRow(480) + "]}}")
            .getBytes(StandardCharsets.UTF_8));

        // when
        PlayAnswer limited = limitOf(720, dash("720,480", OTHER_DIRECTORY));
        int listingsBefore = this.server.hitsOn(LISTING);

        // then
        Assertions.assertThat(playInfoBeyond(limited)).isNull();
        Assertions.assertThat(this.server.hitsOn(LISTING)).isEqualTo(listingsBefore + 1);
    }

    @Test
    public void keepsA1080Dash() {
        // when
        PlayAnswer limited = limitOf(1080, dash("1080,720,480", DIRECTORY));

        // then
        Assertions.assertThat(limited.isLimited()).isFalse();
        Assertions.assertThat(playInfoBeyond(limited)).isNull();
        Assertions.assertThat(this.server.hitsOn("/" + Endpoints.WEBSITE_PLAY)).isZero();
    }

    @Test
    public void looksForMoreThanTheListedHeightOfATallerManifest() {
        Assertions.assertThat(limitOf(720, dash("480", DIRECTORY)).height).isEqualTo(480);
    }

    @Test
    public void takesTheListedHeightOfAnUnreadableManifest() {
        // given
        ManifestHeights unreadable = (manifest) -> {
            throw new IOException("HTTP 503");
        };

        // then
        Assertions.assertThat(limitReading(unreadable, dash("480", DIRECTORY)).height).isEqualTo(480);
        Assertions.assertThat(limitReading(unreadable, dash("1080,480", DIRECTORY)).isLimited()).isFalse();
    }

    @Test
    public void offersTheRealHeightsWhenNoFileIsTaller() throws JSONException {
        // given
        putWebsite(websiteStream(360, SIZE_OF_360P), websiteStream(480, SIZE_OF_480P));

        // when
        PlayAnswer limited = limitOf(480, dash("720,480", DIRECTORY), dash("720,480", DIRECTORY));

        // then
        Assertions.assertThat(playInfoBeyond(limited)).isNull();
        Assertions.assertThat(displayedIn(limited.playInfoWithPlayableHeights())).isEqualTo("480");
    }

    @Test
    public void keepsTheDashWhenThe720RowRepeatsThe480File() {
        // given
        putWebsite(websiteStream(360, SIZE_OF_360P), websiteStream(480, SIZE_OF_480P),
                websiteStream(720, SIZE_OF_480P));

        // when
        PlayAnswer limited = limitOf(480, dash("720,480", DIRECTORY));

        // then
        Assertions.assertThat(playInfoBeyond(limited)).isNull();
    }

    @Test
    public void listsAFileSharedBy480And720OnceAt720WhenItIsLargeEnough() throws JSONException {
        // given
        putWebsite(websiteStream(360, SIZE_OF_360P), websiteStream(480, SIZE_OF_720P),
                websiteStream(720, SIZE_OF_720P));

        // when
        PlayAnswer limited = limitOf(480, dash("480", DIRECTORY));

        // then
        Assertions.assertThat(displayedIn(playInfoBeyond(limited))).isEqualTo("360,720");
    }

    @Test
    public void listsASharedFileOnceAt720WhenItIsMuchLargerThanThe360File() throws JSONException {
        // given
        putWebsite(websiteStream(360, SIZE_OF_CALM_720P / 2), websiteStream(480, SIZE_OF_CALM_720P),
                websiteStream(720, SIZE_OF_CALM_720P));

        // when
        PlayAnswer limited = limitOf(480, dash("480", DIRECTORY));

        // then
        Assertions.assertThat(displayedIn(playInfoBeyond(limited))).isEqualTo("360,720");
    }

    @Test
    public void replacesTheAppRowOfASharedFileWithTheWebsiteRow() throws JSONException {
        // given
        this.server.put("/" + Endpoints.RESOURCE_POSITION_V2, ("{\"data\":{\"list\":[{\"resourceLink\":\""
                + this.server.url("/a.mp4") + "\",\"size\":" + SIZE_OF_720P + "}]}}")
            .getBytes(StandardCharsets.UTF_8));
        this.server.put(LISTING, ("{\"data\":{\"list\":[" + appRow(480) + "]}}").getBytes(StandardCharsets.UTF_8));
        putWebsite(websiteStream(480, SIZE_OF_720P), websiteStream(720, SIZE_OF_720P),
                websiteStream(1080, SIZE_OF_1080P));

        // when
        PlayAnswer limited = limitOf(480, dash("480", DIRECTORY));

        // then
        Assertions.assertThat(displayedIn(playInfoBeyond(limited))).isEqualTo("720,1080");
    }

    private PlayAnswer limitOf(int manifestHeight, String... streams) {
        return limitReading((manifest) -> {
            this.manifestReads.add(manifest.manifestUrl);
            return manifestHeight;
        }, streams);
    }

    private PlayAnswer limitReading(ManifestHeights manifestHeights, String... streams) {
        String playInfo = "{\"data\":{\"streams\":[" + String.join(",", streams) + "]}}";
        return new StreamLimits(this.directFiles, this.lengths).find(PlayAnswer.unlimited(playInfo, "77", 1, 2),
                manifestHeights);
    }

    private String playInfoBeyond(PlayAnswer limited) {
        return this.directFiles.playInfoBeyond(limited, 0);
    }

    private static String displayedIn(String playInfo) throws JSONException {
        return new JSONObject(playInfo).getJSONObject("data").getString("displayResolutions");
    }

    private static String dash(String resolutions, String directory) {
        return "{\"format\":\"DASH\",\"url\":\"" + directory + "index_web.mpd\",\"resolutions\":\"" + resolutions
                + "\",\"duration\":" + EPISODE_SECONDS + ",\"signCookie\":\""
                + PlayInfoFixtures.edgeCacheCookie(directory) + "\"}";
    }

    private static String appRow(int height) {
        return "{\"se\":1,\"ep\":2,\"resolution\":" + height + ",\"resourceId\":\"r" + height
                + "\",\"resourceLink\":\"https://origin.example.com/o.mp4\",\"size\":\"" + SIZE_OF_720P
                + "\",\"duration\":" + EPISODE_SECONDS + "}";
    }

    private static String websiteStream(int height, long size) {
        return "{\"url\":\"https://bcdnxw.example.com/" + size + ".mp4\",\"resolutions\":\"" + height + "\",\"size\":\""
                + size + "\",\"duration\":" + EPISODE_SECONDS + "}";
    }

    private void putWebsite(String... streams) {
        this.server.put("/" + Endpoints.SUBJECT, ("{\"data\":{\"detailUrl\":\"" + this.server.url("/detail/a") + "\"}}")
            .getBytes(StandardCharsets.UTF_8));
        this.server.put("/" + Endpoints.WEBSITE_PLAY,
                ("{\"data\":{\"streams\":[" + String.join(",", streams) + "]}}").getBytes(StandardCharsets.UTF_8));
    }

}
