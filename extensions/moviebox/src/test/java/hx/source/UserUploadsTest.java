/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package hx.source;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import hx.okhttp.ApiClient;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.assertj.core.api.Assertions;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class UserUploadsTest {

    private static final String BASE = "https://api.example.com/";

    private static final String FIRST_BY_SUBJECT = "/" + Endpoints.UPLOAD_OF_SUBJECT;

    private static final String COLLECTION_PAGE = "/" + Endpoints.UPLOAD_COLLECTION_DOWNLOADS + "?page=";

    private static final String VIDEO_DOWNLOAD = "/" + Endpoints.UPLOAD_DOWNLOADS;

    private static final String IN_COLLECTION = "{\"data\":{\"ugcVideoId\":\"v1\","
            + "\"belongToCollection\":{\"collectionId\":\"c1\"}}}";

    private static final String SINGLE_VIDEO = "{\"data\":{\"ugcVideoId\":\"v1\",\"belongToCollection\":null}}";

    private static final String HD_URL = "https://bcdn.example.com/resource/h265/hd.mp4?sign=s&t=1";

    private final Map<String, String> responses = new HashMap<>();

    private UserUploads userUploads;

    @Before
    public void createClient() {
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor((chain) -> answer(chain.request())).build();
        this.userUploads = new UserUploads(new ApiClient(getClass().getClassLoader(), client, BASE));
    }

    @Test
    public void fillsTheMissingLinkOfAnEpisodeFromItsUploadWithTheSameResolutionAndSize()
            throws IOException, JSONException {
        // given
        this.responses.put(FIRST_BY_SUBJECT, IN_COLLECTION);
        this.responses.put(COLLECTION_PAGE + 1, collectionPage(2, 40, 1, 40));
        JSONObject row = rowWithoutLink(2, 3, 1080, sizeOf(2, 3));

        // when
        List<JSONObject> filled = this.userUploads.fillMissingLinks("77", List.of(row));

        // then
        Assertions.assertThat(filled).containsExactly(row);
        Assertions.assertThat(row.getString("resourceId")).isEqualTo("id-2-3");
        Assertions.assertThat(row.getString("resourceLink")).isEqualTo(HD_URL);
    }

    @Test
    public void findsAnEpisodeOnALaterCollectionPage() throws IOException, JSONException {
        // given
        this.responses.put(FIRST_BY_SUBJECT, IN_COLLECTION);
        this.responses.put(COLLECTION_PAGE + 1, collectionPage(1, 130, 1, 50));
        this.responses.put(COLLECTION_PAGE + 2, collectionPage(1, 130, 51, 100));
        this.responses.put(COLLECTION_PAGE + 3, collectionPage(1, 130, 101, 130));
        JSONObject row = rowWithoutLink(1, 120, 1080, sizeOf(1, 120));

        // when
        List<JSONObject> filled = this.userUploads.fillMissingLinks("77", List.of(row));

        // then
        Assertions.assertThat(filled).containsExactly(row);
        Assertions.assertThat(row.getString("resourceId")).isEqualTo("id-1-120");
    }

    @Test
    public void fillsTheMissingLinkOfAMovieFromItsUploadDownloads() throws IOException, JSONException {
        // given
        this.responses.put(FIRST_BY_SUBJECT, SINGLE_VIDEO);
        this.responses.put(VIDEO_DOWNLOAD, "{\"data\":{\"items\":[" + item(0, 0) + "]}}");
        JSONObject row = rowWithoutLink(0, 0, 1080, sizeOf(0, 0));

        // when
        List<JSONObject> filled = this.userUploads.fillMissingLinks("77", List.of(row));

        // then
        Assertions.assertThat(filled).containsExactly(row);
        Assertions.assertThat(row.getString("resourceLink")).isEqualTo(HD_URL);
    }

    @Test
    public void asksForTheUploadOfASubjectOnce() throws IOException, JSONException {
        // given
        this.responses.put(FIRST_BY_SUBJECT, SINGLE_VIDEO);
        this.responses.put(VIDEO_DOWNLOAD, "{\"data\":{\"items\":[" + item(0, 0) + "]}}");
        this.userUploads.fillMissingLinks("77", List.of(rowWithoutLink(0, 0, 1080, sizeOf(0, 0))));
        this.responses.remove(FIRST_BY_SUBJECT);
        JSONObject row = rowWithoutLink(0, 0, 1080, sizeOf(0, 0));

        // when
        List<JSONObject> filled = this.userUploads.fillMissingLinks("77", List.of(row));

        // then
        Assertions.assertThat(filled).containsExactly(row);
    }

    @Test
    public void leavesTheLinkMissingWhenTheEpisodeHasNoFileOfThatSize() throws IOException, JSONException {
        // given
        this.responses.put(FIRST_BY_SUBJECT, IN_COLLECTION);
        this.responses.put(COLLECTION_PAGE + 1, collectionPage(2, 40, 1, 40));
        JSONObject row = rowWithoutLink(2, 3, 1080, sizeOf(2, 3) + 1);

        // when
        List<JSONObject> filled = this.userUploads.fillMissingLinks("77", List.of(row));

        // then
        Assertions.assertThat(filled).isEmpty();
        Assertions.assertThat(row.getString("resourceId")).isEqualTo("0");
        Assertions.assertThat(row.getString("resourceLink")).isEmpty();
    }

    @Test
    public void leavesTheLinkMissingWhenTheSubjectHasNoUserUpload() throws IOException, JSONException {
        // given
        this.responses.put(FIRST_BY_SUBJECT, "{\"code\":0,\"data\":null}");
        JSONObject row = rowWithoutLink(1, 1, 1080, sizeOf(1, 1));

        // when
        List<JSONObject> filled = this.userUploads.fillMissingLinks("77", List.of(row));

        // then
        Assertions.assertThat(filled).isEmpty();
        Assertions.assertThat(row.getString("resourceLink")).isEmpty();
    }

    @Test
    public void asksNothingWhenEveryRowHasALink() throws IOException, JSONException {
        // given
        JSONObject row = rowWithoutLink(1, 1, 480, 1).put("resourceId", "r1").put("resourceLink", HD_URL);

        // when
        List<JSONObject> filled = this.userUploads.fillMissingLinks("77", List.of(row));

        // then
        Assertions.assertThat(filled).isEmpty();
    }

    private Response answer(Request request) throws IOException {
        String page = request.url().queryParameter("page");
        String target = request.url().encodedPath() + ((page != null) ? "?page=" + page : "");
        String body = this.responses.get(target);
        if (body == null) {
            throw new IOException("unexpected request " + target);
        }
        return new Response.Builder().request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(ResponseBody.create(body, MediaType.get("application/json")))
            .build();
    }

    private static JSONObject rowWithoutLink(int season, int episode, int resolution, long size) throws JSONException {
        return new JSONObject().put("se", season)
            .put("ep", episode)
            .put("resolution", resolution)
            .put("size", String.valueOf(size))
            .put("resourceId", "0")
            .put("resourceLink", "");
    }

    private static String collectionPage(int season, int total, int fromEpisode, int toEpisode) {
        StringBuilder items = new StringBuilder();
        for (int episode = fromEpisode; episode <= toEpisode; episode++) {
            items.append((episode > fromEpisode) ? "," : "").append(item(season, episode));
        }
        return "{\"data\":{\"pager\":{\"totalCount\":" + total + "},\"items\":[" + items + "]}}";
    }

    private static String item(int season, int episode) {
        return "{\"epTitle\":\"S" + season + "EP" + episode + "\",\"resources\":[" + "{\"id\":\"low-" + season + "-"
                + episode + "\",\"url\":\"https://bcdn.example.com/low.mp4\"," + "\"resolutions\":\"480\",\"size\":\""
                + (sizeOf(season, episode) / 3) + "\"}," + "{\"id\":\"id-" + season + "-" + episode + "\",\"url\":\""
                + HD_URL + "\"," + "\"resolutions\":\"1080\",\"size\":\"" + sizeOf(season, episode) + "\"}]}";
    }

    private static long sizeOf(int season, int episode) {
        return 300_000_000L + season * 1000L + episode;
    }

}
