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
package hx.quality;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.net.Uri;
import hx.gateway.PlayInfoLookup;
import hx.loopback.DashServer;
import hx.okhttp.ApiClient;
import hx.source.MovieBoxSource;
import hx.testing.LocalCdn;
import hx.testing.PlayInfoFixtures;
import hx.testing.PrivateLogs;
import hx.util.Logs;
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

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class TvPlayInfoTest {

    private static final String REQUEST = "https://tv.example.com/wefeed-tv-bff/subject/play-info/v2?subjectId=77&se=2&ep=5";

    private static final String MANIFEST = "https://cdn.example.com/movie/index.mpd";

    private static final byte[] ORIGINAL = ("{\"code\":0,\"data\":{\"title\":\"Episode\","
            + "\"resources\":[{\"resolution\":\"360p\",\"resourceId\":\"0\",\"url\":\"preview.mp4\",\"duration\":600},"
            + "{\"resolution\":\"1080p\",\"resourceId\":\"tv1080\",\"url\":\"preview1080.mp4\",\"duration\":600}]}}")
        .getBytes(StandardCharsets.UTF_8);

    private static final byte[] ORIGINAL_WITHOUT_RESOURCES = "{\"code\":0,\"data\":{\"title\":\"Episode\"}}"
        .getBytes(StandardCharsets.UTF_8);

    private static final String LOW_STREAM_PREFIX = "https://cdn.example.com/low/480p/77/v1/5/";

    private static final String PREVIEW_PREFIX = "https://cdn.example.com/preview/77/v1/5/";

    private static final int PREVIEW_SECONDS = 600;

    private static final int EPISODE_SECONDS = 2900;

    private static final String NOTICE_URL = "https://macdn.aoneroom.com/other/2026/10/10/clip.mp4";

    private static final int NOTICE_BYTES = 824720;

    private static final int NOTICE_SECONDS = 23;

    private static final String LISTING = "/wefeed-mobile-bff/subject-api/resource/v2";

    private static final String POSITION_V2 = "/wefeed-mobile-bff/subject-api/resource-position/v2";

    private static final String UPLOAD_OF_SUBJECT = "/wefeed-mobile-bff/ugc/video/first-by-subject";

    private static final String UPLOAD_DOWNLOADS = "/wefeed-mobile-bff/ugc/video/download";

    private static final long UPLOAD_SIZE = 200_000_000L;

    private static final String SUBJECT = "/wefeed-mobile-bff/subject-api/get";

    private static final String WEBSITE_PLAY = "/wefeed-h5api-bff/subject/play";

    private LocalCdn server;

    private MovieBoxSource source;

    @Before
    public void startServer() throws IOException {
        this.server = new LocalCdn(null);
        ApiClient api = new ApiClient(getClass().getClassLoader(), new OkHttpClient(), this.server.url(""));
        this.source = new MovieBoxSource(api, (path, acceptance) -> null);
    }

    @After
    public void stopServer() {
        this.server.close();
    }

    @Test
    public void replacesDuplicateResourcesWithSignedStreams() throws Exception {
        String answer = PlayInfoFixtures.playInfo(PlayInfoFixtures.cloudFrontCookie("https://cdn.example.com/movie/*"));
        JSONObject playInfo = new JSONObject(answer);
        playInfo.getJSONObject("data").getJSONArray("streams").getJSONObject(0).put("resolutions", "480,720,1080");
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, ORIGINAL, (path, acceptance) -> playInfo.toString(),
                this.source);

        JSONObject data = dataOf(rewritten);
        JSONObject stream = data.getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo(MANIFEST);
        Assertions.assertThat(stream.getString("format")).isEqualTo("DASH");
        Assertions.assertThat(stream.getString("resolutions")).isEqualTo("480,720,1080");
        Assertions.assertThat(data.getJSONArray("resources").length()).isZero();
        Assertions.assertThat(data.getString("title")).isEqualTo("Episode");
    }

    @Test
    public void replacesTheLowStreamWithTheUploadedFilesOfTheSameSize() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, ORIGINAL,
                (path, acceptance) -> signedPlayInfo(LOW_STREAM_PREFIX, EPISODE_SECONDS), this.source);

        // then
        JSONObject data = dataOf(rewritten);
        JSONArray resources = data.getJSONArray("resources");
        Assertions.assertThat(data.getJSONArray("streams").length()).isZero();
        Assertions.assertThat(resources.length()).isEqualTo(2);
        Assertions.assertThat(resources.getJSONObject(0).getString("url")).isEqualTo(this.server.url("/480.mp4"));
        Assertions.assertThat(resources.getJSONObject(0).getString("resolution")).isEqualTo("480p");
        Assertions.assertThat(resources.getJSONObject(1).getString("resolution")).isEqualTo("1080p");
        Assertions.assertThat(resources.getJSONObject(1).getString("url")).isEqualTo(this.server.url("/1080.mp4"));
    }

    @Test
    public void keysTheUploadedFilesToTheTvResourceForSubtitles() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, ORIGINAL,
                (path, acceptance) -> signedPlayInfo(LOW_STREAM_PREFIX, EPISODE_SECONDS), this.source);

        // then
        JSONArray resources = dataOf(rewritten).getJSONArray("resources");
        Assertions.assertThat(resources.getJSONObject(0).getString("resourceId")).isEqualTo("tv1080");
        Assertions.assertThat(resources.getJSONObject(1).getString("resourceId")).isEqualTo("tv1080");
    }

    @Test
    public void keysTheUploadedFilesToTheirOwnIdWithoutTvResources() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, ORIGINAL_WITHOUT_RESOURCES,
                (path, acceptance) -> signedPlayInfo(LOW_STREAM_PREFIX, EPISODE_SECONDS), this.source);

        // then
        JSONArray resources = dataOf(rewritten).getJSONArray("resources");
        Assertions.assertThat(resources.getJSONObject(0).getString("resourceId")).isEqualTo("r480");
        Assertions.assertThat(resources.getJSONObject(1).getString("resourceId")).isEqualTo("u1");
    }

    @Test
    public void replacesAPreviewWithTheFullLengthUploadedFiles() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, ORIGINAL,
                (path, acceptance) -> signedPlayInfo(PREVIEW_PREFIX, PREVIEW_SECONDS), this.source);

        // then
        JSONArray resources = dataOf(rewritten).getJSONArray("resources");
        Assertions.assertThat(resources.length()).isEqualTo(2);
        Assertions.assertThat(resources.getJSONObject(1).getString("url")).isEqualTo(this.server.url("/1080.mp4"));
        Assertions.assertThat(resources.getJSONObject(1).getInt("duration")).isEqualTo(EPISODE_SECONDS);
    }

    @Test
    public void keepsTheTvFilesAndFillsTheHeightsThatRepeatALowerFile() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);
        byte[] original = tvPlayInfo(tvResource("360p", "tv/a.mp4", EPISODE_SECONDS),
                tvResource("480p", "tv/b.mp4", EPISODE_SECONDS), tvResource("1080p", "tv/b.mp4", EPISODE_SECONDS));

        // when
        byte[] rewritten = rewriteLowStream(original, this.source);

        // then
        JSONArray resources = dataOf(rewritten).getJSONArray("resources");
        Assertions.assertThat(urlsOf(resources)).containsExactly("tv/a.mp4", "tv/b.mp4", this.server.url("/1080.mp4"));
        Assertions.assertThat(resources.getJSONObject(2).getString("resolution")).isEqualTo("1080p");
    }

    @Test
    public void leavesOutAHeightThatRepeatsALowerTvFile() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);
        byte[] original = tvPlayInfo(tvResource("480p", "tv/b.mp4", EPISODE_SECONDS),
                tvResource("2160p", "tv/b.mp4", EPISODE_SECONDS));

        // when
        byte[] rewritten = rewriteLowStream(original, this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources")))
            .containsExactly("tv/b.mp4", this.server.url("/1080.mp4"));
    }

    @Test
    public void replacesAShortTvFileWithTheFullLengthDirectFile() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);
        byte[] original = tvPlayInfo(tvResource("480p", "tv/preview.mp4", PREVIEW_SECONDS));

        // when
        byte[] rewritten = rewriteLowStream(original, this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources")))
            .containsExactly(this.server.url("/480.mp4"), this.server.url("/1080.mp4"));
    }

    @Test
    public void keepsATvFileWithoutADuration() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);
        byte[] original = tvPlayInfo(new JSONObject().put("resolution", "480p").put("url", "tv/b.mp4"));

        // when
        byte[] rewritten = rewriteLowStream(original, this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources")))
            .containsExactly("tv/b.mp4", this.server.url("/1080.mp4"));
    }

    @Test
    public void skipsATvResourceWithANullUrl() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);
        byte[] original = tvPlayInfo(new JSONObject().put("resolution", "480p")
            .put("url", JSONObject.NULL)
            .put("duration", EPISODE_SECONDS));

        // when
        byte[] rewritten = rewriteLowStream(original, this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources")))
            .containsExactly(this.server.url("/480.mp4"), this.server.url("/1080.mp4"));
    }

    @Test
    public void keepsTheDirectFilesBesideAnOversizedTvResolution() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);
        byte[] original = tvPlayInfo(tvResource("2147483648p", "tv/b.mp4", EPISODE_SECONDS));

        // when
        byte[] rewritten = rewriteLowStream(original, this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources")))
            .containsExactly(this.server.url("/480.mp4"), this.server.url("/1080.mp4"), "tv/b.mp4");
    }

    @Test
    public void addsTheWebsiteHeightsAsLoopbackFiles() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);
        putWebsite2160();

        // when
        byte[] rewritten = rewriteLowStream(ORIGINAL, this.source);

        // then
        JSONArray resources = dataOf(rewritten).getJSONArray("resources");
        Assertions.assertThat(resources.getJSONObject(resources.length() - 1).getString("resolution"))
            .isEqualTo("2160p");
        Assertions
            .assertThat(DashServer.isLoopbackUrl(resources.getJSONObject(resources.length() - 1).getString("url")))
            .isTrue();
    }

    @Test
    public void replacesPhoneStreamsBelow1080WithTheTallerWebsiteFile() throws Exception {
        // given
        putWebsite2160();
        JSONObject playInfo = new JSONObject(
                signedPlayInfo("https://cdn.example.com/dash/77_2_5_480/", EPISODE_SECONDS));
        JSONArray streams = playInfo.getJSONObject("data").getJSONArray("streams");
        streams.getJSONObject(0).put("resolutions", "720,480");
        streams.put(streams.getJSONObject(0));

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, ORIGINAL, (path, acceptance) -> playInfo.toString(),
                this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources")))
            .containsExactly(DashServer.buildCdnUrl("77", 2, 5, "web2160-idw4k.mp4"));
    }

    @Test
    public void servesTheWebsiteFilesOnAFreePortWhenTheLoopbackPortIsTaken() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);
        putWebsite2160();
        byte[] rewritten;

        // when
        try (ServerSocket taken = new ServerSocket(TvPlayInfo.LOOPBACK_PORT, 1, InetAddress.getByName("127.0.0.1"))) {
            rewritten = rewriteLowStream(ORIGINAL, TvPlayInfo.startLoopbackServer(this.source));
        }

        // then
        List<String> urls = urlsOf(dataOf(rewritten).getJSONArray("resources"));
        Assertions.assertThat(urls)
            .containsExactly(this.server.url("/480.mp4"), this.server.url("/1080.mp4"),
                    DashServer.buildCdnUrl("77", 2, 5, "web2160-idw4k.mp4"));
        Assertions.assertThat(urls.get(2)).doesNotContain(":" + TvPlayInfo.LOOPBACK_PORT + "/");
    }

    @Test
    public void keepsTheSignedLowStreamWhenNoUploadHasTheSameSize() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE + 1);

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, ORIGINAL,
                (path, acceptance) -> signedPlayInfo(LOW_STREAM_PREFIX, EPISODE_SECONDS), this.source);

        // then
        JSONArray streams = dataOf(rewritten).getJSONArray("streams");
        Assertions.assertThat(streams.length()).isEqualTo(1);
        Assertions.assertThat(streams.getJSONObject(0).getString("format")).isEqualTo("DASH");
        Assertions.assertThat(streams.getJSONObject(0).getString("url")).isEqualTo(LOW_STREAM_PREFIX + "index.mpd");
        Assertions.assertThat(streams.getJSONObject(0).getString("resolutions")).isEqualTo("480");
    }

    @Test
    public void keepsATvFileTallerThanTheSignedLowStream() throws Exception {
        // given
        byte[] original = tvPlayInfo(tvResource("480p", "tv/b.mp4", EPISODE_SECONDS),
                tvResource("1080p", "tv/c.mp4", EPISODE_SECONDS));

        // when
        byte[] rewritten = rewriteLowStream(original, this.source);

        // then
        Assertions.assertThat(rewritten).isSameAs(original);
    }

    @Test
    public void keepsTheFullLengthTvFilesInPlaceOfAPreviewStream() throws Exception {
        // given
        byte[] original = tvPlayInfo(tvResource("480p", "tv/b.mp4", EPISODE_SECONDS),
                tvResource("1080p", "tv/c.mp4", EPISODE_SECONDS));

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, original,
                (path, acceptance) -> signedPlayInfo(PREVIEW_PREFIX, PREVIEW_SECONDS), this.source);

        // then
        Assertions.assertThat(rewritten).isSameAs(original);
    }

    @Test
    public void limitsEveryLookupToThePlayBudget() {
        // given
        List<Long> remainingMs = new ArrayList<>();

        // when
        TvPlayInfo.rewrite(REQUEST, ORIGINAL, (path, acceptance) -> {
            remainingMs.add(PlayBudget.remainingMs(Long.MAX_VALUE, 0));
            return null;
        }, this.source);

        // then
        Assertions.assertThat(remainingMs).containsExactly(PlayBudget.TOTAL_MS);
        Assertions.assertThat(PlayBudget.remainingMs(Long.MAX_VALUE, 0)).isEqualTo(Long.MAX_VALUE);
    }

    @Test
    public void playsThePreviewStreamWhenTheTvHasNoFiles() throws Exception {
        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, ORIGINAL_WITHOUT_RESOURCES,
                (path, acceptance) -> signedPlayInfo(PREVIEW_PREFIX, PREVIEW_SECONDS), this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("streams")))
            .containsExactly(PREVIEW_PREFIX + "index.mpd");
        Assertions.assertThat(ShadowLog.getLogsForTag(Logs.TAG))
            .extracting((entry) -> entry.msg)
            .anyMatch((line) -> line.contains(": no full length, app answer " + PREVIEW_SECONDS + " s, direct "));
    }

    @Test
    public void requestsTheSelectedEpisode() {
        PlayInfoLookup lookup = (path, acceptance) -> {
            Uri request = Uri.parse(path);
            Assertions.assertThat(request.getPath()).isEqualTo("/wefeed-mobile-bff/subject-api/play-info/v2");
            Assertions.assertThat(request.getQueryParameter("subjectId")).isEqualTo("77");
            Assertions.assertThat(request.getQueryParameter("se")).isEqualTo("2");
            Assertions.assertThat(request.getQueryParameter("ep")).isEqualTo("5");
            Assertions.assertThat(acceptance.accepts("{\"data\":{\"streams\":[]}}")).isFalse();
            return null;
        };
        Assertions.assertThat(TvPlayInfo.rewrite(REQUEST, ORIGINAL, lookup, this.source)).isSameAs(ORIGINAL);
    }

    @Test
    public void keepsTheTvResponseWhenLookupFails() {
        Assertions.assertThat(TvPlayInfo.rewrite(REQUEST, ORIGINAL, (path, acceptance) -> null, this.source))
            .isSameAs(ORIGINAL);
    }

    @Test
    public void keepsTheTvResponseForUnsignedPlayback() {
        Assertions
            .assertThat(TvPlayInfo.rewrite(REQUEST, ORIGINAL, (path, acceptance) -> PlayInfoFixtures.playInfo(""),
                    this.source))
            .isSameAs(ORIGINAL);
    }

    @Test
    public void keepsTheTvResponseForMalformedPlayback() {
        Assertions
            .assertThat(TvPlayInfo.rewrite(REQUEST, ORIGINAL, (path, acceptance) -> PrivateLogs.UNTERMINATED_JSON,
                    this.source))
            .isSameAs(ORIGINAL);
        PrivateLogs.assertWarnedWithoutContents("TV playback response is invalid");
    }

    @Test
    public void skipsRequestsWithoutAnEpisode() {
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST.replace("&ep=5", ""), ORIGINAL, (path, acceptance) -> {
            throw new AssertionError(path);
        }, this.source);
        Assertions.assertThat(rewritten).isSameAs(ORIGINAL);
    }

    @Test
    public void skipsOtherEndpoints() {
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST.replace("play-info/v2", "resource"), ORIGINAL,
                (path, acceptance) -> {
                    throw new AssertionError(path);
                }, this.source);
        Assertions.assertThat(rewritten).isSameAs(ORIGINAL);
    }

    @Test
    public void replacesTheNoticeClipWithTheDirectFiles() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);
        byte[] original = tvPlayInfo(tvResource("480p", NOTICE_URL, EPISODE_SECONDS),
                tvResource("1080p", NOTICE_URL, EPISODE_SECONDS));

        // when
        byte[] rewritten = rewriteLowStream(original, this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources")))
            .containsExactly(this.server.url("/480.mp4"), this.server.url("/1080.mp4"));
    }

    @Test
    public void recognizesTheNoticeClipOnAnotherHostByItsSize() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);
        this.server.put("/moved/clip.mp4", new byte[NOTICE_BYTES]);
        byte[] original = tvPlayInfo(tvResource("480p", this.server.url("/moved/clip.mp4"), EPISODE_SECONDS));

        // when
        byte[] rewritten = rewriteLowStream(original, this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources")))
            .containsExactly(this.server.url("/480.mp4"), this.server.url("/1080.mp4"));
    }

    @Test
    public void playsTheHlsStreamsInPlaceOfAClipShorterThanTheEpisode() throws Exception {
        // given
        byte[] original = tvPlayInfo(tvResource("720p", "https://new.example.com/a.mp4", NOTICE_SECONDS));

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, original, (path, acceptance) -> hlsPlayInfo("360"), this.source);

        // then
        JSONObject data = dataOf(rewritten);
        Assertions.assertThat(urlsOf(data.getJSONArray("streams"))).containsExactly("https://cdn.example.com/360.m3u8");
        Assertions.assertThat(data.getJSONArray("resources").length()).isZero();
    }

    @Test
    public void playsTheHlsStreamsTallerThanTheTvFile() throws Exception {
        // given
        byte[] original = tvPlayInfo(tvResource("480p", "tv/b.mp4", EPISODE_SECONDS),
                tvResource("720p", "tv/b.mp4", EPISODE_SECONDS));

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, original, (path, acceptance) -> hlsPlayInfo("720"), this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("streams")))
            .containsExactly("https://cdn.example.com/720.m3u8");
    }

    @Test
    public void leavesOutRepeatedHeightsWhenThePhoneStreamsAreShorter() throws Exception {
        // given
        byte[] original = tvPlayInfo(tvResource("480p", "tv/b.mp4", EPISODE_SECONDS),
                tvResource("1080p", "tv/b.mp4", EPISODE_SECONDS));

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, original,
                (path, acceptance) -> signedPlayInfo(PREVIEW_PREFIX, PREVIEW_SECONDS), this.source);

        // then
        JSONArray resources = dataOf(rewritten).getJSONArray("resources");
        Assertions.assertThat(resources.length()).isEqualTo(1);
        Assertions.assertThat(resources.getJSONObject(0).getString("resolution")).isEqualTo("480p");
    }

    @Test
    public void keepsTheTvFilesAsTallAsTheHlsStreams() throws Exception {
        // given
        byte[] original = tvPlayInfo(tvResource("720p", "tv/b.mp4", EPISODE_SECONDS));

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, original, (path, acceptance) -> hlsPlayInfo("720"), this.source);

        // then
        Assertions.assertThat(rewritten).isSameAs(original);
    }

    @Test
    public void leavesNothingToPlayWhenTheNoticeClipIsTheOnlySource() throws Exception {
        // given
        byte[] original = tvPlayInfo(tvResource("480p", NOTICE_URL, NOTICE_SECONDS));

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, original, (path, acceptance) -> null, this.source);

        // then
        JSONObject data = dataOf(rewritten);
        Assertions.assertThat(data.getJSONArray("resources").length()).isZero();
        Assertions.assertThat(data.getJSONArray("streams").length()).isZero();
    }

    @Test
    public void keepsTheEpisodeFilesListedBesideTheNoticeClip() throws Exception {
        // given
        byte[] original = tvPlayInfo(tvResource("480p", "tv/b.mp4", EPISODE_SECONDS),
                tvResource("1080p", NOTICE_URL, EPISODE_SECONDS));

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, original, (path, acceptance) -> null, this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources"))).containsExactly("tv/b.mp4");
    }

    @Test
    public void replacesTheNoticeClipWhenNoApiHostAnswers() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);
        byte[] original = tvPlayInfo(tvResource("480p", NOTICE_URL, EPISODE_SECONDS));

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, original, (path, acceptance) -> null, this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources")))
            .containsExactly(this.server.url("/480.mp4"), this.server.url("/1080.mp4"));
    }

    @Test
    public void removesOnlyTheTvFileThatIsTooSmall() throws Exception {
        // given
        this.server.put("/moved/clip.mp4", new byte[NOTICE_BYTES]);
        byte[] original = tvPlayInfo(tvResource("480p", this.server.url("/moved/clip.mp4"), EPISODE_SECONDS),
                tvResource("1080p", "tv/b.mp4", EPISODE_SECONDS));

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, original, (path, acceptance) -> null, this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources"))).containsExactly("tv/b.mp4");
    }

    @Test
    public void playsThePhoneStreamWhenTheTvRequestIsRefused() throws Exception {
        // given
        byte[] refusal = "{\"code\":403,\"message\":\"premium only\"}".getBytes(StandardCharsets.UTF_8);

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, refusal, (path, acceptance) -> hlsPlayInfo("720"), this.source);

        // then
        Assertions.assertThat(new JSONObject(new String(rewritten, StandardCharsets.UTF_8)).getInt("code")).isZero();
        Assertions.assertThat(dataOf(rewritten).getJSONArray("streams").length()).isEqualTo(1);
    }

    @Test
    public void playsTheDirectFilesWhenTheTvRequestIsRefusedWithoutJson() throws Exception {
        // given
        putEpisodeFiles(UPLOAD_SIZE);

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, "<html>".getBytes(StandardCharsets.UTF_8),
                (path, acceptance) -> null, this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources"))).isNotEmpty();
    }

    @Test
    public void keepsTheTvFilesWhenThePreviewClaimsTheFullLength() throws Exception {
        // given
        byte[] original = tvPlayInfo(tvResource("1080p", "https://tv.example.com/1080.mp4", EPISODE_SECONDS));

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, original,
                (path, acceptance) -> signedPlayInfo("https://cdn.example.com/preview/1/v1/2/", EPISODE_SECONDS),
                this.source);

        // then
        Assertions.assertThat(urlsOf(dataOf(rewritten).getJSONArray("resources")))
            .containsExactly("https://tv.example.com/1080.mp4");
        Assertions.assertThat(new String(rewritten, StandardCharsets.UTF_8)).doesNotContain("/preview/");
    }

    @Test
    public void keepsAShortTrailer() throws Exception {
        // given
        this.server.put("/trailer.mp4", new byte[NOTICE_BYTES]);
        byte[] original = tvPlayInfo(tvResource("480p", this.server.url("/trailer.mp4"), NOTICE_SECONDS));

        // when
        byte[] rewritten = TvPlayInfo.rewrite(REQUEST, original, (path, acceptance) -> null, this.source);

        // then
        Assertions.assertThat(rewritten).isSameAs(original);
    }

    @Test
    public void acceptsUnsignedAndHlsAnswersButNotTheNoticeClip() {
        PlayInfoLookup lookup = (path, acceptance) -> {
            Assertions.assertThat(acceptance.accepts(hlsPlayInfo("720"))).isTrue();
            Assertions.assertThat(acceptance.accepts(PlayInfoFixtures.playInfo(""))).isTrue();
            Assertions.assertThat(acceptance.accepts("{\"data\":{\"streams\":[{\"url\":\"" + NOTICE_URL + "\"}]}}"))
                .isFalse();
            return null;
        };
        Assertions.assertThat(TvPlayInfo.rewrite(REQUEST, ORIGINAL, lookup, this.source)).isSameAs(ORIGINAL);
    }

    private static String hlsPlayInfo(String resolution) {
        return "{\"data\":{\"streams\":[{\"format\":\"HLS\",\"url\":\"https://cdn.example.com/" + resolution
                + ".m3u8\",\"resolutions\":\"" + resolution + "\",\"duration\":" + EPISODE_SECONDS
                + ",\"signCookie\":\"cookie\"}]}}";
    }

    private static JSONObject dataOf(byte[] rewritten) throws JSONException {
        return new JSONObject(new String(rewritten, StandardCharsets.UTF_8)).getJSONObject("data");
    }

    private static byte[] rewriteLowStream(byte[] original, MovieBoxSource source) {
        return TvPlayInfo.rewrite(REQUEST, original,
                (path, acceptance) -> signedPlayInfo(LOW_STREAM_PREFIX, EPISODE_SECONDS), source);
    }

    private static byte[] tvPlayInfo(JSONObject... resources) {
        return ("{\"code\":0,\"data\":{\"title\":\"Episode\",\"resources\":" + new JSONArray(Arrays.asList(resources))
                + "}}")
            .getBytes(StandardCharsets.UTF_8);
    }

    private static JSONObject tvResource(String resolution, String url, int durationSeconds) throws JSONException {
        return new JSONObject().put("resolution", resolution)
            .put("resourceId", "tv" + resolution)
            .put("url", url)
            .put("duration", durationSeconds);
    }

    private static List<String> urlsOf(JSONArray resources) throws JSONException {
        List<String> urls = new ArrayList<>();
        for (int i = 0; i < resources.length(); i++) {
            urls.add(resources.getJSONObject(i).getString("url"));
        }
        return urls;
    }

    private void putWebsite2160() {
        put(SUBJECT, "{\"data\":{\"detailUrl\":\"" + this.server.url("/detail/a") + "\"}}");
        put(WEBSITE_PLAY, "{\"data\":{\"streams\":[{\"id\":\"w4k\",\"url\":\"https://bcdnxw.example.com/2160.mp4\","
                + "\"resolutions\":\"2160\",\"duration\":" + EPISODE_SECONDS + "}]}}");
    }

    private static String signedPlayInfo(String prefix, int durationSeconds) {
        return "{\"data\":{\"streams\":[{\"format\":\"DASH\",\"url\":\"" + prefix
                + "index.mpd\",\"resolutions\":\"1080,720,480\",\"duration\":" + durationSeconds + ",\"signCookie\":\""
                + PlayInfoFixtures.edgeCacheCookie(prefix) + "\"}]}}";
    }

    private void putEpisodeFiles(long uploadSize) {
        put(LISTING, "{\"data\":{\"list\":[{\"se\":2,\"ep\":5,\"resolution\":480,\"resourceId\":\"r480\","
                + "\"resourceLink\":\"https://origin.example.com/480.mp4\",\"size\":\"100000000\",\"duration\":"
                + EPISODE_SECONDS + "},{\"se\":2,\"ep\":5,\"resolution\":1080,\"resourceId\":\"0\","
                + "\"resourceLink\":\"\",\"size\":\"" + UPLOAD_SIZE + "\",\"duration\":" + EPISODE_SECONDS + "}]}}");
        put(POSITION_V2, "{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/480.mp4")
                + "\",\"size\":100000000}]}}");
        put(UPLOAD_OF_SUBJECT, "{\"data\":{\"ugcVideoId\":\"v1\"}}");
        put(UPLOAD_DOWNLOADS, "{\"data\":{\"items\":[{\"resources\":[{\"id\":\"u1\",\"url\":\""
                + this.server.url("/1080.mp4") + "\",\"resolutions\":\"1080\",\"size\":\"" + uploadSize + "\"}]}]}}");
    }

    private void put(String path, String json) {
        this.server.put(path, json.getBytes(StandardCharsets.UTF_8));
    }

}
