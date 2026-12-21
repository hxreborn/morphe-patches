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
import java.util.Set;

import hx.testing.PrivateLogs;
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
public final class HomeTabsTest {

    private static final String TABS = "{\"data\":{\"bottomTabs\":[{\"subTabs\":[{\"tabCode\":\"home\"},"
            + "{\"tabCode\":\"live\"},{\"tabCode\":\"shorts\"}]},{\"name\":\"no sub tabs\"}]}}";

    @Test
    public void removesTheHiddenSubTabs() throws JSONException {
        // when
        String rewritten = HomeTabs.withoutTabs(TABS, new HashSet<>(Arrays.asList("live", "shorts")));

        // then
        JSONArray subTabs = new JSONObject(rewritten).getJSONObject("data")
            .getJSONArray("bottomTabs")
            .getJSONObject(0)
            .getJSONArray("subTabs");
        Assertions.assertThat(subTabs.length()).isEqualTo(1);
        Assertions.assertThat(subTabs.getJSONObject(0).getString("tabCode")).isEqualTo("home");
    }

    @Test
    public void keepsMidnightHiddenWhileItsSwitchIsOn() {
        // when
        Set<String> hidden = HomeTabs.withoutSwitchedOff(new HashSet<>(Arrays.asList("Midnight", "live")), true);

        // then
        Assertions.assertThat(hidden).containsExactlyInAnyOrder("Midnight", "live");
    }

    @Test
    public void showsOnlyMidnightWhenItsSwitchIsOff() {
        // when
        Set<String> hidden = HomeTabs.withoutSwitchedOff(new HashSet<>(Arrays.asList("Midnight", "live")), false);

        // then
        Assertions.assertThat(hidden).containsExactly("live");
    }

    @Test
    public void keepsTheResponseWhenNoTabMatches() {
        // when
        String rewritten = HomeTabs.withoutTabs(TABS, new HashSet<>(Collections.singletonList("missing")));

        // then
        Assertions.assertThat(rewritten).isSameAs(TABS);
    }

    @Test
    public void keepsAResponseWithoutBottomTabs() {
        // given
        String body = "{\"data\":{}}";

        // when
        String rewritten = HomeTabs.withoutTabs(body, new HashSet<>(Collections.singletonList("live")));

        // then
        Assertions.assertThat(rewritten).isSameAs(body);
    }

    @Test
    public void keepsAResponseThatIsNotJson() {
        // when
        String rewritten = HomeTabs.withoutTabs(PrivateLogs.UNTERMINATED_JSON,
                new HashSet<>(Collections.singletonList("live")));

        // then
        Assertions.assertThat(rewritten).isEqualTo(PrivateLogs.UNTERMINATED_JSON);
        PrivateLogs.assertWarnedWithoutContents("app tabs not rewritten");
    }

}
