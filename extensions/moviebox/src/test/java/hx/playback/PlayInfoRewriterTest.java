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
package hx.playback;

import hx.loopback.DashServer;
import hx.testing.PlayInfoFixtures;
import hx.testing.PrivateLogs;
import org.assertj.core.api.Assertions;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class PlayInfoRewriterTest {

    private static final String SIGNED_MANIFEST = "https://sacdn.example.com/abc/index.mpd";

    @Test
    public void pointsSignedStreamsAtTheManifest() throws JSONException {
        // given
        String body = "{\"data\":{\"streams\":[{\"url\":\"https://origin.example.com/f.mp4\",\"format\":\"MP4\","
                + "\"signCookie\":\"" + PlayInfoFixtures.cloudFrontCookie("https://sacdn.example.com/abc/*") + "\"}]}}";

        // when
        String rewritten = PlayInfoRewriter.rewrite(body, "77", 0, 0);

        // then
        JSONObject stream = new JSONObject(rewritten).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo(SIGNED_MANIFEST);
        Assertions.assertThat(stream.getString("format")).isEqualTo("DASH");
    }

    @Test
    public void pointsEdgeCacheStreamsAtTheLoopbackManifest() throws JSONException {
        // given
        String body = PlayInfoFixtures
            .playInfo(PlayInfoFixtures.edgeCacheCookie("https://sbcdn7.example.com/dash/77_1_2/"));

        // when
        String rewritten = PlayInfoRewriter.rewrite(body, "77", 1, 2);

        // then
        JSONObject stream = new JSONObject(rewritten).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo(DashServer.buildCdnUrl("77", 1, 2, "index.mpd"));
    }

    @Test
    public void pointsEdgeCacheStreamsAtTheCdnManifestWithoutAnEpisode() throws JSONException {
        // given
        String body = PlayInfoFixtures
            .playInfo(PlayInfoFixtures.edgeCacheCookie("https://sbcdn7.example.com/dash/77_1_2/"));

        // when
        String rewritten = PlayInfoRewriter.pointAtManifests(body);

        // then
        JSONObject stream = new JSONObject(rewritten).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url")).isEqualTo("https://sbcdn7.example.com/dash/77_1_2/index.mpd");
    }

    @Test
    public void leavesSignedHlsStreamsAlone() {
        // given
        String body = "{\"data\":{\"streams\":[{\"url\":\"https://sbcdn7.example.com/hls/77-0-0-360/local.m3u8\","
                + "\"format\":\"HLS\",\"resolutions\":\"360\",\"signCookie\":\""
                + PlayInfoFixtures.edgeCacheCookie("https://sbcdn7.example.com/hls/77-0-0-360/") + "\"}]}}";

        // when
        String rewritten = PlayInfoRewriter.rewrite(body, "77", 0, 0);

        // then
        Assertions.assertThat(rewritten).isSameAs(body);
    }

    @Test
    public void routesUnsignedStreamsThroughTheLoopbackAtTheirHighestResolution() throws JSONException {
        // given
        String body = "{\"data\":{\"streams\":[{\"url\":\"https://origin.example.com/f.mp4\",\"signCookie\":\"\","
                + "\"resolutions\":\"360,720, 1080\",\"size\":\"123\"}]}}";

        // when
        String rewritten = PlayInfoRewriter.rewrite(body, "77", 2, 5);

        // then
        JSONObject stream = new JSONObject(rewritten).getJSONObject("data").getJSONArray("streams").getJSONObject(0);
        Assertions.assertThat(stream.getString("url"))
            .isEqualTo(DashServer.buildUrl("77", 2, 5, 1080, "https://origin.example.com/f.mp4", 123, null));
    }

    @Test
    public void leavesUnsignedStreamsWithoutAnEpisodeAlone() {
        // given
        String body = "{\"data\":{\"streams\":[{\"url\":\"https://origin.example.com/f.mp4\",\"signCookie\":\"\","
                + "\"resolutions\":\"720\"}]}}";

        // when
        String rewritten = PlayInfoRewriter.rewrite(body, "77", -1, 0);

        // then
        Assertions.assertThat(rewritten).isSameAs(body);
    }

    @Test
    public void leavesUnsignedStreamsWithoutAResolutionAlone() {
        // given
        String body = "{\"data\":{\"streams\":[{\"url\":\"https://origin.example.com/f.mp4\",\"signCookie\":\"\","
                + "\"resolutions\":\"\"}]}}";

        // when
        String rewritten = PlayInfoRewriter.rewrite(body, "77", 0, 0);

        // then
        Assertions.assertThat(rewritten).isSameAs(body);
    }

    @Test
    public void leavesPlayInfoThatIsNotJsonAlone() {
        // when
        String rewritten = PlayInfoRewriter.rewrite(PrivateLogs.UNTERMINATED_JSON, "77", 0, 0);

        // then
        Assertions.assertThat(rewritten).isEqualTo(PrivateLogs.UNTERMINATED_JSON);
        PrivateLogs.assertWarnedWithoutContents("play-info not rewritten");
    }

}
