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

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.content.Context;
import hx.testing.PrivateLogs;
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
public final class HiddenCategoriesTest {

    private static final String TABS = "{\"data\":{\"version\":\"v1\",\"bottomTabs\":["
            + "{\"btTabCode\":\"HOME\",\"defaultSubTabCode\":\"\",\"subTabs\":["
            + "{\"tabCode\":\"AD\",\"tabId\":10,\"name\":\"Offers\",\"type\":\"H5Tab\"},"
            + "{\"tabCode\":\"Football\",\"tabId\":33,\"name\":\"Football\",\"type\":\"OperateTab\"},"
            + "{\"tabCode\":\"Trending\",\"tabId\":1,\"name\":\"Trending\",\"type\":\"TrenTab\"},"
            + "{\"tabCode\":\"Kids\",\"tabId\":23,\"name\":\"Kids\",\"type\":\"OperateTab\"}]},"
            + "{\"btTabCode\":\"NOVEL\",\"btTabType\":\"BT_NOVEL\",\"name\":\"NovelHub\"},"
            + "{\"btTabCode\":\"SHORTTV\",\"btTabType\":\"BT_SHORTTV\",\"name\":\"ShortTV\"},"
            + "{\"btTabCode\":\"ME\",\"subTabs\":[]}]}}";

    private final Context context = RuntimeEnvironment.getApplication();

    private final HomeCatalog catalog = new HomeCatalog(this.context);

    @After
    public void clearCatalog() {
        this.context.getSharedPreferences("hx_moviebox_home", Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void recordsEveryCategoryTheServerOffers() {
        // when
        HomeTabs.recordAndHide(TABS, this.catalog, setOf("Kids"), Collections.emptySet());

        // then
        Assertions.assertThat(this.catalog.categories())
            .extracting((category) -> category.code)
            .containsExactly("AD", "Football", "Trending", "Kids");
    }

    @Test
    public void removesOnlyTheHiddenBottomTab() throws JSONException {
        // when
        String rewritten = HomeTabs.recordAndHide(TABS, this.catalog, Collections.emptySet(), setOf("SHORTTV"));

        // then
        JSONObject data = new JSONObject(rewritten).getJSONObject("data");
        JSONArray bottomTabs = data.getJSONArray("bottomTabs");
        Assertions.assertThat(bottomTabs.length()).isEqualTo(3);
        Assertions.assertThat(bottomTabs.getJSONObject(1).getString("btTabCode")).isEqualTo("NOVEL");
        Assertions.assertThat(bottomTabs.getJSONObject(2).getString("btTabCode")).isEqualTo("ME");
        Assertions.assertThat(data.getString("version")).isNotEqualTo("v1");
    }

    @Test
    public void givesTheCenterTabASmallIconOnceItLeavesTheCenter() throws JSONException {
        // given
        String vip = TABS.replace("{\"btTabCode\":\"ME\"",
                "{\"btTabCode\":\"29\",\"icon\":{\"defaultIcon\":\"\",\"selectIcon\":\"\","
                        + "\"defaultBigIcon\":\"vip.png\",\"selectBigIcon\":\"vip-on.png\"}},{\"btTabCode\":\"ME\"");

        // when
        String rewritten = HomeTabs.recordAndHide(vip, this.catalog, Collections.emptySet(), setOf("NOVEL"));

        // then
        JSONObject icon = new JSONObject(rewritten).getJSONObject("data")
            .getJSONArray("bottomTabs")
            .getJSONObject(2)
            .getJSONObject("icon");
        Assertions.assertThat(icon.getString("defaultIcon")).isEqualTo("vip.png");
        Assertions.assertThat(icon.getString("selectIcon")).isEqualTo("vip-on.png");
    }

    @Test
    public void offersAHiddenBottomTabButNeverHomeOrMe() {
        // when
        HomeTabs.recordAndHide(TABS, this.catalog, Collections.emptySet(), setOf("SHORTTV"));

        // then
        Assertions.assertThat(this.catalog.bottomTabs())
            .extracting((tab) -> tab.name)
            .containsExactly("NovelHub", "ShortTV");
    }

    @Test
    public void keepsTheResponseWhenNothingIsHidden() {
        Assertions
            .assertThat(HomeTabs.recordAndHide(TABS, this.catalog, Collections.emptySet(), Collections.emptySet()))
            .isSameAs(TABS);
    }

    @Test
    public void keepsTheHostStartCategoryWhileTrendingShows() throws JSONException {
        // when
        JSONObject home = hide("Kids");

        // then
        Assertions.assertThat(codes(home)).containsExactly("AD", "Football", "Trending");
        Assertions.assertThat(home.getString("defaultSubTabCode")).isEmpty();
    }

    @Test
    public void startsOnTheFirstCategoryWithRowsWhenTrendingIsHidden() throws JSONException {
        // when
        JSONObject home = hide("Trending");

        // then
        Assertions.assertThat(codes(home)).containsExactly("AD", "Football", "Kids");
        Assertions.assertThat(home.getString("defaultSubTabCode")).isEqualTo("Football");
    }

    @Test
    public void keepsTrendingWhenEveryCategoryIsHidden() throws JSONException {
        Assertions.assertThat(codes(hide("AD", "Football", "Trending", "Kids"))).containsExactly("Trending");
    }

    @Test
    public void keepsACategoryAddedLater() throws JSONException {
        // given
        String later = TABS.replace("\"Kids\",\"tabId\"", "\"Cricket\",\"tabId\"");

        // when
        String rewritten = HomeTabs.recordAndHide(later, this.catalog, setOf("Kids", "Football"),
                Collections.emptySet());

        // then
        Assertions.assertThat(codes(HomeTabs.homeTab(new JSONObject(rewritten).getJSONObject("data"))))
            .containsExactly("AD", "Trending", "Cricket");
    }

    @Test
    public void keepsAResponseThatIsNotJson() {
        // when
        String rewritten = HomeTabs.recordAndHide(PrivateLogs.UNTERMINATED_JSON, this.catalog, setOf("Kids"),
                Collections.emptySet());

        // then
        Assertions.assertThat(rewritten).isEqualTo(PrivateLogs.UNTERMINATED_JSON);
        PrivateLogs.assertWarnedWithoutContents("home tabs not read, showing every tab");
    }

    private JSONObject hide(String... codes) throws JSONException {
        String rewritten = HomeTabs.recordAndHide(TABS, this.catalog, setOf(codes), Collections.emptySet());
        return HomeTabs.homeTab(new JSONObject(rewritten).getJSONObject("data"));
    }

    private static List<String> codes(JSONObject home) throws JSONException {
        JSONArray subTabs = home.getJSONArray("subTabs");
        String[] codes = new String[subTabs.length()];
        for (int i = 0; i < codes.length; i++) {
            codes[i] = subTabs.getJSONObject(i).getString("tabCode");
        }
        return Arrays.asList(codes);
    }

    private static Set<String> setOf(String... codes) {
        return new HashSet<>(Arrays.asList(codes));
    }

}
