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
package hx.tabs;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.content.Context;
import hx.okhttp.ClientInterceptors;
import hx.platform.PatchSwitches;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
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
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class HomeInterceptorTest {

    private static final String LIVE = row("1", "SPORT_LIVE", "Live");

    private static final String MOVIES = row("2", "SUBJECTS_MOVIE", "Movies");

    private static final String BANNER = row("3", "BANNER", "IN Banner");

    private final Context context = RuntimeEnvironment.getApplication();

    private final HomeInterceptor interceptor = new HomeInterceptor(getClass().getClassLoader(), this.context);

    private final List<HttpUrl> requests = new ArrayList<>();

    private final List<String> pages = new ArrayList<>();

    @After
    public void clearPreferences() {
        for (String name : Arrays.asList("hx_moviebox_home", PatchSwitches.PREFERENCES_NAME)) {
            this.context.getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit();
        }
    }

    @Test
    public void recordsTheRowsAndKeepsTheAnswerWhenNothingIsHidden() throws Exception {
        // given
        this.pages.add(page(false, LIVE, MOVIES));

        // when
        String body = fetch(0, 1, "");

        // then
        Assertions.assertThat(body).isEqualTo(this.pages.get(0));
        Assertions.assertThat(new HomeCatalog(this.context).rows("1"))
            .extracting((row) -> row.title)
            .containsExactly("Live", "Movies");
    }

    @Test
    public void hidesARowThatWasRenamed() throws Exception {
        // given
        hide("1", LIVE);
        this.pages.add(page(false, BANNER, row("1", "SPORT_LIVE", "En vivo"), MOVIES));

        // when
        String body = fetch(0, 1, "");

        // then
        Assertions.assertThat(titles(body)).containsExactly("IN Banner", "Movies");
    }

    @Test
    public void keepsTheRowOnAnotherCategory() throws Exception {
        // given
        hide("5", LIVE);
        this.pages.add(page(false, BANNER, LIVE, MOVIES));

        // when
        String body = fetch(0, 1, "");

        // then
        Assertions.assertThat(titles(body)).containsExactly("IN Banner", "Live", "Movies");
    }

    @Test
    public void hidesTheSameRowUnderAnotherCountrysId() throws Exception {
        // given
        hide("5", MOVIES);
        this.pages.add(page(false, LIVE, row("99", "SUBJECTS_MOVIE", "Movies")));

        // when
        String body = fetch(5, 1, "");

        // then
        Assertions.assertThat(titles(body)).containsExactly("Live");
    }

    @Test
    public void loadsTheNextPageWhenEveryRowOfAPageIsHidden() throws Exception {
        // given
        hide("5", LIVE);
        this.pages.add(page(true, LIVE));
        this.pages.add(page(true, MOVIES));
        this.pages.add(page(false, BANNER));

        // when
        String first = fetch(5, 1, "");
        String second = fetch(5, 2, "");

        // then
        Assertions.assertThat(titles(first)).containsExactly("Movies");
        Assertions.assertThat(titles(second)).containsExactly("IN Banner");
        Assertions.assertThat(this.requests)
            .extracting((url) -> url.queryParameter("pageNum"))
            .containsExactly("1", "2", "3");
    }

    @Test
    public void answersWithOneBlankRowWhenTheWholeCategoryIsHidden() throws Exception {
        // given
        hide("5", LIVE);
        this.pages.add(page(false, LIVE));

        // when
        JSONObject data = new JSONObject(fetch(5, 1, "")).getJSONObject("data");

        // then
        Assertions.assertThat(data.getJSONArray("items").length()).isEqualTo(1);
        Assertions.assertThat(data.getJSONArray("items").getJSONObject(0).getString("title")).isEmpty();
    }

    @Test
    public void keepsTrendingBelowTheSearchBarWithoutItsBanner() throws Exception {
        // given
        hide("1", BANNER);
        this.pages.add(page(false, BANNER, LIVE));

        // when
        String first = fetch(0, 1, "");

        // then
        Assertions.assertThat(titles(first)).containsExactly("\u00a0", "\u00a0", "\u00a0", "Live");
    }

    @Test
    public void keepsTheNextTrendingPageBelowTheSearchBarWhenTheFirstIsHidden() throws Exception {
        // given
        hide("1", BANNER);
        this.pages.add(page(true, BANNER));
        this.pages.add(page(false, MOVIES));

        // when
        String first = fetch(0, 1, "");

        // then
        Assertions.assertThat(titles(first)).containsExactly("\u00a0", "\u00a0", "\u00a0", "Movies");
    }

    @Test
    public void addsNoSpaceToTrendingWithItsBanner() throws Exception {
        // given
        hide("1", LIVE);
        this.pages.add(page(false, BANNER, LIVE));

        // when
        String first = fetch(0, 1, "");

        // then
        Assertions.assertThat(titles(first)).hasSize(1);
    }

    @Test
    public void sendsTheCachedVersionOnlyForRecordedUnfilteredRows() throws Exception {
        // given
        this.pages.add(page(false, LIVE, MOVIES));

        // when
        fetch(5, 1, "server");
        fetch(5, 1, "server");
        hide("5", LIVE);
        String marked = new JSONObject(fetch(5, 1, "server")).getJSONObject("data").getString("version");
        HiddenHomeItems.saveRows(this.context, Collections.emptyList());
        fetch(5, 1, marked);

        // then
        Assertions.assertThat(this.requests)
            .extracting((url) -> url.queryParameter("version"))
            .containsExactly("", "server", "", "");
    }

    @Test
    public void keepsTheRecordedRowsWhenTheServerReportsNoChange() throws Exception {
        // given
        this.pages.add(page(false, LIVE));
        fetch(5, 1, "");
        this.pages.set(0, page(false));

        // when
        fetch(5, 1, "server");

        // then
        Assertions.assertThat(new HomeCatalog(this.context).rows("5")).hasSize(1);
    }

    @Test
    public void keepsAnAnswerThatIsNotJson() throws Exception {
        // given
        hide("5", LIVE);
        this.pages.add("{\"data\":");

        // when
        String body = fetch(5, 1, "");

        // then
        Assertions.assertThat(body).isEqualTo("{\"data\":");
    }

    private void hide(String tabId, String item) throws JSONException {
        HiddenHomeItems.saveRows(this.context,
                Collections.singletonList(HomeRow.fromItem(tabId, new JSONObject(item))));
    }

    private String fetch(int tabId, int page, String version) throws Exception {
        ClassLoader loader = getClass().getClassLoader();
        OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor((Interceptor) ClientInterceptors.proxy(loader, this.interceptor))
            .addInterceptor(this::answer)
            .build();
        String url = "https://api.example.com/wefeed-mobile-bff/tab-operating-page?tabId=" + tabId + "&pageNum=" + page
                + "&pageSize=8&version=" + version;
        try (Response response = client.newCall(new Request.Builder().url(url).build()).execute()) {
            return response.body().string();
        }
    }

    private Response answer(Interceptor.Chain chain) throws IOException {
        HttpUrl url = chain.request().url();
        this.requests.add(url);
        int page = Integer.parseInt(url.queryParameter("pageNum"));
        return new Response.Builder().request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(ResponseBody.create(this.pages.get(page - 1), MediaType.parse("application/json")))
            .build();
    }

    private static List<String> titles(String body) throws JSONException {
        JSONArray items = new JSONObject(body).getJSONObject("data").getJSONArray("items");
        List<String> titles = new ArrayList<>();
        for (int i = 0; i < items.length(); i++) {
            titles.add(items.getJSONObject(i).getString("title"));
        }
        return titles;
    }

    private static String page(boolean hasMore, String... rows) {
        return "{\"data\":{\"version\":\"server\",\"hasMore\":" + hasMore + ",\"items\":[" + String.join(",", rows)
                + "]}}";
    }

    private static String row(String opId, String type, String title) {
        return "{\"opId\":\"" + opId + "\",\"type\":\"" + type + "\",\"title\":\"" + title + "\"}";
    }

}
