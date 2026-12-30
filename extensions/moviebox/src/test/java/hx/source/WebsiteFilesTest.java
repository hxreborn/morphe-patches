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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import hx.loopback.DashServer;
import hx.okhttp.ApiClient;
import hx.testing.LocalCdn;
import hx.util.Logs;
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
import org.robolectric.shadows.ShadowLog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class WebsiteFilesTest {

    private static final String SUBJECT = "/" + Endpoints.SUBJECT;

    private static final String PLAY = "/" + Endpoints.WEBSITE_PLAY;

    private static final String WEBSITE_FILE = "https://bcdnxw.example.com/resource/1080.mp4";

    private static final String ONE_STREAM = "{\"data\":{\"streams\":[{\"id\":\"s1\",\"url\":\"" + WEBSITE_FILE
            + "\",\"resolutions\":\"1080\"}]}}";

    private static final String PLAY_V2_REQUIRED = "{\"code\":403,\"reason\":\"PLAY_V2_REQUIRED\","
            + "\"message\":\"PLAY_V2_REQUIRED\"}";

    private static final String PUBLISHED = "/published.json";

    private static final String UNREACHABLE_SITE = "http://127.0.0.1:1";

    private static final String MOANA = "784222266707137040";

    private static final String MOANA_PAGE = "/detail/KHgXxMgKVV";

    private static final int EPISODES = 8;

    private LocalCdn server;

    private WebsiteFiles websiteFiles;

    @Before
    public void startServer() throws IOException {
        this.server = new LocalCdn(null);
        this.websiteFiles = websiteFilesWithFallback(this.server.url(""));
    }

    @After
    public void stopServer() {
        this.server.close();
    }

    @Test
    public void servesEachWebsiteStreamThroughTheLoopbackServer() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        putPlay("{\"data\":{\"streams\":[{\"id\":\"s1\",\"url\":\"" + WEBSITE_FILE + "\",\"resolutions\":\"1080\","
                + "\"size\":\"2048\",\"duration\":6261,\"codecName\":\"h264\"}]}}");

        // when
        List<JSONObject> streams = this.websiteFiles.fetchStreams("77", 0, 0);

        // then
        Assertions.assertThat(streams).hasSize(1);
        JSONObject stream = streams.get(0);
        Assertions.assertThat(stream.getString("url"))
            .isEqualTo(DashServer.buildCdnUrl("77", 0, 0, "web1080-ids1.mp4"));
        Assertions.assertThat(stream.getString("resolutions")).isEqualTo("1080");
        Assertions.assertThat(stream.getInt("duration")).isEqualTo(6261);
        Mp4Link file = this.websiteFiles.knownFile("77", 0, 0, "web1080-ids1.mp4");
        Assertions.assertThat(file.url).isEqualTo(WEBSITE_FILE);
        Assertions.assertThat(file.referer).isEqualTo(this.server.url("/detail/moana-abc"));
        Assertions.assertThat(this.websiteFiles.knownFile("77", 0, 1, "web1080-ids1.mp4")).isNull();
    }

    @Test
    public void givesTwoStreamsOfOneHeightWithoutIdsTheirOwnLoopbackFiles() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/memoir-abc"));
        putPlay("{\"data\":{\"streams\":[{\"url\":\"https://bcdnxw.example.com/a.mp4\","
                + "\"resolutions\":\"720\"},{\"url\":\"https://bcdnxw.example.com/b.mp4\","
                + "\"resolutions\":\"720\"}]}}");

        // when
        List<JSONObject> streams = this.websiteFiles.fetchStreams("77", 0, 0);

        // then
        Assertions.assertThat(streams.get(0).getString("url"))
            .isEqualTo(DashServer.buildCdnUrl("77", 0, 0, "web720.mp4"));
        Assertions.assertThat(streams.get(1).getString("url"))
            .isEqualTo(DashServer.buildCdnUrl("77", 0, 0, "web720-2.mp4"));
        Assertions.assertThat(this.websiteFiles.knownFile("77", 0, 0, "web720-2.mp4").url)
            .isEqualTo("https://bcdnxw.example.com/b.mp4");
        Assertions.assertThat(streams.get(1).getString("id")).isEqualTo("web720-2");
    }

    @Test
    public void namesStreamsWithAndWithoutIdsApart() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/memoir-abc"));
        putPlay("{\"data\":{\"streams\":[{\"url\":\"https://bcdnxw.example.com/a.mp4\",\"resolutions\":\"720\"},"
                + "{\"url\":\"https://bcdnxw.example.com/b.mp4\",\"resolutions\":\"720\"},"
                + "{\"id\":\"2\",\"url\":\"https://bcdnxw.example.com/c.mp4\",\"resolutions\":\"720\"}]}}");

        // when
        List<JSONObject> streams = this.websiteFiles.fetchStreams("77", 0, 0);

        // then
        Assertions.assertThat(this.websiteFiles.knownFile("77", 0, 0, "web720-2.mp4").url)
            .isEqualTo("https://bcdnxw.example.com/b.mp4");
        Assertions.assertThat(this.websiteFiles.knownFile("77", 0, 0, "web720-id2.mp4").url)
            .isEqualTo("https://bcdnxw.example.com/c.mp4");
        Assertions.assertThat(streams).extracting((stream) -> stream.optString("url")).doesNotHaveDuplicates();
    }

    @Test
    public void keepsEachLoopbackFileOnItsStreamWhenTheWebsiteReordersThem() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/memoir-abc"));
        putPlay("{\"data\":{\"streams\":[{\"id\":\"a\",\"url\":\"https://bcdnxw.example.com/a.mp4\","
                + "\"resolutions\":\"720\"},{\"id\":\"b\",\"url\":\"https://bcdnxw.example.com/b.mp4\","
                + "\"resolutions\":\"720\"}]}}");
        this.websiteFiles.fetchStreams("77", 0, 0);
        putPlay("{\"data\":{\"streams\":[{\"id\":\"b\",\"url\":\"https://bcdnxw.example.com/b.mp4\","
                + "\"resolutions\":\"720\"},{\"id\":\"a\",\"url\":\"https://bcdnxw.example.com/a.mp4\","
                + "\"resolutions\":\"720\"}]}}");

        // when
        this.websiteFiles.fetchStreams("77", 0, 0);

        // then
        Assertions.assertThat(this.websiteFiles.knownFile("77", 0, 0, "web720-ida.mp4").url)
            .isEqualTo("https://bcdnxw.example.com/a.mp4");
        Assertions.assertThat(this.websiteFiles.knownFile("77", 0, 0, "web720-idb.mp4").url)
            .isEqualTo("https://bcdnxw.example.com/b.mp4");
    }

    @Test
    public void reusesTheStreamsOfAnEpisodeWithoutAskingTheWebsiteAgain() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        putPlay("{\"data\":{\"streams\":[{\"id\":\"s1\",\"url\":\"" + WEBSITE_FILE + "\",\"resolutions\":\"1080\"}]}}");

        // when
        this.websiteFiles.streamsOf("77", 0, 0);
        List<JSONObject> streams = this.websiteFiles.streamsOf("77", 0, 0);

        // then
        Assertions.assertThat(streams).hasSize(1);
        Assertions.assertThat(this.server.hitsOn(PLAY)).isEqualTo(1);
    }

    @Test
    public void skipsStreamsWithoutALinkOrHeight() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        putPlay("{\"data\":{\"streams\":[{\"url\":\"\",\"resolutions\":\"1080\"},{\"url\":\"" + WEBSITE_FILE
                + "\",\"resolutions\":\"\"}]}}");

        // when
        List<JSONObject> streams = this.websiteFiles.fetchStreams("77", 0, 0);

        // then
        Assertions.assertThat(streams).isEmpty();
        Assertions.assertThat(this.websiteFiles.knownFile("77", 0, 0, "web1080.mp4")).isNull();
    }

    @Test
    public void computesTheDetailPageOfATitleTheApiListsNoneFor() throws IOException, JSONException {
        // given
        putSubject("");
        this.server.put(MOANA_PAGE, new byte[0]);
        putPlay(ONE_STREAM);
        this.server.requireReferer(PLAY, this.server.url(MOANA_PAGE),
                PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));
        WebsiteFiles files = websiteFilesWithFallback(this.server.url(""), this.server.url(""));

        // when
        List<JSONObject> streams = files.fetchStreams(MOANA, 0, 0);

        // then
        Assertions.assertThat(streams).hasSize(1);
        Assertions.assertThat(files.knownFile(MOANA, 0, 0, "web1080-ids1.mp4").referer)
            .isEqualTo(this.server.url(MOANA_PAGE));
    }

    @Test
    public void computesTheDetailPageWhenTheApiRefusesTheTitle() {
        // when
        String page = this.websiteFiles.lookUpDetailUrl("5154075108704669480");

        // then
        Assertions.assertThat(page).isEqualTo("https://fallback.example/detail/ChBgfByIJ86");
    }

    @Test
    public void computesTheDetailPageWhenTheApiNeverAnswers() {
        // given
        CountDownLatch neverAnswered = new CountDownLatch(1);
        MobileApi api = new MobileApi() {
            @Override
            public String url(String path) {
                return path;
            }

            @Override
            public String get(String url) throws IOException {
                try {
                    neverAnswered.await();
                } catch (InterruptedException ex) {
                    throw new IOException(ex);
                }
                return "";
            }
        };

        // when
        String page = new WebsiteFiles(api, "https://fallback.example", "https://fallback.example",
                new PublishedHeaders(this.server.url(PUBLISHED)))
            .lookUpDetailUrl("5154075108704669480");

        // then
        Assertions.assertThat(page).isEqualTo("https://fallback.example/detail/ChBgfByIJ86");
    }

    @Test
    public void computesTheDetailPageOfATitleTheApiHasNoDataFor() throws IOException, JSONException {
        // given
        this.server.put(SUBJECT, "{\"code\":404}".getBytes(StandardCharsets.UTF_8));

        // when
        String page = this.websiteFiles.lookUpDetailUrl("5154075108704669480");

        // then
        Assertions.assertThat(page).isEqualTo("https://fallback.example/detail/ChBgfByIJ86");
    }

    @Test
    public void followsAMoveOfTheComputedDetailPage() throws IOException, JSONException {
        // given
        putSubject("");
        this.server.redirect(MOANA_PAGE, "/moved" + MOANA_PAGE);
        putPlay(ONE_STREAM);
        this.server.requireReferer(PLAY, this.server.url("/moved" + MOANA_PAGE),
                PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));
        WebsiteFiles files = websiteFilesWithFallback(this.server.url(""), this.server.url(""));

        // when
        List<JSONObject> streams = files.fetchStreams(MOANA, 0, 0);

        // then
        Assertions.assertThat(streams).hasSize(1);
    }

    @Test
    public void prefersTheDetailPageTheApiLists() throws IOException, JSONException {
        // given
        putSubject("https://moviebox.example/detail/moana-KHgXxMgKVV");

        // when
        String page = this.websiteFiles.lookUpDetailUrl(MOANA);

        // then
        Assertions.assertThat(page).isEqualTo("https://moviebox.example/detail/moana-KHgXxMgKVV");
    }

    @Test
    public void sendsTheHeadersAndQueryOfTheSitePlayer() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        putPlay(ONE_STREAM);

        // when
        this.websiteFiles.fetchStreams("77", 0, 0);

        // then
        Assertions.assertThat(this.server.lastHeadersOn(PLAY))
            .contains("x-fetc-url: h5sec\u00a0", "x-fetch-thief: everyday\u00a0", "x-fetch-thief1: everyday1\u00a0",
                    "sec-fetch-site: same-origin", "x-vip-restrict: 0")
            .noneMatch((header) -> header.startsWith("x-play-query"));
        Assertions.assertThat(this.server.lastQueryOn(PLAY))
            .isEqualTo("subjectId=77&se=0&ep=0&seep=all&detailPath=moana-abc&streamSignType=1");
    }

    @Test
    public void asksTheWebsiteNothingForAnIdThatIsNotANumber() throws IOException, JSONException {
        // given
        putSubject("");

        // when
        List<JSONObject> streams = this.websiteFiles.fetchStreams("moana", 1, 2);

        // then
        Assertions.assertThat(streams).isEmpty();
        Assertions.assertThat(this.server.hitsOn(PLAY)).isZero();
    }

    @Test
    public void looksUpTheDetailPageOncePerTitle() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/panchayat-abc"));
        putPlay("{\"data\":{\"streams\":[]}}");

        // when
        this.websiteFiles.fetchStreams("77", 1, 1);
        this.websiteFiles.fetchStreams("77", 1, 2);

        // then
        Assertions.assertThat(this.server.hitsOn(SUBJECT)).isEqualTo(1);
        Assertions.assertThat(this.server.hitsOn(PLAY)).isEqualTo(2);
    }

    @Test
    public void asksTheWebsiteAgainForAFileItHasNotListedInThisProcess() throws IOException {
        // given
        putSubject(this.server.url("/detail/panchayat-abc"));
        putPlay("{\"data\":{\"streams\":[{\"id\":\"s1\",\"url\":\"" + WEBSITE_FILE + "\",\"resolutions\":\"1080\"}]}}");

        // when
        Mp4Link file = this.websiteFiles.lookUpFile("77", 1, 2, "web1080-ids1.mp4");

        // then
        Assertions.assertThat(file.url).isEqualTo(WEBSITE_FILE);
        Assertions.assertThat(file.referer).isEqualTo(this.server.url("/detail/panchayat-abc"));
        Assertions.assertThat(this.server.hitsOn(PLAY)).isEqualTo(1);
    }

    @Test
    public void reusesAListedFileWithoutAskingTheWebsiteAgain() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/panchayat-abc"));
        putPlay("{\"data\":{\"streams\":[{\"id\":\"s1\",\"url\":\"" + WEBSITE_FILE + "\",\"resolutions\":\"1080\"}]}}");
        this.websiteFiles.fetchStreams("77", 1, 2);

        // when
        this.websiteFiles.lookUpFile("77", 1, 2, "web1080-ids1.mp4");

        // then
        Assertions.assertThat(this.server.hitsOn(PLAY)).isEqualTo(1);
    }

    @Test(expected = IOException.class)
    public void failsForAFileTheWebsiteNoLongerLists() throws IOException {
        // given
        putSubject(this.server.url("/detail/panchayat-abc"));
        putPlay("{\"data\":{\"streams\":[]}}");

        // when
        this.websiteFiles.lookUpFile("77", 1, 2, "web1080.mp4");
    }

    @Test
    public void asksTheWebsiteNothingForAnotherFileName() throws IOException {
        // when
        Mp4Link file = this.websiteFiles.lookUpFile("77", 1, 2, "index_web.mpd");

        // then
        Assertions.assertThat(file).isNull();
        Assertions.assertThat(this.server.hitsOn(SUBJECT)).isZero();
    }

    @Test(expected = IOException.class)
    public void failsWhenTheWebsiteRefusesThePlayRequest() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/moana-abc"));

        // when
        this.websiteFiles.fetchStreams("77", 0, 0);
    }

    @Test
    public void asksForStreamsFromTheAddressTheDetailPageMovedTo() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        this.server.redirect("/detail/moana-abc", this.server.url("/moved/detail/moana-abc"));
        putPlay("{\"data\":{\"streams\":[{\"id\":\"s1\",\"url\":\"" + WEBSITE_FILE + "\",\"resolutions\":\"1080\"}]}}");
        this.server.requireReferer(PLAY, this.server.url("/moved/detail/moana-abc"),
                PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));

        // when
        List<JSONObject> streams = this.websiteFiles.fetchStreams("77", 0, 0);

        // then
        Assertions.assertThat(streams).hasSize(1);
        Assertions.assertThat(this.websiteFiles.knownFile("77", 0, 0, "web1080-ids1.mp4").referer)
            .isEqualTo(this.server.url("/moved/detail/moana-abc"));
    }

    @Test
    public void followsARelativeMoveOfTheDetailPageOncePerTitle() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/panchayat-abc"));
        this.server.redirect("/detail/panchayat-abc", "/moved/detail/panchayat-abc");
        putPlay("{\"data\":{\"streams\":[]}}");
        this.server.requireReferer(PLAY, this.server.url("/moved/detail/panchayat-abc"),
                PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));

        // when
        this.websiteFiles.fetchStreams("77", 1, 1);
        this.websiteFiles.fetchStreams("77", 1, 2);

        // then
        Assertions.assertThat(this.server.hitsOn("/detail/panchayat-abc")).isEqualTo(1);
        Assertions.assertThat(this.server.hitsOn(PLAY)).isEqualTo(2);
    }

    @Test
    public void checksTheDetailPageOnceForEpisodesLookedUpTogether() throws Exception {
        // given
        putSubject(this.server.url("/detail/panchayat-abc"));
        this.server.redirect("/detail/panchayat-abc", "/moved/detail/panchayat-abc");
        putPlay("{\"data\":{\"streams\":[]}}");
        ExecutorService lookups = Executors.newFixedThreadPool(EPISODES);
        List<Future<List<JSONObject>>> episodes = new ArrayList<>();

        // when
        for (int episode = 1; episode <= EPISODES; episode++) {
            int number = episode;
            episodes.add(lookups.submit(() -> this.websiteFiles.fetchStreams("77", 1, number)));
        }
        for (Future<List<JSONObject>> episode : episodes) {
            episode.get(10, TimeUnit.SECONDS);
        }
        lookups.shutdown();

        // then
        Assertions.assertThat(this.server.hitsOn("/detail/panchayat-abc")).isEqualTo(1);
        Assertions.assertThat(this.server.hitsOn(PLAY)).isEqualTo(EPISODES);
    }

    @Test
    public void asksForTheFallbackPageWhenTheListedSiteIsUnreachable() throws IOException, JSONException {
        // given
        putSubject(UNREACHABLE_SITE + "/detail/alya-abc");
        putPlay(ONE_STREAM);
        this.server.requireReferer(PLAY, "https://fallback.example/detail/alya-abc",
                PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));

        // when
        List<JSONObject> streams = this.websiteFiles.fetchStreams("77", 1, 5);

        // then
        Assertions.assertThat(streams).hasSize(1);
        Assertions.assertThat(this.websiteFiles.knownFile("77", 1, 5, "web1080-ids1.mp4").referer)
            .isEqualTo("https://fallback.example/detail/alya-abc");
    }

    @Test
    public void asksTheFallbackServerForTheMovedPageWhenItsSiteIsUnreachable() throws IOException, JSONException {
        // given
        String movedPage = UNREACHABLE_SITE + "/moved/detail/alya-abc";
        putSubject(this.server.url("/detail/alya-abc"));
        this.server.redirect("/detail/alya-abc", movedPage);
        putPlay(ONE_STREAM);
        this.server.requireReferer(PLAY, movedPage, PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));

        // when
        List<JSONObject> streams = this.websiteFiles.fetchStreams("77", 1, 5);

        // then
        Assertions.assertThat(streams).hasSize(1);
        Assertions.assertThat(this.websiteFiles.knownFile("77", 1, 5, "web1080-ids1.mp4").referer).isEqualTo(movedPage);
    }

    @Test
    public void asksTheFallbackServerForTheSamePageWhenTheSiteFailsThePlayRequest() throws IOException, JSONException {
        try (LocalCdn site = new LocalCdn(null)) {
            // given
            String page = site.url("/detail/alya-abc");
            putSubject(page);
            putPlay(ONE_STREAM);
            this.server.requireReferer(PLAY, page, PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));

            // when
            List<JSONObject> streams = this.websiteFiles.fetchStreams("77", 1, 5);

            // then
            Assertions.assertThat(streams).hasSize(1);
            Assertions.assertThat(site.hitsOn(PLAY)).isEqualTo(1);
            Assertions.assertThat(this.websiteFiles.knownFile("77", 1, 5, "web1080-ids1.mp4").referer).isEqualTo(page);
        }
    }

    @Test
    public void asksTheListedSiteWhenItsPageCheckAndTheFallbackFail() throws IOException, JSONException {
        // given
        String listedPage = this.server.url("/detail/alya-abc");
        WebsiteFiles files = websiteFilesWithFallback(UNREACHABLE_SITE);
        putSubject(listedPage);
        this.server.redirect("/detail/alya-abc", UNREACHABLE_SITE + "/detail/alya-abc");
        putPlay(ONE_STREAM);
        this.server.requireReferer(PLAY, listedPage, PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));

        // when
        List<JSONObject> streams = files.fetchStreams("77", 1, 5);

        // then
        Assertions.assertThat(streams).hasSize(1);
        Assertions.assertThat(files.knownFile("77", 1, 5, "web1080-ids1.mp4").referer).isEqualTo(listedPage);
    }

    @Test
    public void logsTheReasonAndRefererHostOfARefusedPlayRequest() throws JSONException {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        this.server.requireReferer(PLAY, "https://moviebox.example/detail/moana-abc",
                PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));

        // when
        Throwable refusal = Assertions.catchThrowable(() -> this.websiteFiles.fetchStreams("77", 0, 0));

        // then
        Assertions.assertThat(refusal).hasMessageContaining("HTTP 403 PLAY_V2_REQUIRED");
        Assertions.assertThat(ShadowLog.getLogsForTag(Logs.TAG))
            .extracting((log) -> log.msg)
            .contains("website play 77/0/0: HTTP 403 PLAY_V2_REQUIRED, referer host 127.0.0.1");
    }

    @Test
    public void logsTheCodeAndStreamCountOfAnsweredPlayRequest() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        putPlay("{\"code\":0,\"data\":{\"streams\":[]}}");

        // when
        this.websiteFiles.fetchStreams("77", 0, 0);

        // then
        Assertions.assertThat(ShadowLog.getLogsForTag(Logs.TAG))
            .extracting((log) -> log.msg)
            .contains("website play 77/0/0: HTTP 200, code 0, 0 streams, referer host 127.0.0.1");
    }

    @Test
    public void refusesTheUpgradeNoticeLabelledAsAFile() {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        putPlay("{\"code\":0,\"data\":{\"streams\":[{\"id\":\"1\",\"url\":\"https://macdn.aoneroom.com/other/a.mp4\","
                + "\"resolutions\":\"1080\"}]}}");

        // when
        Throwable refusal = Assertions.catchThrowable(() -> this.websiteFiles.fetchStreams("77", 0, 0));

        // then
        Assertions.assertThat(refusal).hasMessageContaining("HTTP 200 UPGRADE_NOTICE");
        Assertions.assertThat(ShadowLog.getLogsForTag(Logs.TAG))
            .extracting((log) -> log.msg)
            .contains("website play 77/0/0: HTTP 200 UPGRADE_NOTICE, referer host 127.0.0.1");
    }

    @Test
    public void asksAgainWithTheRequiredHeadersAfterALockedAnswer() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        putPlay("{\"code\":0,\"data\":{\"streams\":[{\"id\":\"1\",\"url\":\"" + WEBSITE_FILE
                + "\",\"resolutions\":\"480\"},{\"id\":\"2\",\"url\":\"\",\"resolutions\":\"1080\","
                + "\"vipLocked\":true}]}}");

        // when
        List<JSONObject> streams = this.websiteFiles.fetchStreams("77", 0, 0);

        // then
        Assertions.assertThat(streams).hasSize(1);
        Assertions.assertThat(this.server.hitsOn(PLAY)).isEqualTo(2);
        Assertions.assertThat(this.server.lastHeadersOn(PLAY))
            .contains("x-fetch-thief: everyday\u00a0")
            .noneMatch((header) -> header.startsWith("User-Agent:"));
        Assertions.assertThat(this.server.lastQueryOn(PLAY)).isEqualTo("subjectId=77&se=0&ep=0&seep=all");
    }

    @Test
    public void asksWithThePublishedHeadersAfterARefusal() {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        putPlay(ONE_STREAM);
        this.server.requireReferer(PLAY, "https://refused.example", PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));
        publish("{\"x-new-check\":\"open\\u00a0\"}");

        // when
        Throwable refusal = Assertions.catchThrowable(() -> this.websiteFiles.fetchStreams("77", 0, 0));

        // then
        Assertions.assertThat(refusal).hasMessageContaining("HTTP 403");
        Assertions.assertThat(this.server.lastHeadersOn(PLAY))
            .contains("x-new-check: open\u00a0")
            .noneMatch((header) -> header.startsWith("x-fetch-thief"));
    }

    @Test
    public void asksWithThePublishedQueryAfterARefusal() {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        putPlay(ONE_STREAM);
        this.server.requireReferer(PLAY, "https://refused.example", PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));
        publish("{\"x-new-check\":\"open\",\"x-play-query\":\"part=1&kind=full\"}");

        // when
        Throwable refusal = Assertions.catchThrowable(() -> this.websiteFiles.fetchStreams("77", 0, 0));

        // then
        Assertions.assertThat(refusal).hasMessageContaining("HTTP 403");
        Assertions.assertThat(this.server.lastQueryOn(PLAY)).isEqualTo("subjectId=77&se=0&ep=0&part=1&kind=full");
        Assertions.assertThat(this.server.lastHeadersOn(PLAY)).contains("x-new-check: open");
    }

    @Test
    public void asksWithTheAcceptedHeadersFirstAfterARestart() throws IOException, JSONException {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        putPlay(ONE_STREAM);
        this.server.requireHeader(PLAY, "x-new-check: open\u00a0", PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));
        publish("{\"x-new-check\":\"open\\u00a0\"}");
        this.websiteFiles.fetchStreams("77", 0, 0);
        int requestsBeforeRestart = this.server.hitsOn(PLAY);

        // when
        List<JSONObject> streams = websiteFilesWithFallback(this.server.url("")).fetchStreams("77", 0, 0);

        // then
        Assertions.assertThat(streams).hasSize(1);
        Assertions.assertThat(this.server.hitsOn(PLAY)).isEqualTo(requestsBeforeRestart + 1);
        Assertions.assertThat(this.server.hitsOn(PUBLISHED)).isEqualTo(1);
    }

    @Test
    public void forgetsRefusedPublishedHeadersAfterARestart() {
        // given
        putSubject(this.server.url("/detail/moana-abc"));
        putPlay(ONE_STREAM);
        this.server.requireHeader(PLAY, "x-new-check: open", PLAY_V2_REQUIRED.getBytes(StandardCharsets.UTF_8));
        publish("{\"x-new-check\":\"wrong\"}");

        // when
        Throwable refusal = Assertions.catchThrowable(() -> this.websiteFiles.fetchStreams("77", 0, 0));

        // then
        Assertions.assertThat(refusal).hasMessageContaining("HTTP 403");
        Assertions.assertThat(new PublishedHeaders(this.server.url(PUBLISHED)).latest())
            .isEqualTo(PublishedHeaders.BUILT_IN);
    }

    private void publish(String json) {
        this.server.put(PUBLISHED, json.getBytes(StandardCharsets.UTF_8));
    }

    private WebsiteFiles websiteFilesWithFallback(String playOrigin) {
        return websiteFilesWithFallback("https://fallback.example", playOrigin);
    }

    private WebsiteFiles websiteFilesWithFallback(String site, String playOrigin) {
        ApiClient api = new ApiClient(getClass().getClassLoader(), new OkHttpClient(), this.server.url(""));
        return new WebsiteFiles(api, site, playOrigin, new PublishedHeaders(this.server.url(PUBLISHED)));
    }

    private void putSubject(String detailUrl) {
        this.server.put(SUBJECT, ("{\"data\":{\"detailUrl\":\"" + detailUrl + "\"}}").getBytes(StandardCharsets.UTF_8));
    }

    private void putPlay(String json) {
        this.server.put(PLAY, json.getBytes(StandardCharsets.UTF_8));
    }

}
