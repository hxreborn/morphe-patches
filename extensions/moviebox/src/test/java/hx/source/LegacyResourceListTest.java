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
import java.util.ArrayList;
import java.util.List;

import hx.okhttp.ApiClient;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.assertj.core.api.Assertions;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class LegacyResourceListTest {

    private static final String BASE = "https://api.example.com/";

    private static final String HD_URL = "https://bcdn.example.com/resource/h265/hd.mp4?sign=s&t=1";

    private static final int LISTED_EPISODES = 30;

    private final List<Request> requests = new ArrayList<>();

    private int missingFromEpisode = Integer.MAX_VALUE;

    private LegacyResourceList legacyResourceList;

    @Before
    public void createClient() {
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor((chain) -> {
            try {
                return answer(chain.request());
            } catch (JSONException ex) {
                throw new IOException(ex);
            }
        }).build();
        this.legacyResourceList = new LegacyResourceList(new ApiClient(getClass().getClassLoader(), client, BASE));
    }

    @Test
    public void fillsTheMissingLinkOfAMovieWithTheSameResolutionAndSize() throws IOException, JSONException {
        // given
        JSONObject row = rowWithoutLink(0, 0, 1080, sizeOf(0, 0));

        // when
        List<JSONObject> filled = this.legacyResourceList.fillMissingLinks("77", List.of(row));

        // then
        Assertions.assertThat(filled).containsExactly(row);
        Assertions.assertThat(row.getString("resourceId")).isEqualTo("id-0-0-1080");
        Assertions.assertThat(row.getString("resourceLink")).isEqualTo(HD_URL);
    }

    @Test
    public void asksForTheEpisodesOfOneSeasonAndResolutionInPagesOfTwenty() throws IOException, JSONException {
        // given
        List<JSONObject> rows = new ArrayList<>();
        for (int episode = 1; episode <= 25; episode++) {
            rows.add(rowWithoutLink(2, episode, 1080, sizeOf(2, episode)));
        }

        // when
        List<JSONObject> filled = this.legacyResourceList.fillMissingLinks("77", rows);

        // then
        Assertions.assertThat(filled).hasSize(25);
        Assertions.assertThat(this.requests)
            .extracting((request) -> request.url().queryParameter("epFrom"))
            .containsExactly("1", "21");
        Assertions.assertThat(this.requests.get(0).url().encodedPath()).isEqualTo("/" + Endpoints.LEGACY_RESOURCE_LIST);
    }

    @Test
    public void keepsTheLinksFilledBeforeAListingPageGoesMissing() throws JSONException {
        // given
        List<JSONObject> rows = new ArrayList<>();
        for (int episode = 1; episode <= 45; episode++) {
            rows.add(rowWithoutLink(2, episode, 1080, sizeOf(2, episode)));
        }
        this.missingFromEpisode = 21;

        // when
        Assertions.assertThatThrownBy(() -> this.legacyResourceList.fillMissingLinks("77", rows))
            .isInstanceOf(IOException.class);

        // then
        Assertions.assertThat(rows.get(19).getString("resourceLink")).isEqualTo(HD_URL);
        Assertions.assertThat(rows.get(20).getString("resourceLink")).isEmpty();
        Assertions.assertThat(this.requests).hasSize(2);
    }

    @Test
    public void asksOnceWhenTheListIsMissing() {
        // given
        this.missingFromEpisode = 0;

        // when
        Assertions
            .assertThatThrownBy(() -> this.legacyResourceList.fillMissingLinks("77",
                    List.of(rowWithoutLink(0, 0, 1080, sizeOf(0, 0)), rowWithoutLink(0, 0, 720, 1))))
            .isInstanceOf(IOException.class);

        // then
        Assertions.assertThat(this.requests).hasSize(1);
    }

    @Test
    public void leavesTheLinkMissingWhenNoListedFileHasThatSize() throws IOException, JSONException {
        // given
        JSONObject row = rowWithoutLink(1, 3, 1080, sizeOf(1, 3) + 1);

        // when
        List<JSONObject> filled = this.legacyResourceList.fillMissingLinks("77", List.of(row));

        // then
        Assertions.assertThat(filled).isEmpty();
        Assertions.assertThat(row.getString("resourceLink")).isEmpty();
    }

    @Test
    public void leavesTheLinkMissingWhenTheListAnswersTheUpgradeNotice() throws IOException, JSONException {
        // given
        JSONObject row = rowWithoutLink(0, 0, 1080, sizeOf(0, 0));

        // when
        List<JSONObject> filled = this.legacyResourceList.fillMissingLinks("upgrade", List.of(row));

        // then
        Assertions.assertThat(filled).isEmpty();
    }

    @Test
    public void leavesTheLinkMissingWhenOnlyTheUpgradeNoticeMatchesTheRow() throws IOException, JSONException {
        // given
        JSONObject row = rowWithoutLink(0, 0, 1080, 824720);

        // when
        List<JSONObject> filled = this.legacyResourceList.fillMissingLinks("upgrade", List.of(row));

        // then
        Assertions.assertThat(filled).isEmpty();
        Assertions.assertThat(row.getString("resourceLink")).isEmpty();
    }

    @Test
    public void asksNothingWhenEveryRowHasALink() throws IOException, JSONException {
        // given
        JSONObject linked = new JSONObject().put("se", 0)
            .put("ep", 0)
            .put("resolution", 480)
            .put("size", String.valueOf(sizeOf(0, 0)))
            .put("resourceId", "r1")
            .put("resourceLink", HD_URL);

        // when
        List<JSONObject> filled = this.legacyResourceList.fillMissingLinks("77", List.of(linked));

        // then
        Assertions.assertThat(filled).isEmpty();
        Assertions.assertThat(this.requests).isEmpty();
    }

    private Response answer(Request request) throws JSONException {
        this.requests.add(request);
        if (Integer.parseInt(request.url().queryParameter("epFrom")) >= this.missingFromEpisode) {
            return response(request, 404, "");
        }
        String body = "upgrade".equals(request.url().queryParameter("subjectId")) ? upgradeNoticeListing()
                : listing(request);
        return response(request, 200, body);
    }

    private static Response response(Request request, int code, String body) {
        return new Response.Builder().request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message((code == 200) ? "OK" : "Not Found")
            .body(ResponseBody.create(body, MediaType.get("application/json")))
            .build();
    }

    private static String listing(Request request) throws JSONException {
        int season = Integer.parseInt(request.url().queryParameter("se"));
        int resolution = Integer.parseInt(request.url().queryParameter("resolution"));
        int from = Integer.parseInt(request.url().queryParameter("epFrom"));
        int to = Integer.parseInt(request.url().queryParameter("epTo"));
        JSONArray rows = new JSONArray();
        for (int episode = from; episode <= Math.min(to, LISTED_EPISODES); episode++) {
            rows.put(rowWithoutLink(season, episode, resolution, sizeOf(season, episode))
                .put("resourceId", "id-" + season + "-" + episode + "-" + resolution)
                .put("resourceLink", HD_URL));
        }
        return new JSONObject().put("data", new JSONObject().put("list", rows)).toString();
    }

    private static String upgradeNoticeListing() {
        return "{\"data\":{\"list\":[{\"se\":0,\"ep\":0,\"resolution\":1080,\"size\":\"824720"
                + "\",\"resourceId\":\"-5709990080383646759\","
                + "\"resourceLink\":\"https://macdn.aoneroom.com/other/2026/10/notice.mp4\"}]}}";
    }

    private static JSONObject rowWithoutLink(int season, int episode, int resolution, long size) throws JSONException {
        return new JSONObject().put("se", season)
            .put("ep", episode)
            .put("resolution", resolution)
            .put("size", String.valueOf(size))
            .put("resourceId", "0")
            .put("resourceLink", "");
    }

    private static long sizeOf(int season, int episode) {
        return 300_000_000L + season * 1000L + episode;
    }

}
