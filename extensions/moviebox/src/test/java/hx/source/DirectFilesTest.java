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

import hx.loopback.DashServer;
import hx.okhttp.ApiClient;
import hx.testing.LocalCdn;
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

    private static final String FULL_PLAY_INFO = "{\"data\":{\"streams\":[{\"url\":"
            + "\"https://cdn.example.com/dash/77_0_0_360_h265_977/index_web.mpd\",\"duration\":6261}]}}";

    private LocalCdn server;

    private DirectFiles directFiles;

    @Before
    public void startServer() throws IOException {
        this.server = new LocalCdn(null);
        this.server.put("/f.mp4", new byte[2048]);
        ApiClient api = new ApiClient(getClass().getClassLoader(), new OkHttpClient(), this.server.url(""));
        this.directFiles = new DirectFiles(api);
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
        String playInfo = this.directFiles.playInfoFor("{\"data\":{\"streams\":[]}}", "77", 1, 2);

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
    public void replacesAPreviewWithTheLongerDirectFile() throws JSONException {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(6261).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = this.directFiles.playInfoLongerThanPreview(PREVIEW_PLAY_INFO, "77", 1, 2);

        // then
        JSONObject stream = new JSONObject(playInfo).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo(this.server.url("/f.mp4"));
        Assertions.assertThat(stream.getInt("duration")).isEqualTo(6261);
    }

    @Test
    public void keepsAPreviewWhenNoDirectFileIsLonger() {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(900).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = this.directFiles.playInfoLongerThanPreview(PREVIEW_PLAY_INFO, "77", 1, 2);

        // then
        Assertions.assertThat(playInfo).isNull();
        Assertions.assertThat(this.server.hitsOn(POSITION_V2)).isZero();
    }

    @Test
    public void asksForNoDirectFileWhenTheStreamIsNoPreview() {
        // given
        this.server.put(LISTING, episodeListing(6261).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = this.directFiles.playInfoLongerThanPreview(FULL_PLAY_INFO, "77", 1, 2);

        // then
        Assertions.assertThat(playInfo).isNull();
        Assertions.assertThat(this.server.hitsOn(LISTING)).isZero();
    }

    @Test
    public void replacesALowStreamWithTheTallerDirectFile() throws JSONException {
        // given
        putPosition("{\"data\":{\"list\":[{\"resourceLink\":\"" + this.server.url("/f.mp4") + "\",\"size\":2048}]}}");
        this.server.put(LISTING, episodeListing(2981, 1080).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = this.directFiles.playInfoTallerThanLowStream(LOW_PLAY_INFO, "77", 1, 2);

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
        String playInfo = this.directFiles.playInfoTallerThanLowStream(LISTED_TIERS_PLAY_INFO, "77", 1, 2);

        // then
        JSONObject data = new JSONObject(playInfo).getJSONObject("data");
        Assertions.assertThat(data.getJSONArray("streams").getJSONObject(0).getString("url"))
            .isEqualTo(this.server.url("/f.mp4"));
    }

    @Test
    public void replacesALowStreamWithTheTallerWebsiteFileWhenTheAppListsNone() throws JSONException {
        // given
        this.server.put(LISTING, episodeListing(2981, 480).getBytes(StandardCharsets.UTF_8));
        this.server.put("/" + Endpoints.SUBJECT, ("{\"data\":{\"detailUrl\":\"" + this.server.url("/detail/a") + "\"}}")
            .getBytes(StandardCharsets.UTF_8));
        this.server.put("/" + Endpoints.WEBSITE_PLAY,
                ("{\"data\":{\"streams\":[{\"url\":"
                        + "\"https://bcdnxw.example.com/1080.mp4\",\"resolutions\":\"1080\",\"duration\":2981}]}}")
                    .getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = this.directFiles.playInfoTallerThanLowStream(LOW_PLAY_INFO, "77", 1, 2);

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
        String playInfo = this.directFiles.playInfoTallerThanLowStream(LOW_PLAY_INFO, "77", 1, 2);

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
        String playInfo = this.directFiles.playInfoTallerThanLowStream(LOW_PLAY_INFO, "77", 1, 2);

        // then
        Assertions.assertThat(playInfo).isNull();
        Assertions.assertThat(this.server.hitsOn(POSITION_V2)).isZero();
    }

    @Test
    public void asksForNoDirectFileWhenTheStreamIsNoLowStream() {
        // given
        this.server.put(LISTING, episodeListing(6261).getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = this.directFiles.playInfoTallerThanLowStream(FULL_PLAY_INFO, "77", 1, 2);

        // then
        Assertions.assertThat(playInfo).isNull();
        Assertions.assertThat(this.server.hitsOn(LISTING)).isZero();
    }

    @Test
    public void asksForNoDirectFileWhenThePlayInfoIsUnreadable() {
        // when
        String playInfo = this.directFiles.playInfoLongerThanPreview("<html>", "77", 1, 2);

        // then
        Assertions.assertThat(playInfo).isNull();
        Assertions.assertThat(this.server.hitsOn(LISTING)).isZero();
    }

    @Test
    public void givesNoPlayInfoWhenThereIsNoDirectFile() {
        // given
        putPosition("{\"data\":{\"list\":[]}}");
        this.server.put(LISTING, ("{\"data\":{\"list\":[{\"se\":1,\"ep\":2,\"resolution\":720,\"resourceId\":\"r1\","
                + "\"resourceLink\":\"" + ORIGIN + "\"}]}}")
            .getBytes(StandardCharsets.UTF_8));

        // when
        String playInfo = this.directFiles.playInfoFor("{\"data\":{\"streams\":[]}}", "77", 1, 2);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    @SuppressWarnings("ConstantValue")
    public void givesNoPlayInfoWithoutASubject() {
        // when
        String playInfo = this.directFiles.playInfoFor("{}", null, 1, 2);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    public void givesNoPlayInfoWithoutASeason() {
        // when
        String playInfo = this.directFiles.playInfoFor("{}", "77", -1, 2);

        // then
        Assertions.assertThat(playInfo).isNull();
    }

    @Test
    public void givesNoPlayInfoWithoutAnEpisode() {
        // when
        String playInfo = this.directFiles.playInfoFor("{}", "77", 1, -1);

        // then
        Assertions.assertThat(playInfo).isNull();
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

    private void putPosition(String json) {
        this.server.put(POSITION_V2, json.getBytes(StandardCharsets.UTF_8));
        this.server.put(POSITION, json.getBytes(StandardCharsets.UTF_8));
    }

}
