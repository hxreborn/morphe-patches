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
import java.time.Duration;

import hx.loopback.DashServer;
import hx.okhttp.ApiClient;
import hx.testing.LocalCdn;
import hx.testing.PrivateLogs;
import hx.util.PlayBudget;
import okhttp3.OkHttpClient;
import org.assertj.core.api.Assertions;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class TvFilesTest {

    private static final String TV_PLAY_INFO = "/" + Endpoints.TV_PLAY_INFO;

    private static final int PREVIEW_SECONDS = 2;

    private static final int FILM_SECONDS = 4;

    private static final int FILM_BYTES = 64 * 1024;

    private static final int NOTICE_BYTES = 1024;

    private static final long SLOW_ANSWER_MS = 5000L;

    private static final String LISTING = "/" + Endpoints.RESOURCE_LIST_V2;

    private static final String PREVIEW = "{\"code\":0,\"data\":{\"title\":\"Film\",\"streams\":[{\"format\":\"DASH\","
            + "\"url\":\"https://cdn.example.com/preview/77/v1/1/index.mpd\",\"duration\":" + PREVIEW_SECONDS + "}]}}";

    private static final String FULL_LENGTH = PREVIEW.replace("/preview/", "/low/480p/");

    private LocalCdn server;

    private ApiClient api;

    private TvFiles tvFiles;

    private StreamLimits streamLimits;

    @Before
    public void startServer() throws IOException {
        this.server = new LocalCdn(null);
        this.api = new ApiClient(getClass().getClassLoader(), new OkHttpClient(), this.server.url(""));
        EpisodeLengths lengths = new EpisodeLengths();
        this.tvFiles = new TvFiles(this.api, lengths);
        this.streamLimits = new StreamLimits(new DirectFiles(this.api, lengths), lengths);
        this.server.put("/360.mp4", new byte[FILM_BYTES]);
        this.server.put("/480.mp4", new byte[FILM_BYTES]);
    }

    @After
    public void stopServer() {
        this.server.close();
    }

    @Test
    public void replacesThePreviewWithTheTvFiles() throws JSONException {
        // given
        putTvFiles(file("480p", "/480.mp4", FILM_SECONDS), file("360p", "/360.mp4", FILM_SECONDS));

        // when
        JSONObject data = new JSONObject(playInfoFor(PREVIEW)).getJSONObject("data");

        // then
        JSONArray streams = data.getJSONArray("streams");
        Assertions.assertThat(data.getString("title")).isEqualTo("Film");
        Assertions.assertThat(data.getString("displayResolutions")).isEqualTo("360,480");
        Assertions.assertThat(streams.length()).isEqualTo(2);
        JSONObject stream = streams.getJSONObject(1);
        Assertions.assertThat(stream.getString("format")).isEqualTo("MP4");
        Assertions.assertThat(stream.getString("id")).isEqualTo("id480p");
        Assertions.assertThat(stream.getString("url")).isEqualTo(DashServer.buildCdnUrl("77", 0, 0, "tv480.mp4"));
        Assertions.assertThat(stream.getString("resolutions")).isEqualTo("480");
        Assertions.assertThat(stream.getString("size")).isEqualTo(String.valueOf(FILM_BYTES));
        Assertions.assertThat(stream.getInt("duration")).isEqualTo(FILM_SECONDS);
        Assertions.assertThat(stream.getString("codecName")).isEqualTo("h264");
        Assertions.assertThat(stream.getString("signCookie")).isEmpty();
    }

    @Test
    public void listsARepeatedFileOnceAtItsLowestHeight() throws JSONException {
        // given
        putTvFiles(file("2160p", "/480.mp4?t=3", FILM_SECONDS), file("1080p", "/480.mp4?t=2", FILM_SECONDS),
                file("480p", "/480.mp4?t=1", FILM_SECONDS));

        // when
        String playInfo = playInfoFor(PREVIEW);

        // then
        Assertions.assertThat(new JSONObject(playInfo).getJSONObject("data").getString("displayResolutions"))
            .isEqualTo("480");
    }

    @Test
    public void leavesOutFilesNoLongerThanThePreview() throws JSONException {
        // given
        putTvFiles(file("360p", "/360.mp4", FILM_SECONDS), file("480p", "/480.mp4", PREVIEW_SECONDS));

        // when
        String playInfo = playInfoFor(PREVIEW);

        // then
        Assertions.assertThat(new JSONObject(playInfo).getJSONObject("data").getString("displayResolutions"))
            .isEqualTo("360");
    }

    @Test
    public void leavesOutNoticeClips() {
        // given
        this.server.put("/clip.mp4", new byte[NOTICE_BYTES]);
        this.server.put("/aoneroom.com/other/clip.mp4", new byte[FILM_BYTES]);
        putTvFiles(file("360p", "/clip.mp4", FILM_SECONDS), file("480p", "/aoneroom.com/other/clip.mp4", FILM_SECONDS));

        // when
        String playInfo = playInfoFor(PREVIEW);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    public void keepsAFileWhoseSizeIsSlowToRead() throws JSONException {
        // given
        this.server.delayRanges(SLOW_ANSWER_MS);
        putTvFiles(file("480p", "/480.mp4", FILM_SECONDS));

        // when
        String playInfo = playInfoFor(PREVIEW);

        // then
        JSONObject stream = new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("resolutions")).isEqualTo("480");
        Assertions.assertThat(stream.getString("size")).isEmpty();
    }

    @Test
    public void leavesOutFilesTheServerRefuses() throws JSONException {
        // given
        putTvFiles(file("360p", "/360.mp4", FILM_SECONDS), file("480p", "/missing.mp4", FILM_SECONDS));

        // when
        String playInfo = playInfoFor(PREVIEW);

        // then
        Assertions.assertThat(new JSONObject(playInfo).getJSONObject("data").getString("displayResolutions"))
            .isEqualTo("360");
    }

    @Test
    public void leavesOutFilesWithoutAHeightOrALink() {
        // given
        putTvFiles(file("auto", "/360.mp4", FILM_SECONDS),
                "{\"resolution\":\"480p\",\"url\":\"\",\"duration\":" + FILM_SECONDS + "}", "null");

        // when
        String playInfo = playInfoFor(PREVIEW);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    public void findsNothingWithoutResources() {
        // given
        this.server.put(TV_PLAY_INFO, "{\"data\":{\"streams\":[]}}".getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoFor(PREVIEW);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    public void findsNothingWhenTheTvApiRefuses() {
        // when
        String playInfo = playInfoFor(PREVIEW);

        // then
        Assertions.assertThat(playInfo).isNull();
        Assertions.assertThat(this.server.hitsOn(TV_PLAY_INFO)).isEqualTo(1);
    }

    @Test
    public void reportsAnUnreadableAnswerWithoutItsContents() {
        // given
        this.server.put(TV_PLAY_INFO, PrivateLogs.UNTERMINATED_JSON.getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoFor(PREVIEW);

        // then
        Assertions.assertThat(playInfo).isNull();
        PrivateLogs.assertWarnedWithoutContents("play-info 77/0/0: TV files not resolved, response not parsed");
    }

    @Test
    public void asksNothingWhenTheStreamIsNoPreview() {
        // given
        putTvFiles(file("480p", "/480.mp4", FILM_SECONDS));

        // when
        String playInfo = playInfoFor(FULL_LENGTH);

        // then
        Assertions.assertThat(playInfo).isNull();
        Assertions.assertThat(this.server.hitsOn(TV_PLAY_INFO)).isZero();
    }

    @Test
    public void resolvesAListedFileToItsTvUrl() throws IOException {
        // given
        putTvFiles(file("360p", "/360.mp4", FILM_SECONDS), file("480p", "/480.mp4", FILM_SECONDS));
        playInfoFor(PREVIEW);

        // when
        Mp4Link link = this.tvFiles.lookUpFile("77", 0, 0, "tv480.mp4");

        // then
        Assertions.assertThat(link.url).isEqualTo(this.server.url("/480.mp4"));
        Assertions.assertThat(this.server.hitsOn(TV_PLAY_INFO)).isEqualTo(1);
    }

    @Test
    public void listsTheFilesForAFileNotYetListed() throws IOException {
        // given
        putTvFiles(file("480p", "/480.mp4", FILM_SECONDS));

        // when
        Mp4Link link = this.tvFiles.lookUpFile("77", 0, 0, "tv480.mp4");

        // then
        Assertions.assertThat(link.url).isEqualTo(this.server.url("/480.mp4"));
    }

    @Test
    public void leavesOtherFileNamesAlone() throws IOException {
        // when
        Mp4Link link = this.tvFiles.lookUpFile("77", 0, 0, "web480.mp4");

        // then
        Assertions.assertThat(link).isNull();
        Assertions.assertThat(this.server.hitsOn(TV_PLAY_INFO)).isZero();
    }

    @Test
    public void asksNothingWithoutALoopbackServer() {
        // given
        putTvFiles(file("480p", "/480.mp4", FILM_SECONDS));
        this.tvFiles.stopServing();

        // when
        String playInfo = playInfoFor(PREVIEW);

        // then
        Assertions.assertThat(playInfo).isNull();
        Assertions.assertThat(this.server.hitsOn(TV_PLAY_INFO)).isZero();
    }

    @Test
    public void leavesOutAFileShorterThanTheListedFilm() {
        // given
        this.server.put(LISTING,
                ("{\"data\":{\"list\":[{\"se\":0,\"ep\":0,\"resolution\":480,\"duration\":" + 2 * FILM_SECONDS + "}]}}")
                    .getBytes(StandardCharsets.UTF_8));
        putTvFiles(file("480p", "/480.mp4", PREVIEW_SECONDS + 1));

        // when
        String playInfo = playInfoFor(PREVIEW);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    public void replacesAPreviewWithoutADuration() throws JSONException {
        // given
        putTvFiles(file("480p", "/480.mp4", FILM_SECONDS));

        // when
        String playInfo = playInfoFor(PREVIEW.replace("\"duration\"", "\"seconds\""));

        // then
        Assertions.assertThat(new JSONObject(playInfo).getJSONObject("data").getString("displayResolutions"))
            .isEqualTo("480");
    }

    @Test
    public void playsTheTvFileWhenTheAppAnswersNoStreams() throws JSONException {
        // given
        putTvFiles(file("480p", "/480.mp4", FILM_SECONDS));

        // when
        String playInfo = playInfoFor("{\"code\":0,\"data\":{\"streams\":[]}}");

        // then
        JSONObject stream = new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getInt("duration")).isEqualTo(FILM_SECONDS);
    }

    @Test
    public void resolvesAHeightToItsLongestFile() throws IOException {
        // given
        putTvFiles(file("480p", "/360.mp4", PREVIEW_SECONDS), file("480p", "/480.mp4", FILM_SECONDS));

        // when
        Mp4Link link = this.tvFiles.lookUpFile("77", 0, 0, "tv480.mp4");

        // then
        Assertions.assertThat(link.url).isEqualTo(this.server.url("/480.mp4"));
    }

    @Test
    public void waitsForNoListingAfterTheBudgetIsSpent() {
        // given
        this.streamLimits = new StreamLimits(
                new DirectFiles(new SlowApi(this.api, Endpoints.RESOURCE_LIST_V2), new EpisodeLengths()),
                new EpisodeLengths());
        putTvFiles(file("480p", "/480.mp4", FILM_SECONDS));
        PlayBudget.start();
        ShadowSystemClock.advanceBy(Duration.ofMillis(PlayBudget.TOTAL_MS));

        // when
        String playInfo;
        try {
            playInfo = new TvFiles(new SlowApi(this.api, Endpoints.TV_PLAY_INFO), new EpisodeLengths())
                .playInfoLongerThan(
                        this.streamLimits.find(PlayAnswer.unlimited(PREVIEW, "77", 0, 0), WithoutCookies.INSTANCE));
        } finally {
            PlayBudget.end();
        }

        // then
        Assertions.assertThat(playInfo).isNull();
        Assertions.assertThat(ShadowLog.getLogs())
            .extracting((entry) -> entry.msg)
            .contains("play-info 77/0/0: episode length not read in 0 ms", "play-info 77/0/0: no TV answer in 0 ms");
    }

    private String playInfoFor(String phoneAnswer) {
        return this.tvFiles.playInfoLongerThan(
                this.streamLimits.find(PlayAnswer.unlimited(phoneAnswer, "77", 0, 0), WithoutCookies.INSTANCE));
    }

    private void putTvFiles(String... files) {
        this.server.put(TV_PLAY_INFO, ("{\"data\":{\"streams\":[],\"resources\":[" + String.join(",", files) + "]}}")
            .getBytes(StandardCharsets.UTF_8));
    }

    private String file(String resolution, String path, int seconds) {
        return "{\"resolution\":\"" + resolution + "\",\"resourceId\":\"id" + resolution + "\",\"url\":\""
                + this.server.url(path) + "\",\"duration\":" + seconds + ",\"codec\":\"h264\"}";
    }

}
