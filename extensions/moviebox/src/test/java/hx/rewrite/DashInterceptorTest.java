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
package hx.rewrite;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import hx.gateway.PlayInfoLookup;
import hx.loopback.DashServer;
import hx.okhttp.ApiClient;
import hx.source.MovieBoxSource;
import hx.testing.LocalCdn;
import hx.testing.PlayInfoFixtures;
import hx.util.Logs;
import hx.util.PlayBudget;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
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
public final class DashInterceptorTest {

    private static final String PROFILE = "/wefeed-mobile-bff/user-api/profile";

    private static final String PLAY_INFO = "/wefeed-mobile-bff/subject-api/play-info/v2";

    private static final String RESOURCE_LIST = "/wefeed-mobile-bff/subject-api/resource/v2";

    private static final String V1_RESOURCE_LIST = "/wefeed-mobile-bff/subject-api/resource";

    private static final String BOTTOM_TAB = "/wefeed-mobile-bff/subject-api/bottom-tab";

    private static final String OPERATING_PAGE = "/wefeed-mobile-bff/tab-operating-page";

    private static final String SKU_PROMOTION = "/wefeed-mobile-bff/activity/marketing/sku-promotion";

    private static final String MEMBER = "{\"data\":{\"daysLeft\":3,\"memberType\":\"FREE\","
            + "\"expiryDate\":\"2026-01-01\"}}";

    private static final String DIRECT_FILE_POSITION = "/wefeed-mobile-bff/subject-api/resource-position/v2";

    private static final String SUBJECT = "/wefeed-mobile-bff/subject-api/get";

    private static final String WEBSITE_PLAY = "/wefeed-h5api-bff/subject/play";

    private static final String TV_PLAY_INFO = "/wefeed-tv-bff/subject/play-info/v2";

    private static final int PREVIEW_SECONDS = 2;

    private static final int FILM_SECONDS = 4;

    private static final int FILM_BYTES = 64 * 1024;

    private static final String REFUSAL = "{\"code\":1,\"message\":\"refused\"}";

    private static final String UNSIGNED_PLAY_INFO = "{\"data\":{\"streams\":[{\"url\":"
            + "\"https://origin.example.com/a.mp4\",\"resolutions\":\"720\",\"size\":100,\"signCookie\":\"\"}]}}";

    private final ClassLoader loader = getClass().getClassLoader();

    private final List<Long> lookupBudgetsMs = new ArrayList<>();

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
    public void extendsTheMembershipInTheProfileResponse() throws JSONException, IOException {
        // given
        this.server.put(PROFILE, MEMBER.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetch(PROFILE, true, Collections.emptySet());

        // then
        Assertions.assertThat(new JSONObject(body).getJSONObject("data").getInt("daysLeft")).isEqualTo(9999);
    }

    @Test
    public void leavesTheProfileResponseAloneWithoutPremium() throws IOException {
        // given
        this.server.put(PROFILE, MEMBER.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetchWithoutPremium(PROFILE);

        // then
        Assertions.assertThat(body).isEqualTo(MEMBER);
    }

    @Test
    public void leavesOtherResponsesAlone() throws IOException {
        // given
        this.server.put("/other", MEMBER.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetch("/other", true, Collections.emptySet());

        // then
        Assertions.assertThat(body).isEqualTo(MEMBER);
    }

    @Test
    public void pointsSignedStreamsAtTheManifest() throws JSONException, IOException {
        // given
        String cookie = PlayInfoFixtures.cloudFrontCookie("https://sacdn.example.com/abc/*");
        this.server.put(PLAY_INFO, PlayInfoFixtures.playInfo(cookie).getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetch(PLAY_INFO + "?subjectId=77&se=0&ep=0", true, Collections.emptySet());

        // then
        JSONObject stream = new JSONObject(body).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo("https://sacdn.example.com/abc/index.mpd");
        Assertions.assertThat(stream.getString("format")).isEqualTo("DASH");
    }

    @Test
    public void replacesAPreviewWithTheLongerDirectFile() throws JSONException, IOException {
        // given
        putPreviewWithALongerDirectFile();

        // when
        String body = fetch(PLAY_INFO + "?subjectId=77&se=0&ep=0", true, Collections.emptySet());

        // then
        JSONObject stream = new JSONObject(body).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo(this.server.url("/full.mp4"));
        Assertions.assertThat(stream.getInt("duration")).isEqualTo(6261);
    }

    @Test
    public void replacesAPreviewWithTheTvFileWhenNoDirectFileIsListed() throws JSONException, IOException {
        // given
        putPreviewWithATvFile();

        // when
        String body = fetch(PLAY_INFO + "?subjectId=77&se=0&ep=0", true, Collections.emptySet());

        // then
        JSONObject stream = new JSONObject(body).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo(DashServer.buildCdnUrl("77", 0, 0, "tv480.mp4"));
    }

    @Test
    public void prefersTheDirectFileOverTheTvFile() throws JSONException, IOException {
        // given
        putPreviewWithALongerDirectFile();
        putTvFile();

        // when
        String body = fetch(PLAY_INFO + "?subjectId=77&se=0&ep=0", true, Collections.emptySet());

        // then
        JSONObject stream = new JSONObject(body).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo(this.server.url("/full.mp4"));
        Assertions.assertThat(this.server.hitsOn(TV_PLAY_INFO)).isZero();
    }

    @Test
    public void asksForNoTvFileWithoutPremium() throws IOException {
        // given
        putPreviewWithATvFile();

        // when
        fetchWithoutPremium(PLAY_INFO + "?subjectId=77&se=0&ep=0");

        // then
        Assertions.assertThat(this.server.hitsOn(TV_PLAY_INFO)).isZero();
    }

    @Test
    public void asksForNoTvFileWhenTheStreamIsNoPreview() throws IOException {
        // given
        String cookie = PlayInfoFixtures.cloudFrontCookie("https://sacdn.example.com/abc/*");
        this.server.put(PLAY_INFO, PlayInfoFixtures.playInfo(cookie).getBytes(StandardCharsets.UTF_8));
        putTvFile();

        // when
        fetch(PLAY_INFO + "?subjectId=77&se=0&ep=0", true, Collections.emptySet());

        // then
        Assertions.assertThat(this.server.hitsOn(TV_PLAY_INFO)).isZero();
    }

    @Test
    public void asksForNoTvFileWhenTheLowStreamIsFullLength() throws IOException {
        // given
        putLowStreamWithATallerDirectFile();
        this.server.put(RESOURCE_LIST, "{\"data\":{\"list\":[]}}".getBytes(StandardCharsets.UTF_8));
        putTvFile();

        // when
        fetch(PLAY_INFO + "?subjectId=77&se=0&ep=0", true, Collections.emptySet());

        // then
        Assertions.assertThat(this.server.hitsOn(TV_PLAY_INFO)).isZero();
    }

    @Test
    public void replacesALowStreamWithTheTallerDirectFile() throws JSONException, IOException {
        // given
        putLowStreamWithATallerDirectFile();

        // when
        String body = fetch(PLAY_INFO + "?subjectId=77&se=0&ep=0", true, Collections.emptySet());

        // then
        JSONObject data = new JSONObject(body).getJSONObject("data");
        Assertions.assertThat(data.getJSONArray("streams").getJSONObject(0).getString("url"))
            .isEqualTo(this.server.url("/full.mp4"));
        Assertions.assertThat(data.getString("displayResolutions")).isEqualTo("1080");
    }

    @Test
    public void offersOnlyThePlayableHeightWhenNoTallerFileExists() throws JSONException, IOException {
        // given
        putLowStream();

        // when
        String body = fetch(PLAY_INFO + "?subjectId=77&se=0&ep=0", true, Collections.emptySet());

        // then
        JSONObject data = new JSONObject(body).getJSONObject("data");
        Assertions.assertThat(data.getString("displayResolutions")).isEqualTo("480");
        Assertions.assertThat(data.getJSONArray("streams").getJSONObject(0).getString("resolutions")).isEqualTo("480");
    }

    @Test
    public void playsTheTvFileWhenThePlayRequestIsRefused() throws JSONException, IOException {
        // given
        putTvFile();

        // when
        String body = fetch(PLAY_INFO + "?subjectId=77&se=0&ep=0", true, Collections.emptySet());

        // then
        JSONObject stream = new JSONObject(body).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo(DashServer.buildCdnUrl("77", 0, 0, "tv480.mp4"));
    }

    @Test
    public void keepsAnUnauthorizedPlayAnswerForTheAppToSignInAgain() throws IOException {
        // given
        putTvFile();

        // when
        try (Response response = answerToRefusedPlay(401)) {
            // then
            Assertions.assertThat(response.code()).isEqualTo(401);
            Assertions.assertThat(response.body().string()).isEqualTo(REFUSAL);
        }
    }

    @Test
    public void answersAFailedPlayRequestWithTheTvFile() throws IOException {
        // given
        putTvFile();

        // when
        try (Response response = answerToRefusedPlay(502)) {
            // then
            Assertions.assertThat(response.code()).isEqualTo(200);
            Assertions.assertThat(response.body().string()).contains("tv480.mp4");
        }
    }

    @Test
    public void playsTheTvFileWhenTheDirectFileOfAnEmptyAnswerIsShort() throws IOException {
        // given
        putPreviewWithALongerDirectFile();
        this.server.put(PLAY_INFO, "{\"data\":{\"streams\":[]}}".getBytes(StandardCharsets.UTF_8));
        this.server.put(RESOURCE_LIST,
                ("{\"data\":{\"list\":[{\"se\":0,\"ep\":0,\"resolution\":720,\"resourceId\":\"r1\","
                        + "\"resourceLink\":\"https://origin.example.com/a.mp4\",\"duration\":" + PREVIEW_SECONDS
                        + "},{\"se\":0,\"ep\":0,\"resolution\":1080,\"resourceId\":\"0\",\"duration\":" + FILM_SECONDS
                        + "}]}}")
                    .getBytes(StandardCharsets.UTF_8));
        putTvFile();

        // when
        String body = fetch(PLAY_INFO + "?subjectId=77&se=0&ep=0", true, Collections.emptySet());

        // then
        Assertions.assertThat(body).contains("tv480.mp4").doesNotContain("full.mp4");
    }

    @Test
    public void limitsThePlayRequestToOneBudget() throws IOException {
        // given
        putPreview(900);

        // when
        fetch(PLAY_INFO + "?subjectId=77&se=0&ep=0", true, Collections.emptySet());

        // then
        Assertions.assertThat(this.lookupBudgetsMs).containsExactly(PlayBudget.TOTAL_MS);
        Assertions.assertThat(PlayBudget.remainingMs(Long.MAX_VALUE, 0)).isEqualTo(Long.MAX_VALUE);
    }

    @Test
    public void namesEveryRouteWhenOnlyThePreviewIsLeft() throws IOException {
        // given
        putPreview(900);
        putWebsitePageWithoutStreams();

        // when
        String body = fetch(PLAY_INFO + "?subjectId=77&se=0&ep=0", true, Collections.emptySet());

        // then
        Assertions.assertThat(body).contains("900");
        Assertions.assertThat(ShadowLog.getLogsForTag(Logs.TAG))
            .extracting((entry) -> entry.msg)
            .contains("play-info 77/0/0: no full length, app answer 900 s, direct failed, website none, TV failed");
    }

    @Test
    public void keepsALowStreamWithoutPremium() throws JSONException, IOException {
        // given
        putLowStreamWithATallerDirectFile();

        // when
        String body = fetchWithoutPremium(PLAY_INFO + "?subjectId=77&se=0&ep=0");

        // then
        JSONObject stream = new JSONObject(body).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("resolutions")).isEqualTo("1080,720,480");
    }

    @Test
    public void keepsAPreviewWithoutPremium() throws JSONException, IOException {
        // given
        putPreviewWithALongerDirectFile();

        // when
        String body = fetchWithoutPremium(PLAY_INFO + "?subjectId=77&se=0&ep=0");

        // then
        JSONObject stream = new JSONObject(body).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getInt("duration")).isEqualTo(900);
    }

    @Test
    public void routesUnsignedStreamsThroughTheLoopbackWhenDownloadsAreRouted() throws JSONException, IOException {
        // given
        this.server.put(PLAY_INFO, UNSIGNED_PLAY_INFO.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetch(PLAY_INFO + "?subjectId=77&se=1&ep=2", true, Collections.emptySet());

        // then
        JSONObject stream = new JSONObject(body).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url"))
            .isEqualTo(DashServer.buildUrl("77", 1, 2, 720, "https://origin.example.com/a.mp4", 100, null));
    }

    @Test
    public void keepsUnsignedStreamsWhenDownloadsAreNotRouted() throws IOException {
        // given
        this.server.put(PLAY_INFO, UNSIGNED_PLAY_INFO.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetch(PLAY_INFO + "?subjectId=77&se=1&ep=2", false, Collections.emptySet());

        // then
        Assertions.assertThat(body).isEqualTo(UNSIGNED_PLAY_INFO);
    }

    @Test
    public void routesResourceListsThroughTheLoopbackWhenDownloadsAreRouted() throws JSONException, IOException {
        // given
        String list = "{\"data\":{\"subjectId\":\"77\",\"list\":[{\"se\":1,\"ep\":2,\"resolution\":720,"
                + "\"resourceLink\":\"https://origin.example.com/a.mp4\"}]}}";
        this.server.put(RESOURCE_LIST, list.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetch(RESOURCE_LIST, true, Collections.emptySet());

        // then
        JSONObject item = new JSONObject(body).getJSONObject("data").getJSONArray("list").getJSONObject(0);
        Assertions.assertThat(item.getString("resourceLink"))
            .isEqualTo(DashServer.buildUrl("77", 1, 2, 720, "https://origin.example.com/a.mp4", 0, null));
    }

    @Test
    public void routesResourceListsOfAnyVersionThroughTheLoopback() throws JSONException, IOException {
        String list = "{\"data\":{\"subjectId\":\"77\",\"list\":[{\"se\":1,\"ep\":2,\"resolution\":720,"
                + "\"resourceLink\":\"https://origin.example.com/a.mp4\"}]}}";
        String expected = DashServer.buildUrl("77", 1, 2, 720, "https://origin.example.com/a.mp4", 0, null);
        for (String path : new String[] { V1_RESOURCE_LIST, V1_RESOURCE_LIST + "/v3", V1_RESOURCE_LIST + "/v10" }) {
            this.server.put(path, list.getBytes(StandardCharsets.UTF_8));

            String body = fetch(path + "?subjectId=77", true, Collections.emptySet());

            JSONObject item = new JSONObject(body).getJSONObject("data").getJSONArray("list").getJSONObject(0);
            Assertions.assertThat(item.getString("resourceLink")).as(path).isEqualTo(expected);
        }
    }

    @Test
    public void keepsAResourceListThatCarriesTheUpgradeNotice() throws IOException {
        // given
        String notice = "{\"data\":{\"subjectId\":\"77\",\"list\":[{\"resourceLink\":"
                + "\"https:\\/\\/macdn.aoneroom.com\\/other\\/notice.mp4\"}]}}";
        this.server.put(RESOURCE_LIST, notice.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetch(RESOURCE_LIST + "?subjectId=77&isVip=true", false, Collections.emptySet());

        // then
        Assertions.assertThat(body).isEqualTo(notice);
        Assertions.assertThat(this.server.hitsOn(V1_RESOURCE_LIST)).isZero();
    }

    @Test
    public void leavesUnknownEndpointRenamesAlone() throws IOException {
        String list = "{\"data\":{\"subjectId\":\"77\",\"list\":[{\"se\":1,\"ep\":2,\"resolution\":720,"
                + "\"resourceLink\":\"https://origin.example.com/a.mp4\"}]}}";
        String playInfoExtension = V1_RESOURCE_LIST.replace("resource", "play-info-ext");
        String resourceDetail = V1_RESOURCE_LIST + "/v2/detail";
        this.server.put(playInfoExtension, UNSIGNED_PLAY_INFO.getBytes(StandardCharsets.UTF_8));
        this.server.put(resourceDetail, list.getBytes(StandardCharsets.UTF_8));

        Assertions.assertThat(fetch(playInfoExtension, true, Collections.emptySet())).isEqualTo(UNSIGNED_PLAY_INFO);
        Assertions.assertThat(fetch(resourceDetail, true, Collections.emptySet())).isEqualTo(list);
    }

    @Test
    public void leavesChangedEndpointResponsesAlone() throws IOException {
        String changed = "{\"payload\":{\"items\":[]}}";
        String futureResourceList = V1_RESOURCE_LIST + "/v10";
        this.server.put(PLAY_INFO, changed.getBytes(StandardCharsets.UTF_8));
        this.server.put(futureResourceList, changed.getBytes(StandardCharsets.UTF_8));

        Assertions.assertThat(fetch(PLAY_INFO, true, Collections.emptySet())).isEqualTo(changed);
        Assertions.assertThat(fetch(futureResourceList, true, Collections.emptySet())).isEqualTo(changed);
    }

    @Test
    public void requestsResourceListsFromTheV2Endpoint() throws IOException {
        // given
        String list = "{\"data\":{\"subjectId\":\"77\",\"list\":[{\"se\":1,\"ep\":2,\"resolution\":1080,"
                + "\"resourceLink\":\"https://origin.example.com/a.mp4\"}]}}";
        this.server.put(RESOURCE_LIST, list.getBytes(StandardCharsets.UTF_8));

        // when
        fetch(RESOURCE_LIST + "?subjectId=77&isVip=true", true, Collections.emptySet());

        // then
        Assertions.assertThat(this.server.hitsOn(RESOURCE_LIST)).isEqualTo(1);
        Assertions.assertThat(this.server.hitsOn(V1_RESOURCE_LIST)).isZero();
    }

    @Test
    public void keepsResourceListsWhenDownloadsAreNotRouted() throws IOException {
        // given
        String list = "{\"data\":{\"subjectId\":\"77\",\"list\":[{\"se\":1,\"ep\":2,\"resolution\":720,"
                + "\"resourceLink\":\"https://origin.example.com/a.mp4\"}]}}";
        this.server.put(RESOURCE_LIST, list.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetch(RESOURCE_LIST, false, Collections.emptySet());

        // then
        Assertions.assertThat(body).isEqualTo(list);
    }

    @Test
    public void removesTheHiddenHomeTabs() throws IOException {
        // given
        String tabs = "{\"data\":{\"bottomTabs\":[{\"subTabs\":[{\"tabCode\":\"home\"},{\"tabCode\":\"live\"}]}]}}";
        this.server.put(BOTTOM_TAB, tabs.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetch(BOTTOM_TAB, true, new HashSet<>(Collections.singletonList("live")));

        // then
        Assertions.assertThat(body.contains("home")).as(body).isTrue();
        Assertions.assertThat(!body.contains("live")).as(body).isTrue();
    }

    @Test
    public void keepsTheHomeTabsWhenNoneAreHidden() throws IOException {
        // given
        String tabs = "{\"data\":{\"bottomTabs\":[{\"subTabs\":[{\"tabCode\":\"live\"}]}]}}";
        this.server.put(BOTTOM_TAB, tabs.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetch(BOTTOM_TAB, true, Collections.emptySet());

        // then
        Assertions.assertThat(body).isEqualTo(tabs);
    }

    @Test
    public void removesThePromotionBannersFromTheHomeFeed() throws IOException {
        // given
        String feed = "{\"data\":{\"items\":[{\"type\":\"BANNER\",\"banner\":{\"banners\":["
                + "{\"deepLink\":\"oneroom://x?type=/member/MemberActivity\"},"
                + "{\"deepLink\":\"oneroom://x?type=/movie/detail&id=1\"}]}}]}}";
        this.server.put(OPERATING_PAGE, feed.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetch(OPERATING_PAGE, true, Collections.emptySet());

        // then
        Assertions.assertThat(body.contains("MemberActivity")).as(body).isFalse();
        Assertions.assertThat(body.contains("movie")).as(body).isTrue();
    }

    @Test
    public void emptiesTheSkuPromotion() throws JSONException, IOException {
        // given
        String promotion = "{\"code\":0,\"data\":{\"marketingActivityId\":\"1\",\"items\":[]}}";
        this.server.put(SKU_PROMOTION, promotion.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetch(SKU_PROMOTION, true, Collections.emptySet());

        // then
        Assertions.assertThat(new JSONObject(body).isNull("data")).as(body).isTrue();
    }

    @Test
    public void keepsTheHomeFeedPromotionsWithoutPremium() throws IOException {
        // given
        String feed = "{\"data\":{\"items\":[{\"type\":\"BANNER\",\"banner\":{\"banners\":["
                + "{\"deepLink\":\"oneroom://x?type=/member/MemberActivity\"}]}}]}}";
        this.server.put(OPERATING_PAGE, feed.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetchWithoutPremium(OPERATING_PAGE);

        // then
        Assertions.assertThat(body).isEqualTo(feed);
    }

    @Test
    public void keepsTheSkuPromotionWithoutPremium() throws IOException {
        // given
        String promotion = "{\"code\":0,\"data\":{\"marketingActivityId\":\"1\",\"items\":[]}}";
        this.server.put(SKU_PROMOTION, promotion.getBytes(StandardCharsets.UTF_8));

        // when
        String body = fetchWithoutPremium(SKU_PROMOTION);

        // then
        Assertions.assertThat(body).isEqualTo(promotion);
    }

    private void putPreviewWithALongerDirectFile() {
        putPreview(900);
        this.server
            .put(RESOURCE_LIST, ("{\"data\":{\"list\":[{\"se\":0,\"ep\":0,\"resolution\":720,\"resourceId\":\"r1\","
                    + "\"resourceLink\":\"https://origin.example.com/a.mp4\",\"size\":\"2048\",\"duration\":6261}]}}")
                .getBytes(StandardCharsets.UTF_8));
        this.server.put(DIRECT_FILE_POSITION,
                ("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/full.mp4") + "\",\"size\":2048}]}}")
                    .getBytes(StandardCharsets.UTF_8));
    }

    private void putPreview(int seconds) {
        String cookie = PlayInfoFixtures.edgeCacheCookie("https://cdn.example.com/preview/20684872/v1/116943/");
        String preview = "{\"data\":{\"streams\":[{\"url\":\"https://cdn.example.com/preview/20684872/v1/116943/index.mpd\","
                + "\"duration\":" + seconds + ",\"signCookie\":\"" + cookie + "\"}]}}";
        this.server.put(PLAY_INFO, preview.getBytes(StandardCharsets.UTF_8));
    }

    private void putWebsitePageWithoutStreams() {
        String page = "/detail/film";
        this.server.put(SUBJECT,
                ("{\"data\":{\"detailUrl\":\"" + this.server.url(page) + "\"}}").getBytes(StandardCharsets.UTF_8));
        this.server.put(page, new byte[0]);
        this.server.put(WEBSITE_PLAY, "{\"code\":0,\"data\":{\"streams\":[]}}".getBytes(StandardCharsets.UTF_8));
    }

    private void putPreviewWithATvFile() {
        putPreview(PREVIEW_SECONDS);
        putTvFile();
    }

    private void putTvFile() {
        this.server.put("/tv.mp4", new byte[FILM_BYTES]);
        this.server.put(TV_PLAY_INFO,
                ("{\"data\":{\"resources\":[{\"resolution\":\"480p\",\"resourceId\":\"r9\",\"url\":\""
                        + this.server.url("/tv.mp4") + "\",\"duration\":" + FILM_SECONDS + "}]}}")
                    .getBytes(StandardCharsets.UTF_8));
    }

    private void putLowStream() {
        String cookie = PlayInfoFixtures.edgeCacheCookie("https://cdn.example.com/low/480p/32924648/v1/410527/");
        String low = "{\"data\":{\"streams\":[{\"url\":\"https://cdn.example.com/low/480p/32924648/v1/410527/index.mpd\","
                + "\"resolutions\":\"1080,720,480\",\"duration\":6261,\"signCookie\":\"" + cookie + "\"}]}}";
        this.server.put(PLAY_INFO, low.getBytes(StandardCharsets.UTF_8));
    }

    private void putLowStreamWithATallerDirectFile() {
        putLowStream();
        this.server
            .put(RESOURCE_LIST, ("{\"data\":{\"list\":[{\"se\":0,\"ep\":0,\"resolution\":1080,\"resourceId\":\"r1\","
                    + "\"resourceLink\":\"https://origin.example.com/a.mp4\",\"size\":\"2048\",\"duration\":6261}]}}")
                .getBytes(StandardCharsets.UTF_8));
        this.server.put(DIRECT_FILE_POSITION,
                ("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/full.mp4") + "\",\"size\":2048}]}}")
                    .getBytes(StandardCharsets.UTF_8));
    }

    private String fetch(String pathAndQuery, boolean routeDownloads, Set<String> hiddenTabs) throws IOException {
        return fetch(pathAndQuery, routeDownloads, hiddenTabs, true);
    }

    private String fetchWithoutPremium(String pathAndQuery) throws IOException {
        return fetch(pathAndQuery, true, Collections.emptySet(), false);
    }

    private String fetch(String pathAndQuery, boolean routeDownloads, Set<String> hiddenTabs, boolean premiumUnlocked)
            throws IOException {
        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(proxy(routeDownloads, hiddenTabs, premiumUnlocked))
            .build();
        Request request = new Request.Builder().url(this.server.url(pathAndQuery)).build();
        try (Response response = client.newCall(request).execute()) {
            return response.body().string();
        }
    }

    private Response answerToRefusedPlay(int code) throws IOException {
        Interceptor refusal = (chain) -> new Response.Builder().request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("HTTP " + code)
            .body(ResponseBody.create(REFUSAL, MediaType.get("application/json")))
            .build();
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(proxy(true, Collections.emptySet(), true))
            .addInterceptor(refusal)
            .build();
        Request request = new Request.Builder().url(this.server.url(PLAY_INFO + "?subjectId=77&se=0&ep=0")).build();
        return client.newCall(request).execute();
    }

    private Interceptor proxy(boolean routeDownloads, Set<String> hiddenTabs, boolean premiumUnlocked) {
        ApiClient api = new ApiClient(this.loader, new OkHttpClient(), this.server.url(""));
        PlayInfoLookup lookup = (path, accepted) -> {
            this.lookupBudgetsMs.add(PlayBudget.remainingMs(Long.MAX_VALUE, 0));
            return null;
        };
        DashInterceptor interceptor = new DashInterceptor(this.loader, new MovieBoxSource(api, lookup), routeDownloads,
                hiddenTabs, premiumUnlocked);
        return (Interceptor) Proxy.newProxyInstance(this.loader, new Class<?>[] { Interceptor.class }, interceptor);
    }

}
