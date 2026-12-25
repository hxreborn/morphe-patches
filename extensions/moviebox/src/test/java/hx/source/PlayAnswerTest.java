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

import org.assertj.core.api.Assertions;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class PlayAnswerTest {

    private static final String THREE_LISTED_HEIGHTS = "{\"data\":{\"streams\":[{\"url\":"
            + "\"https://cdn.example.com/dash/77/index.mpd\",\"resolutions\":\"1080,720,480\",\"duration\":6261}]}}";

    @Test
    public void listsTheHeightsUpToTheTallestPlayableOne() throws JSONException {
        // when
        String playInfo = limitedTo(THREE_LISTED_HEIGHTS, 720).playInfoWithPlayableHeights();

        // then
        Assertions.assertThat(new JSONObject(playInfo).getJSONObject("data").getString("displayResolutions"))
            .isEqualTo("720,480");
    }

    @Test
    public void listsThePlayableHeightsOfEveryStream() throws JSONException {
        // given
        String playInfo = "{\"data\":{\"streams\":[{\"resolutions\":\"1080,480\"},{\"resolutions\":\"360\"}]}}";

        // when
        String limited = limitedTo(playInfo, 480).playInfoWithPlayableHeights();

        // then
        JSONObject data = new JSONObject(limited).getJSONObject("data");
        Assertions.assertThat(data.getString("displayResolutions")).isEqualTo("480,360");
        Assertions.assertThat(data.getJSONArray("streams").getJSONObject(0).getString("resolutions")).isEqualTo("480");
        Assertions.assertThat(data.getJSONArray("streams").getJSONObject(1).getString("resolutions")).isEqualTo("360");
    }

    @Test
    public void keepsTheListedHeightsOfAStreamWithoutALimit() {
        // when
        String playInfo = PlayAnswer.unlimited(THREE_LISTED_HEIGHTS, "77", 0, 0).playInfoWithPlayableHeights();

        // then
        Assertions.assertThat(playInfo).isEqualTo(THREE_LISTED_HEIGHTS);
    }

    private static PlayAnswer limitedTo(String playInfo, int height) {
        return new PlayAnswer(playInfo, "77", 0, 0, 0, height, false);
    }

}
