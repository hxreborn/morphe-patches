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
import java.nio.charset.StandardCharsets;

import android.net.Uri;
import hx.gateway.PlayInfoLookup;
import hx.okhttp.ApiClient;
import hx.source.MovieBoxSource;
import hx.testing.LocalCdn;
import hx.testing.PlayInfoFixtures;
import hx.testing.PrivateLogs;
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

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class TvPlayInfoTest {

    private static final String REQUEST = "https://tv.example.com/wefeed-tv-bff/subject/play-info/v2?subjectId=77&se=2&ep=5";

    private static final String MANIFEST = "https://cdn.example.com/movie/index.mpd";

    private static final byte[] ORIGINAL = ("{\"code\":0,\"data\":{\"title\":\"Episode\","
            + "\"resources\":[{\"resolution\":\"360p\",\"resourceId\":\"0\",\"url\":\"preview.mp4\"},"
            + "{\"resolution\":\"1080p\",\"resourceId\":\"tv1080\",\"url\":\"preview.mp4\"}]}}")
        .getBytes(StandardCharsets.UTF_8);

    private static final byte[] ORIGINAL_WITHOUT_RESOURCES = "{\"code\":0,\"data\":{\"title\":\"Episode\"}}"
        .getBytes(StandardCharsets.UTF_8);

    private static final String LOW_STREAM_PREFIX = "https://cdn.example.com/low/480p/77/v1/5/";

    private static final String PREVIEW_PREFIX = "https://cdn.example.com/preview/77/v1/5/";

    private static final int PREVIEW_SECONDS = 600;

    private static final int EPISODE_SECONDS = 2900;

    private static final String LISTING = "/wefeed-mobile-bff/subject-api/resource/v2";

    private static final String POSITION_V2 = "/wefeed-mobile-bff/subject-api/resource-position/v2";

    private static final String UPLOAD_OF_SUBJECT = "/wefeed-mobile-bff/ugc/video/first-by-subject";

    private static final String UPLOAD_DOWNLOADS = "/wefeed-mobile-bff/ugc/video/download";

    private static final long UPLOAD_SIZE = 2048L;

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

    private static JSONObject dataOf(byte[] rewritten) throws JSONException {
        return new JSONObject(new String(rewritten, StandardCharsets.UTF_8)).getJSONObject("data");
    }

    private static String signedPlayInfo(String prefix, int durationSeconds) {
        return "{\"data\":{\"streams\":[{\"format\":\"DASH\",\"url\":\"" + prefix
                + "index.mpd\",\"resolutions\":\"1080,720,480\",\"duration\":" + durationSeconds + ",\"signCookie\":\""
                + PlayInfoFixtures.edgeCacheCookie(prefix) + "\"}]}}";
    }

    private void putEpisodeFiles(long uploadSize) {
        put(LISTING, "{\"data\":{\"list\":[{\"se\":2,\"ep\":5,\"resolution\":480,\"resourceId\":\"r480\","
                + "\"resourceLink\":\"https://origin.example.com/480.mp4\",\"size\":\"1024\",\"duration\":"
                + EPISODE_SECONDS + "},{\"se\":2,\"ep\":5,\"resolution\":1080,\"resourceId\":\"0\","
                + "\"resourceLink\":\"\",\"size\":\"" + UPLOAD_SIZE + "\",\"duration\":" + EPISODE_SECONDS + "}]}}");
        put(POSITION_V2,
                "{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/480.mp4") + "\",\"size\":1024}]}}");
        put(UPLOAD_OF_SUBJECT, "{\"data\":{\"ugcVideoId\":\"v1\"}}");
        put(UPLOAD_DOWNLOADS, "{\"data\":{\"items\":[{\"resources\":[{\"id\":\"u1\",\"url\":\""
                + this.server.url("/1080.mp4") + "\",\"resolutions\":\"1080\",\"size\":\"" + uploadSize + "\"}]}]}}");
    }

    private void put(String path, String json) {
        this.server.put(path, json.getBytes(StandardCharsets.UTF_8));
    }

}
