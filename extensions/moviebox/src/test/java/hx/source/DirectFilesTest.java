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
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class DirectFilesTest {

    private static final String POSITION = "/wefeed-mobile-bff/subject-api/resource-position";

    private static final String POSITION_V2 = "/wefeed-mobile-bff/subject-api/resource-position/v2";

    private static final String LISTING = "/wefeed-mobile-bff/subject-api/resource/v2";

    private static final String V1_LISTING = "/wefeed-mobile-bff/subject-api/resource";

    private static final String UPLOAD_OF_SUBJECT = "/" + Endpoints.UPLOAD_OF_SUBJECT;

    private static final String UPLOAD_DOWNLOADS = "/" + Endpoints.UPLOAD_DOWNLOADS;

    private static final String ORIGIN = "https://origin.example.com/o.mp4";

    private static final String UPGRADE_NOTICE = "https://macdn.aoneroom.com/other/2026/10/10/notice.mp4";

    private static final String UPGRADE_NOTICE_POSITION = "{\"data\":{\"list\":[{\"resourceLink\":\"" + UPGRADE_NOTICE
            + "\",\"size\":824720}]}}";

    private static final String PREVIEW_PLAY_INFO = "{\"data\":{\"streams\":[{\"url\":"
            + "\"https://cdn.example.com/preview/20684872/v1/116943/index.mpd\",\"duration\":900}]}}";

    private static final String LOW_PLAY_INFO = "{\"data\":{\"streams\":[{\"url\":"
            + "\"https://cdn.example.com/low/480p/32924648/v1/410527/index.mpd\",\"resolutions\":\"480\","
            + "\"duration\":2981}]}}";

    private static final String LISTED_TIERS_PLAY_INFO = "{\"data\":{\"streams\":[{\"url\":"
            + "\"https://cdn.example.com/low/480p/32924648/v1/410527/index.mpd\",\"resolutions\":\"1080,720,480\","
            + "\"duration\":2981}]}}";

    private static final String LOW_TIERS_PLAY_INFO = "{\"data\":{\"streams\":["
            + "{\"url\":\"https://cdn.example.com/low/480p/1/v1/2/index.mpd\",\"resolutions\":\"480\",\"duration\":2981},"
            + "{\"url\":\"https://cdn.example.com/low/360p/1/v1/2/index.mpd\",\"resolutions\":\"360\",\"duration\":2981}"
            + "]}}";

    private static final String NO_STREAMS = "{\"data\":{\"streams\":[]}}";

    private static final String SHORT_FILE_LISTING = "{\"data\":{\"list\":[{\"se\":1,\"ep\":2,\"resolution\":720,"
            + "\"resourceId\":\"r1\",\"resourceLink\":\"" + ORIGIN + "\",\"size\":\"2048\",\"duration\":901},"
            + "{\"se\":1,\"ep\":2,\"resolution\":1080,\"resourceId\":\"0\",\"resourceLink\":\"\",\"duration\":6261}]}}";

    private static final String FULL_PLAY_INFO = "{\"data\":{\"streams\":[{\"url\":"
            + "\"https://cdn.example.com/dash/77_0_0_360_h265_977/index_web.mpd\",\"duration\":6261}]}}";

    private static final String SHARED_480_AND_720_FILE = "{\"data\":{\"streams\":["
            + "{\"id\":\"w4\",\"url\":\"https://bcdnxw.example.com/a.mp4\",\"resolutions\":\"480\","
            + "\"size\":\"115323855\",\"duration\":2608},{\"id\":\"w7\",\"url\":\"https://bcdnxw.example.com/a.mp4\","
            + "\"resolutions\":\"720\",\"size\":\"115323855\",\"duration\":2608}]}}";

    private static final long TIME_LEFT_MS = 1500L;

    private LocalCdn server;

    private ApiClient api;

    private DirectFiles directFiles;

    private StreamLimits streamLimits;

    @Before
    public void startServer() throws IOException {
        this.server = new LocalCdn(null);
        this.server.put("/f.mp4", new byte[2048]);
        this.api = new ApiClient(getClass().getClassLoader(), new OkHttpClient(), this.server.url(""));
        EpisodeLengths lengths = new EpisodeLengths();
        this.directFiles = new DirectFiles(this.api, lengths);
        this.streamLimits = new StreamLimits(this.directFiles, lengths);
    }

    @After
    public void stopServer() {
        this.server.close();
    }

    @Test
    public void resolvesTheDirectFileOfAResourceOnceItAnswersWithItsLength() {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");

        // when
        String url = this.directFiles.resolveUrl("77", "r1", ORIGIN);

        // then
        Assertions.assertThat(url).isEqualTo(this.server.url("/f.mp4"));
        Assertions.assertThat(this.directFiles.knownUrl("r1")).isEqualTo(url);
    }

    @Test
    public void asksOnlyOnceForAResource() {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\"}]}}");
        this.directFiles.resolveUrl("77", "r1", ORIGIN);

        // when
        this.directFiles.resolveUrl("77", "r1", ORIGIN);

        // then
        Assertions.assertThat(this.server.hitsOn(POSITION_V2)).isEqualTo(1);
        Assertions.assertThat(this.server.hitsOn(POSITION)).isZero();
    }

    @Test
    public void givesNoDirectFileWhenTheAppAlreadyHasThatLink() {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + ORIGIN + "\"}]}}");

        // when
        String url = this.directFiles.resolveUrl("77", "r1", ORIGIN);

        // then
        Assertions.assertThat(url).isNull();
        Assertions.assertThat(this.directFiles.knownUrl("r1")).isNull();
    }

    @Test
    public void givesNoDirectFileWhenThereIsNoCandidate() {
        // given
        putPosition("{\"data\":{\"list\":[]}}");

        // when
        String url = this.directFiles.resolveUrl("77", "r1", ORIGIN);

        // then
        Assertions.assertThat(url).isNull();
    }

    @Test
    public void fallsBackToTheFirstPositionVersionWhenTheSecondListsNothing() {
        // given
        this.server.put(POSITION_V2, "{\"data\":{\"list\":[]}}".getBytes(StandardCharsets.UTF_8));
        this.server.put(POSITION, ("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\"}]}}")
            .getBytes(StandardCharsets.UTF_8));

        // when
        String url = this.directFiles.resolveUrl("77", "r1", ORIGIN);

        // then
        Assertions.assertThat(url).isEqualTo(this.server.url("/f.mp4"));
    }

    @Test
    public void asksTheSecondPositionVersionFirst() {
        // given
        this.server.put(POSITION, "{\"data\":{\"list\":[]}}".getBytes(StandardCharsets.UTF_8));
        this.server.put(POSITION_V2,
                ("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\"}]}}")
                    .getBytes(StandardCharsets.UTF_8));

        // when
        String url = this.directFiles.resolveUrl("77", "r1", ORIGIN);

        // then
        Assertions.assertThat(url).isEqualTo(this.server.url("/f.mp4"));
        Assertions.assertThat(this.server.hitsOn(POSITION)).isZero();
    }

    @Test
    public void givesNoDirectFileWithoutAnOrigin() {
        // when
        String url = this.directFiles.resolveUrl("77", "r1", null);

        // then
        Assertions.assertThat(url).isNull();
    }

    @Test
    public void givesNoDirectFileWithoutAResource() {
        // when
        String url = this.directFiles.resolveUrl("77", null, ORIGIN);

        // then
        Assertions.assertThat(url).isNull();
    }

    @Test
    public void fillsInTheSizeOfEachResourceListItem() throws JSONException {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":123456}]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"list\":[{\"resourceId\":\"r1\",\"resourceLink\":\"" + ORIGIN
                + "\",\"size\":\"1\"}]}}";

        // when
        String sized = this.directFiles.withSizes(list);

        // then
        JSONObject item = new JSONObject(sized).getJSONObject("data").getJSONArray("list").getJSONObject(0);
        Assertions.assertThat(item.getString("size")).isEqualTo("123456");
        Assertions.assertThat(this.directFiles.knownUrl("r1")).isEqualTo(this.server.url("/f.mp4"));
    }

    @Test
    public void fillsTheMissingLinkOfAResourceListItemFromItsUserUpload() throws JSONException {
        // given
        this.server.put(UPLOAD_OF_SUBJECT, "{\"data\":{\"ugcVideoId\":\"v1\"}}".getBytes(StandardCharsets.UTF_8));
        this.server.put(UPLOAD_DOWNLOADS,
                ("{\"data\":{\"items\":[{\"resources\":[{\"id\":\"u1\",\"url\":\"" + this.server.url("/f.mp4")
                        + "\",\"resolutions\":\"1080\",\"size\":\"2048\"}]}]}}")
                    .getBytes(StandardCharsets.UTF_8));
        String list = "{\"data\":{\"subjectId\":\"77\",\"list\":[{\"se\":0,\"ep\":0,\"resolution\":1080,"
                + "\"resourceId\":\"0\",\"resourceLink\":\"\",\"size\":\"2048\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        JSONObject item = new JSONObject(filled).getJSONObject("data").getJSONArray("list").getJSONObject(0);
        Assertions.assertThat(item.getString("resourceId")).isEqualTo("u1");
        Assertions.assertThat(item.getString("resourceLink")).isEqualTo(this.server.url("/f.mp4"));
        Assertions.assertThat(this.directFiles.knownUrl("u1")).isEqualTo(this.server.url("/f.mp4"));
    }

    @Test
    public void fillsTheMissingLinksOfAResourceListFromTheWebsite() throws JSONException {
        // given
        putWebsite("{\"data\":{\"streams\":[{\"id\":\"w4\",\"url\":\"https://bcdnxw.example.com/480.mp4\","
                + "\"resolutions\":\"480\",\"size\":\"200\"},{\"id\":\"w1\",\"url\":"
                + "\"https://bcdnxw.example.com/1080.mp4\",\"resolutions\":\"1080\",\"size\":\"978\","
                + "\"codecName\":\"h264\",\"duration\":2116}]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"resolution\":1080,\"list\":[{\"se\":1,\"ep\":2,"
                + "\"resolution\":1080,"
                + "\"resourceId\":\"0\",\"resourceLink\":\"\",\"size\":\"472\",\"codecName\":\"hevc\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        JSONObject item = new JSONObject(filled).getJSONObject("data").getJSONArray("list").getJSONObject(0);
        String loopbackUrl = DashServer.asDownload(DashServer.buildCdnUrl("77", 1, 2, "web1080-idw1.mp4"));
        Assertions.assertThat(item.getString("resourceId")).isEqualTo("w1");
        Assertions.assertThat(item.getString("resourceLink")).isEqualTo(loopbackUrl);
        Assertions.assertThat(item.getString("size")).isEqualTo("978");
        Assertions.assertThat(item.getString("codecName")).isEqualTo("h264");
        Assertions.assertThat(item.getInt("duration")).isEqualTo(2116);
        Assertions.assertThat(this.directFiles.knownUrl("w1")).isEqualTo(loopbackUrl);
    }

    @Test
    public void asksTheWebsiteOncePerEpisode() {
        // given
        putWebsite("{\"data\":{\"streams\":[]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"list\":[{\"se\":1,\"ep\":2,\"resolution\":720,"
                + "\"resourceId\":\"0\",\"resourceLink\":\"\",\"size\":\"1\"},{\"se\":1,\"ep\":2,"
                + "\"resolution\":1080,\"resourceId\":\"0\",\"resourceLink\":\"\",\"size\":\"2\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        Assertions.assertThat(filled).isEqualTo(list);
        Assertions.assertThat(this.server.hitsOn("/" + Endpoints.WEBSITE_PLAY)).isEqualTo(1);
    }

    @Test
    public void givesTwoItemsOfOneHeightTheirOwnWebsiteFiles() throws JSONException {
        // given
        putWebsite("{\"data\":{\"streams\":[{\"id\":\"wa\",\"url\":\"https://bcdnxw.example.com/a.mp4\","
                + "\"resolutions\":\"720\",\"size\":\"700\"},{\"id\":\"wb\",\"url\":"
                + "\"https://bcdnxw.example.com/b.mp4\",\"resolutions\":\"720\",\"size\":\"400\"}]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"list\":[{\"se\":0,\"ep\":0,\"resolution\":720,"
                + "\"resourceId\":\"0\",\"resourceLink\":\"\",\"size\":\"400\"},{\"se\":0,\"ep\":0,"
                + "\"resolution\":720,\"resourceId\":\"0\",\"resourceLink\":\"\",\"size\":\"999\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        JSONArray items = new JSONObject(filled).getJSONObject("data").getJSONArray("list");
        Assertions.assertThat(items.getJSONObject(0).getString("resourceId")).isEqualTo("wb");
        Assertions.assertThat(items.getJSONObject(1).getString("resourceId")).isEqualTo("wa");
    }

    @Test
    public void asksTheWebsiteNothingForAnIdThatIsNotANumber() {
        // given
        this.server.put("/" + Endpoints.SUBJECT, "{\"data\":{\"detailUrl\":\"\"}}".getBytes(StandardCharsets.UTF_8));
        String list = "{\"data\":{\"subjectId\":\"moana\",\"list\":[{\"se\":0,\"ep\":0,\"resolution\":1080,"
                + "\"resourceId\":\"0\",\"resourceLink\":\"\",\"size\":\"472\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        Assertions.assertThat(filled).isEqualTo(list);
        Assertions.assertThat(this.server.hitsOn("/" + Endpoints.WEBSITE_PLAY)).isZero();
    }

    @Test
    public void keepsAMissingLinkWhenTheWebsiteListsNoStreamOfThatHeight() {
        // given
        putWebsite("{\"data\":{\"streams\":[{\"id\":\"w4\",\"url\":\"https://bcdnxw.example.com/480.mp4\","
                + "\"resolutions\":\"480\",\"size\":\"200\"}]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"resolution\":1080,\"list\":[{\"se\":1,\"ep\":2,"
                + "\"resolution\":1080," + "\"resourceId\":\"0\",\"resourceLink\":\"\",\"size\":\"472\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        Assertions.assertThat(filled).isEqualTo(list);
    }

    @Test
    public void takesEachHeightFromTheFirstSourceThatHasIt() throws JSONException {
        // given
        this.server.put(V1_LISTING,
                ("{\"data\":{\"list\":[{\"se\":0,\"ep\":0,\"resolution\":720,\"size\":\"700\","
                        + "\"resourceId\":\"l7\",\"resourceLink\":\"" + ORIGIN + "\"}]}}")
                    .getBytes(StandardCharsets.UTF_8));
        putWebsite("{\"data\":{\"streams\":[{\"id\":\"w7\",\"url\":\"https://bcdnxw.example.com/720.mp4\","
                + "\"resolutions\":\"720\",\"size\":\"700\"},{\"id\":\"w1\",\"url\":"
                + "\"https://bcdnxw.example.com/1080.mp4\",\"resolutions\":\"1080\",\"size\":\"978\"}]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"resolution\":0,\"list\":["
                + "{\"se\":0,\"ep\":0,\"resolution\":720,\"resourceId\":\"0\",\"resourceLink\":\"\",\"size\":\"700\"},"
                + "{\"se\":0,\"ep\":0,\"resolution\":1080,\"resourceId\":\"0\",\"resourceLink\":\"\","
                + "\"size\":\"978\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        JSONArray items = new JSONObject(filled).getJSONObject("data").getJSONArray("list");
        Assertions.assertThat(items.length()).isEqualTo(2);
        Assertions.assertThat(items.getJSONObject(0).getString("resourceId")).isEqualTo("l7");
        Assertions.assertThat(items.getJSONObject(0).getString("resourceLink")).isEqualTo(ORIGIN);
        Assertions.assertThat(items.getJSONObject(1).getString("resourceId")).isEqualTo("w1");
    }

    @Test
    public void fillsFromTheWebsiteWhenTheEarlierSourcesFail() throws JSONException {
        // given
        this.server.put(V1_LISTING, "not json".getBytes(StandardCharsets.UTF_8));
        putWebsite("{\"data\":{\"streams\":[{\"id\":\"w1\",\"url\":\"https://bcdnxw.example.com/1080.mp4\","
                + "\"resolutions\":\"1080\",\"size\":\"978\"}]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"resolution\":0,\"list\":[{\"se\":0,\"ep\":0,"
                + "\"resolution\":1080,\"resourceId\":\"r9\",\"resourceLink\":\"\",\"size\":\"472\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        JSONObject item = new JSONObject(filled).getJSONObject("data").getJSONArray("list").getJSONObject(0);
        Assertions.assertThat(item.getString("resourceId")).isEqualTo("w1");
        Assertions.assertThat(item.getString("resourceLink"))
            .isEqualTo(DashServer.asDownload(DashServer.buildCdnUrl("77", 0, 0, "web1080-idw1.mp4")));
        Assertions.assertThat(this.server.hitsOn(POSITION_V2)).isEqualTo(1);
    }

    @Test
    public void keepsAListWhoseRowsAlreadyHaveEveryHeightTheWebsiteHas() {
        // given
        putWebsite("{\"data\":{\"streams\":[{\"id\":\"w3\",\"url\":\"https://bcdnxw.example.com/360.mp4\","
                + "\"resolutions\":\"360\"},{\"id\":\"w1\",\"url\":\"https://bcdnxw.example.com/1080.mp4\","
                + "\"resolutions\":\"1080\"}]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"resolution\":0,\"list\":["
                + "{\"se\":0,\"ep\":0,\"resolution\":360,\"resourceId\":\"a3\",\"resourceLink\":\"" + ORIGIN + "\"},"
                + "{\"se\":0,\"ep\":0,\"resolution\":1080,\"resourceId\":\"a1\",\"resourceLink\":\"" + ORIGIN
                + "\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        Assertions.assertThat(filled).isEqualTo(list);
    }

    @Test
    public void addsAHeightOnlyTheWebsiteHasAndKeepsTheAppLinks() throws JSONException {
        // given
        putWebsite("{\"data\":{\"streams\":[{\"id\":\"w1\",\"url\":\"https://bcdnxw.example.com/1080.mp4\","
                + "\"resolutions\":\"1080\"},{\"id\":\"w2\",\"url\":\"https://bcdnxw.example.com/2160.mp4\","
                + "\"resolutions\":\"2160\",\"size\":\"5233\",\"codecName\":\"hevc\",\"duration\":6261}]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"resolution\":0,\"list\":[{\"se\":0,\"ep\":0,"
                + "\"resolution\":1080,\"resourceId\":\"a1\",\"resourceLink\":\"" + ORIGIN
                + "\",\"title\":\"Moana\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        JSONArray items = new JSONObject(filled).getJSONObject("data").getJSONArray("list");
        Assertions.assertThat(items.length()).isEqualTo(2);
        Assertions.assertThat(items.getJSONObject(0).getString("resourceId")).isEqualTo("a1");
        Assertions.assertThat(items.getJSONObject(0).getString("resourceLink")).isEqualTo(ORIGIN);
        JSONObject added = items.getJSONObject(1);
        Assertions.assertThat(added.getInt("resolution")).isEqualTo(2160);
        Assertions.assertThat(added.getString("resourceId")).isEqualTo("w2");
        Assertions.assertThat(added.getString("resourceLink"))
            .isEqualTo(DashServer.asDownload(DashServer.buildCdnUrl("77", 0, 0, "web2160-idw2.mp4")));
        Assertions.assertThat(added.getString("size")).isEqualTo("5233");
        Assertions.assertThat(added.getString("title")).isEqualTo("Moana");
    }

    @Test
    public void putsAnAddedHeightBetweenTheAppRowsInTheirOrder() throws JSONException {
        // given
        putWebsite("{\"data\":{\"streams\":[{\"id\":\"w7\",\"url\":\"https://bcdnxw.example.com/720.mp4\","
                + "\"resolutions\":\"720\"}]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"resolution\":0,\"list\":["
                + "{\"se\":0,\"ep\":0,\"resolution\":360,\"resourceId\":\"a3\",\"resourceLink\":\"" + ORIGIN + "\"},"
                + "{\"se\":0,\"ep\":0,\"resolution\":1080,\"resourceId\":\"a1\",\"resourceLink\":\"" + ORIGIN
                + "\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        JSONArray items = new JSONObject(filled).getJSONObject("data").getJSONArray("list");
        Assertions.assertThat(items.length()).isEqualTo(3);
        Assertions.assertThat(items.getJSONObject(0).getString("resourceId")).isEqualTo("a3");
        Assertions.assertThat(items.getJSONObject(1).getString("resourceId")).isEqualTo("w7");
        Assertions.assertThat(items.getJSONObject(2).getString("resourceId")).isEqualTo("a1");
    }

    @Test
    public void addsATabForAHeightOnlyTheWebsiteHasToASeriesList() throws JSONException {
        // given
        putWebsite("{\"data\":{\"streams\":[{\"id\":\"w1\",\"url\":\"https://bcdnxw.example.com/1080.mp4\","
                + "\"resolutions\":\"1080\"},{\"id\":\"w2\",\"url\":\"https://bcdnxw.example.com/2160.mp4\","
                + "\"resolutions\":\"2160\",\"size\":\"5233\"}]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"resolution\":1080,\"collectionResolutions\":["
                + "{\"resolution\":1080,\"epNum\":40}],\"list\":[{\"se\":1,\"ep\":1,\"resolution\":1080,"
                + "\"resourceId\":\"a1\",\"resourceLink\":\"" + ORIGIN + "\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        JSONObject data = new JSONObject(filled).getJSONObject("data");
        Assertions.assertThat(data.getJSONArray("list").length()).isEqualTo(1);
        JSONArray tabs = data.getJSONArray("collectionResolutions");
        Assertions.assertThat(tabs.length()).isEqualTo(2);
        Assertions.assertThat(tabs.getJSONObject(0).getInt("epNum")).isEqualTo(40);
        Assertions.assertThat(tabs.getJSONObject(1).getInt("resolution")).isEqualTo(2160);
        Assertions.assertThat(tabs.getJSONObject(1).getString("averageSize")).isEqualTo("5233");
    }

    @Test
    public void addsAFileSharedByTwoHeightsOnceToAListOfEveryHeight() throws JSONException {
        // given
        putWebsite(SHARED_480_AND_720_FILE);
        String list = "{\"data\":{\"subjectId\":\"77\",\"resolution\":0,\"collectionResolutions\":["
                + "{\"resolution\":360,\"epNum\":40}],\"list\":[{\"se\":1,\"ep\":2,\"resolution\":360,"
                + "\"resourceId\":\"a3\",\"resourceLink\":\"" + ORIGIN + "\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        JSONObject data = new JSONObject(filled).getJSONObject("data");
        JSONArray items = data.getJSONArray("list");
        Assertions.assertThat(items.length()).isEqualTo(2);
        Assertions.assertThat(items.getJSONObject(1).getInt("resolution")).isEqualTo(480);
        JSONArray tabs = data.getJSONArray("collectionResolutions");
        Assertions.assertThat(tabs.length()).isEqualTo(2);
        Assertions.assertThat(tabs.getJSONObject(1).getInt("resolution")).isEqualTo(480);
    }

    @Test
    public void keepsTheEpisodeOfASharedFileInTheTabTheAppOpens() throws JSONException {
        // given
        putWebsite(SHARED_480_AND_720_FILE);
        String list = "{\"data\":{\"subjectId\":\"77\",\"resolution\":720,\"list\":[{\"se\":1,\"ep\":2,"
                + "\"resolution\":720,\"resourceId\":\"0\",\"resourceLink\":\"\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        JSONArray items = new JSONObject(filled).getJSONObject("data").getJSONArray("list");
        Assertions.assertThat(items.length()).isEqualTo(1);
        Assertions.assertThat(items.getJSONObject(0).getString("resourceId")).isEqualTo("w7");
    }

    @Test
    public void addsTheRowsOfAWebsiteOnlyTabWhenTheAppOpensIt() throws JSONException {
        // given
        putWebsite("{\"data\":{\"streams\":[{\"id\":\"w2\",\"url\":\"https://bcdnxw.example.com/2160.mp4\","
                + "\"resolutions\":\"2160\",\"size\":\"5233\"}]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"resolution\":2160,\"list\":[{\"se\":1,\"ep\":1,"
                + "\"resolution\":480,\"resourceId\":\"a4\",\"resourceLink\":\"" + ORIGIN + "\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        JSONArray items = new JSONObject(filled).getJSONObject("data").getJSONArray("list");
        Assertions.assertThat(items.length()).isEqualTo(2);
        Assertions.assertThat(items.getJSONObject(1).getInt("resolution")).isEqualTo(2160);
        Assertions.assertThat(items.getJSONObject(1).getString("resourceId")).isEqualTo("w2");
    }

    @Test
    public void remembersTheLegacyListLinkAndSkipsUserUploads() throws JSONException {
        // given
        this.server.put(V1_LISTING,
                ("{\"data\":{\"list\":[{\"se\":0,\"ep\":0,\"resolution\":1080,\"size\":\"2048\",\"resourceId\":\"l1\","
                        + "\"resourceLink\":\"" + this.server.url("/f.mp4") + "\"}]}}")
                    .getBytes(StandardCharsets.UTF_8));
        String list = "{\"data\":{\"subjectId\":\"77\",\"list\":[{\"se\":0,\"ep\":0,\"resolution\":1080,"
                + "\"resourceId\":\"0\",\"resourceLink\":\"\",\"size\":\"2048\"}]}}";

        // when
        String filled = this.directFiles.withSizes(list);

        // then
        JSONObject item = new JSONObject(filled).getJSONObject("data").getJSONArray("list").getJSONObject(0);
        Assertions.assertThat(item.getString("resourceId")).isEqualTo("l1");
        Assertions.assertThat(this.directFiles.knownUrl("l1")).isEqualTo(this.server.url("/f.mp4"));
        Assertions.assertThat(this.server.hitsOn(UPLOAD_OF_SUBJECT)).isEqualTo(0);
    }

    @Test
    public void keepsTheDirectFileOfAResourceAfterManyOthersWereSized() {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        for (int i = 0; i < 33; i++) {
            this.directFiles.withSizes(resourceList(i, i + 1));
        }

        // when
        this.directFiles.withSizes(resourceList(0, 1));

        // then
        Assertions.assertThat(this.directFiles.knownUrl("r0")).isEqualTo(this.server.url("/f.mp4"));
    }

    @Test
    public void keepsTheResourceListWhenNoItemHasADirectFile() {
        // given
        putPosition("{\"data\":{\"list\":[]}}");
        String list = "{\"data\":{\"subjectId\":\"77\",\"list\":[{\"resourceId\":\"r1\",\"size\":\"1\"}]}}";

        // when
        String sized = this.directFiles.withSizes(list);

        // then
        Assertions.assertThat(sized).isEqualTo(list);
    }

    @Test
    public void buildsPlayInfoStreamsFromTheDirectFiles() throws JSONException {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, ("{\"data\":{\"list\":[{\"se\":1,\"ep\":2,\"resolution\":720,\"resourceId\":\"r1\","
                + "\"resourceLink\":\"" + ORIGIN + "\",\"size\":\"2048\",\"duration\":60,\"codecName\":\"h264\"},"
                + "{\"se\":9,\"ep\":9,\"resolution\":1080,\"resourceId\":\"other\"}]}}")
            .getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = this.directFiles
            .resolvePlayInfo(PlayAnswer.unlimited("{\"data\":{\"streams\":[]}}", "77", 1, 2), 0);

        // then
        JSONObject data = new JSONObject(playInfo).getJSONObject("data");
        JSONArray streams = data.getJSONArray("streams");
        Assertions.assertThat(streams.length()).isEqualTo(1);
        Assertions.assertThat(streams.getJSONObject(0).getString("url")).isEqualTo(this.server.url("/f.mp4"));
        Assertions.assertThat(streams.getJSONObject(0).getString("resolutions")).isEqualTo("720");
        Assertions.assertThat(streams.getJSONObject(0).getString("signCookie")).isEqualTo("");
        Assertions.assertThat(data.getString("displayResolutions")).isEqualTo("720");
    }

    @Test
    public void addsTheWebsiteHeightsThatTheDirectFilesLackToPlayInfo() throws JSONException {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(60).getBytes(StandardCharsets.UTF_8));
        putWebsite("{\"data\":{\"streams\":[{\"id\":\"w7\",\"url\":\"https://bcdnxw.example.com/720.mp4\","
                + "\"resolutions\":\"720\"},{\"id\":\"w1\",\"url\":\"https://bcdnxw.example.com/1080.mp4\","
                + "\"resolutions\":\"1080\"}]}}");

        // when
        String playInfo = this.directFiles
            .resolvePlayInfo(PlayAnswer.unlimited("{\"data\":{\"streams\":[]}}", "77", 1, 2), 0);

        // then
        JSONObject data = new JSONObject(playInfo).getJSONObject("data");
        JSONArray streams = data.getJSONArray("streams");
        Assertions.assertThat(streams.length()).isEqualTo(2);
        Assertions.assertThat(streams.getJSONObject(0).getString("url")).isEqualTo(this.server.url("/f.mp4"));
        Assertions.assertThat(streams.getJSONObject(1).getString("url"))
            .isEqualTo(DashServer.buildCdnUrl("77", 1, 2, "web1080-idw1.mp4"));
        Assertions.assertThat(data.getString("displayResolutions")).isEqualTo("720,1080");
    }

    @Test
    public void keepsPlayInfoToTheDirectFilesWhenWebsiteFilesAreNotServed() throws JSONException {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(60).getBytes(StandardCharsets.UTF_8));
        putWebsite("{\"data\":{\"streams\":[{\"id\":\"w1\",\"url\":\"https://bcdnxw.example.com/1080.mp4\","
                + "\"resolutions\":\"1080\"}]}}");
        this.directFiles.stopServingWebsiteFiles();

        // when
        String playInfo = this.directFiles
            .resolvePlayInfo(PlayAnswer.unlimited("{\"data\":{\"streams\":[]}}", "77", 1, 2), 0);

        // then
        Assertions.assertThat(new JSONObject(playInfo).getJSONObject("data").getString("displayResolutions"))
            .isEqualTo("720");
        Assertions.assertThat(this.server.hitsOn("/" + Endpoints.WEBSITE_PLAY)).isZero();
    }

    @Test
    public void replacesAPreviewWithTheLongerDirectFile() throws JSONException {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(6261).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoBeyondLimitOf(PREVIEW_PLAY_INFO);

        // then
        JSONObject stream = new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo(this.server.url("/f.mp4"));
        Assertions.assertThat(stream.getInt("duration")).isEqualTo(6261);
    }

    @Test
    public void keepsAPreviewWhenNoDirectFileIsLonger() {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(600).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoBeyondLimitOf(PREVIEW_PLAY_INFO);

        // then
        Assertions.assertThat(playInfo).isNull();
        Assertions.assertThat(this.server.hitsOn(POSITION_V2)).isZero();
    }

    @Test
    public void refusesAFileOneSecondLongerThanThePreview() {
        // given
        putSizedPosition();
        this.server.put(LISTING, SHORT_FILE_LISTING.getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoBeyondLimitOf(PREVIEW_PLAY_INFO);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    public void refusesAShortFileWhenTheAnswerHasNoStreams() {
        // given
        putSizedPosition();
        this.server.put(LISTING, SHORT_FILE_LISTING.getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoBeyondLimitOf(NO_STREAMS);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    public void playsTheFullWebsiteFileAtTheHeightOfAShortDirectFile() throws JSONException {
        // given
        putSizedPosition();
        this.server.put(LISTING, episodeListing(901).getBytes(StandardCharsets.UTF_8));
        putWebsite("{\"data\":{\"streams\":[{\"url\":\"https://bcdnxw.example.com/720.mp4\",\"resolutions\":\"720\","
                + "\"duration\":6261}]}}");

        // when
        String playInfo = playInfoBeyondLimitOf(PREVIEW_PLAY_INFO);

        // then
        JSONArray streams = new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams");
        Assertions.assertThat(streams.length()).isEqualTo(1);
        Assertions.assertThat(streams.getJSONObject(0).getString("url"))
            .isEqualTo(DashServer.buildCdnUrl("77", 1, 2, "web720.mp4"));
    }

    @Test
    public void keepsTheDirectFilesFoundBeforeTheDeadline() throws JSONException {
        // given
        this.server.put(LISTING,
                ("{\"data\":{\"list\":[{\"se\":1,\"ep\":2,\"resolution\":480,\"resourceId\":\"r1\","
                        + "\"resourceLink\":\"" + ORIGIN + "\",\"duration\":60},{\"se\":1,\"ep\":2,\"resolution\":720,"
                        + "\"resourceId\":\"slow\",\"resourceLink\":\"" + ORIGIN + "\",\"duration\":60}]}}")
                    .getBytes(StandardCharsets.UTF_8));
        putSizedPosition();
        DirectFiles slowFiles = new DirectFiles(new SlowApi(this.api, "slow"), new EpisodeLengths());
        PlayBudget.start();
        ShadowSystemClock.advanceBy(Duration.ofMillis(PlayBudget.TOTAL_MS - TIME_LEFT_MS));

        // when
        String playInfo;
        try {
            playInfo = slowFiles.resolvePlayInfo(PlayAnswer.unlimited(NO_STREAMS, "77", 1, 2), 0);
        } finally {
            PlayBudget.end();
        }

        // then
        Assertions.assertThat(new JSONObject(playInfo).getJSONObject("data").getString("displayResolutions"))
            .isEqualTo("480");
    }

    @Test
    public void replacesSeveralLowStreamsWithTheTallerDirectFile() throws JSONException {
        // given
        putSizedPosition();
        this.server.put(LISTING, episodeListing(2981, 1080).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoBeyondLimitOf(LOW_TIERS_PLAY_INFO);

        // then
        Assertions.assertThat(new JSONObject(playInfo).getJSONObject("data").getString("displayResolutions"))
            .isEqualTo("1080");
    }

    @Test
    public void replacesALowStreamWithTheTallerDirectFile() throws JSONException {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(2981, 1080).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoBeyondLimitOf(LOW_PLAY_INFO);

        // then
        JSONObject data = new JSONObject(playInfo).getJSONObject("data");
        Assertions.assertThat(data.getJSONArray("streams").getJSONObject(0).getString("url"))
            .isEqualTo(this.server.url("/f.mp4"));
        Assertions.assertThat(data.getString("displayResolutions")).isEqualTo("1080");
    }

    @Test
    public void readsTheLowStreamHeightFromItsPathWhenTheStreamListsTallerTiers() throws JSONException {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(2981, 1080).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoBeyondLimitOf(LISTED_TIERS_PLAY_INFO);

        // then
        JSONObject data = new JSONObject(playInfo).getJSONObject("data");
        Assertions.assertThat(data.getJSONArray("streams").getJSONObject(0).getString("url"))
            .isEqualTo(this.server.url("/f.mp4"));
    }

    @Test
    public void replacesALowStreamWithTheTallerWebsiteFileWhenTheAppListsNone() throws JSONException {
        // given
        this.server.put(LISTING, episodeListing(2981, 480).getBytes(StandardCharsets.UTF_8));
        putWebsite("{\"data\":{\"streams\":[{\"url\":\"https://bcdnxw.example.com/1080.mp4\",\"resolutions\":\"1080\","
                + "\"duration\":2981}]}}");

        // when
        String playInfo = playInfoBeyondLimitOf(LOW_PLAY_INFO);

        // then
        JSONObject data = new JSONObject(playInfo).getJSONObject("data");
        Assertions.assertThat(data.getJSONArray("streams").getJSONObject(0).getString("url"))
            .isEqualTo(DashServer.buildCdnUrl("77", 1, 2, "web1080.mp4"));
        Assertions.assertThat(data.getString("displayResolutions")).isEqualTo("1080");
    }

    @Test
    public void keepsALowStreamWhenTheDirectFileIsTheUpgradeNotice() {
        // given
        putPosition(UPGRADE_NOTICE_POSITION);
        this.server.put(LISTING, episodeListing(2981, 1080).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoBeyondLimitOf(LOW_PLAY_INFO);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    public void givesNoDirectFileWhenThePositionIsTheUpgradeNotice() {
        // given
        putPosition(UPGRADE_NOTICE_POSITION);

        // when
        String url = this.directFiles.resolveUrl("77", "r1", ORIGIN);

        // then
        Assertions.assertThat(url).isNull();
    }

    @Test
    public void keepsALowStreamWhenNoDirectFileIsTaller() {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(2981, 480).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoBeyondLimitOf(LOW_PLAY_INFO);

        // then
        Assertions.assertThat(playInfo).isNull();
        Assertions.assertThat(this.server.hitsOn(POSITION_V2)).isZero();
    }

    @Test
    public void asksForNoDirectFileWhenTheStreamHasTheListedLength() {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(6261).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoBeyondLimitOf(FULL_PLAY_INFO);

        // then
        Assertions.assertThat(playInfo).isNull();
        Assertions.assertThat(this.server.hitsOn(POSITION_V2)).isZero();
    }

    @Test
    public void replacesAShortStreamWhosePathNamesNoPreview() throws JSONException {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(6261).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoBeyondLimitOf(PREVIEW_PLAY_INFO.replace("/preview/", "/trial/"));

        // then
        JSONObject stream = new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getInt("duration")).isEqualTo(6261);
    }

    @Test
    public void replacesAPreviewThatClaimsTheFullLength() throws JSONException {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(6261).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = playInfoBeyondLimitOf(PREVIEW_PLAY_INFO.replace("900", "6262"));

        // then
        JSONObject stream = new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo(this.server.url("/f.mp4"));
    }

    @Test
    public void playsTheWebsiteFileWhenTheAppListingIsRefused() throws JSONException {
        // given
        putWebsite("{\"data\":{\"streams\":[{\"url\":\"https://bcdnxw.example.com/1080.mp4\",\"resolutions\":\"1080\","
                + "\"duration\":6261}]}}");

        // when
        String playInfo = playInfoBeyondLimitOf(PREVIEW_PLAY_INFO);

        // then
        JSONObject stream = new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo(DashServer.buildCdnUrl("77", 1, 2, "web1080.mp4"));
    }

    @Test
    public void playsTheDirectFileWhenThePlayRequestIsRefusedWithoutJson() throws JSONException {
        // when
        JSONObject playInfo = playInfoAfterRefusal("<html>");

        // then
        Assertions.assertThat(playInfo.getInt("code")).isZero();
        Assertions.assertThat(playInfo.getJSONObject("data").getJSONArray("streams").length()).isEqualTo(1);
    }

    @Test
    public void clearsTheRefusalCodeWhenADirectFileReplacesTheAnswer() throws JSONException {
        // when
        JSONObject playInfo = playInfoAfterRefusal("{\"code\":403,\"data\":{\"streams\":[]}}");

        // then
        Assertions.assertThat(playInfo.getInt("code")).isZero();
        Assertions.assertThat(playInfo.getJSONObject("data").getJSONArray("streams").length()).isEqualTo(1);
    }

    @Test
    public void givesNoPlayInfoWhenThereIsNoDirectFile() {
        // given
        putPosition("{\"data\":{\"list\":[]}}");
        this.server.put(LISTING, ("{\"data\":{\"list\":[{\"se\":1,\"ep\":2,\"resolution\":720,\"resourceId\":\"r1\","
                + "\"resourceLink\":\"" + ORIGIN + "\"}]}}")
            .getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = this.directFiles
            .resolvePlayInfo(PlayAnswer.unlimited("{\"data\":{\"streams\":[]}}", "77", 1, 2), 0);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    @SuppressWarnings("ConstantValue")
    public void givesNoPlayInfoWithoutASubject() {
        // when
        String playInfo = this.directFiles.resolvePlayInfo(PlayAnswer.unlimited("{}", null, 1, 2), 0);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    public void givesNoPlayInfoWithoutASeason() {
        // when
        String playInfo = this.directFiles.resolvePlayInfo(PlayAnswer.unlimited("{}", "77", -1, 2), 0);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    public void givesNoPlayInfoWithoutAnEpisode() {
        // when
        String playInfo = this.directFiles.resolvePlayInfo(PlayAnswer.unlimited("{}", "77", 1, -1), 0);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    private JSONObject playInfoAfterRefusal(String refusal) throws JSONException {
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(6261).getBytes(StandardCharsets.UTF_8));
        return new JSONObject(playInfoBeyondLimitOf(refusal));
    }

    private String playInfoBeyondLimitOf(String playInfo) {
        return this.directFiles.playInfoBeyond(limitOf(playInfo), 0);
    }

    private PlayAnswer limitOf(String playInfo) {
        return this.streamLimits.find(PlayAnswer.unlimited(playInfo, "77", 1, 2), (manifest) -> 0);
    }

    private static String episodeListing(int durationSeconds) {
        return episodeListing(durationSeconds, 720);
    }

    private static String episodeListing(int durationSeconds, int resolution) {
        return "{\"data\":{\"list\":[{\"se\":1,\"ep\":2,\"resolution\":" + resolution + ",\"resourceId\":\"r1\","
                + "\"resourceLink\":\"" + ORIGIN + "\",\"size\":\"2048\",\"duration\":" + durationSeconds + "}]}}";
    }

    private static String resourceList(int from, int to) {
        StringBuilder items = new StringBuilder();
        for (int i = from; i < to; i++) {
            items.append((i > from) ? "," : "")
                .append("{\"resourceId\":\"r")
                .append(i)
                .append("\",\"resourceLink\":\"")
                .append(ORIGIN)
                .append("\",\"size\":\"1\"}");
        }
        return "{\"data\":{\"subjectId\":\"77\",\"list\":[" + items + "]}}";
    }

    private void putWebsite(String playJson) {
        this.server.put("/" + Endpoints.SUBJECT, ("{\"data\":{\"detailUrl\":\"" + this.server.url("/detail/a") + "\"}}")
            .getBytes(StandardCharsets.UTF_8));
        this.server.put("/" + Endpoints.WEBSITE_PLAY, playJson.getBytes(StandardCharsets.UTF_8));
    }

    private void putSizedPosition() {
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
    }

    private void putPosition(String json) {
        this.server.put(POSITION_V2, json.getBytes(StandardCharsets.UTF_8));
        this.server.put(POSITION, json.getBytes(StandardCharsets.UTF_8));
    }

}
