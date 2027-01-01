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
package hx.search;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import android.net.Uri;
import org.assertj.core.api.Assertions;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class TvSearchResultsTest {

    private static final String REFUSED = "{\"code\":0,\"data\":{\"items\":[],\"pager\":null,\"tabs\":[]}}";

    private static final String PAST_LAST_ROW = "{\"code\":0,\"data\":{\"items\":[],\"pager\":{\"hasMore\":false}}}";

    private static final String WITH_ROWS = "{\"code\":0,\"data\":{\"items\":[{\"title\":\"Moana\"}]}}";

    private static final String SERVER_ERROR = "{\"code\":500,\"message\":\"busy\"}";

    private static final String PLAYABLE_SERIES = "{\"subjectId\":\"77\",\"subjectType\":2,\"title\":\"Classroom\","
            + "\"duration\":\"\",\"hasResource\":true}";

    private static final String SERIES_WITHOUT_FILES = "{\"subjectId\":\"78\",\"subjectType\":2,\"title\":\"Empty\","
            + "\"hasResource\":false}";

    private static final String MUSIC_VIDEO = "{\"subjectId\":\"79\",\"subjectType\":6,\"title\":\"Song\","
            + "\"hasResource\":true}";

    private String phoneRequestBody;

    @Test
    public void emptySearchListsPlayablePhoneResults() throws JSONException {
        JSONObject data = new JSONObject(
                rewrite(1, 0, REFUSED, phoneAnswer(SERIES_WITHOUT_FILES, PLAYABLE_SERIES, MUSIC_VIDEO)))
            .getJSONObject("data");

        JSONArray items = data.getJSONArray("items");
        Assertions.assertThat(items.length()).isEqualTo(1);
        Assertions.assertThat(items.getJSONObject(0).getString("title")).isEqualTo("Classroom");
        Assertions.assertThat(items.getJSONObject(0).has("duration")).isFalse();
        Assertions.assertThat(data.getJSONObject("pager").getBoolean("hasMore")).isTrue();
    }

    @Test
    public void phoneSearchGetsTheSameTextPageAndType() throws JSONException {
        rewrite(2, 7, REFUSED, phoneAnswer());

        JSONObject sent = new JSONObject(this.phoneRequestBody);
        Assertions.assertThat(sent.getString("keyword")).isEqualTo("tom & class");
        Assertions.assertThat(sent.getInt("page")).isEqualTo(2);
        Assertions.assertThat(sent.getInt("subjectType")).isEqualTo(7);
    }

    @Test
    public void searchWithRowsDoesNotAskThePhone() {
        assertPhoneNotAsked(1, 0, WITH_ROWS);
    }

    @Test
    public void serverErrorDoesNotAskThePhone() {
        assertPhoneNotAsked(1, 0, SERVER_ERROR);
    }

    @Test
    public void pageAfterTheLastTvRowDoesNotAskThePhone() {
        assertPhoneNotAsked(3, 0, PAST_LAST_ROW);
    }

    @Test
    public void searchWithoutPlayablePhoneResultsStaysEmpty() {
        Assertions.assertThat(rewrite(1, 0, PAST_LAST_ROW, phoneAnswer(MUSIC_VIDEO))).isEqualTo(PAST_LAST_ROW);
        Assertions.assertThat(this.phoneRequestBody).isNotNull();
    }

    @Test
    public void failedPhoneSearchKeepsTheEmptyAnswer() {
        byte[] body = REFUSED.getBytes(StandardCharsets.UTF_8);

        byte[] rewritten = TvSearchResults.rewrite(request(1, 0), body, (requestBody) -> {
            throw new IOException("no network");
        });

        Assertions.assertThat(rewritten).isSameAs(body);
    }

    @Test
    public void rewritesOnlySearchResults() {
        Assertions.assertThat(TvSearchResults.rewrites(request(1, 0).toString())).isTrue();
        Assertions.assertThat(TvSearchResults.rewrites("https://tv.example.com/wefeed-tv-bff/search/suggest?keyword=a"))
            .isFalse();
    }

    private void assertPhoneNotAsked(int page, int type, String body) {
        Assertions.assertThat(rewrite(page, type, body, phoneAnswer(PLAYABLE_SERIES))).isEqualTo(body);
        Assertions.assertThat(this.phoneRequestBody).isNull();
    }

    private String rewrite(int page, int type, String body, String phoneAnswer) {
        return new String(
                TvSearchResults.rewrite(request(page, type), body.getBytes(StandardCharsets.UTF_8), (requestBody) -> {
                    this.phoneRequestBody = requestBody;
                    return phoneAnswer;
                }), StandardCharsets.UTF_8);
    }

    private static Uri request(int page, int type) {
        return Uri.parse("https://tv.example.com/wefeed-tv-bff/search/result?keyword=tom%20%26%20class&page=" + page
                + "&perPage=24&subjectType=" + type);
    }

    private static String phoneAnswer(String... rows) {
        return "{\"code\":0,\"data\":{\"items\":[" + String.join(",", rows) + "],\"pager\":{\"hasMore\":true}}}";
    }

}
