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
package hx.downloads;

import java.nio.charset.StandardCharsets;

import android.net.Uri;
import org.assertj.core.api.Assertions;
import org.json.JSONException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class TvVideoTest {

    private static final String FILM = "https://tv.example/wefeed-tv-bff/subject/play-info/v2?subjectId=77&se=0&ep=0";

    private static final String EPISODE = "https://tv.example/wefeed-tv-bff/subject/play-info/v2?subjectId=78&se=1&ep=2";

    private static final String SIGNED_480P = "{\"data\":{\"resources\":[],\"streams\":[{\"format\":\"DASH\","
            + "\"resolutions\":\"480\",\"signCookie\":\"Edge-Cache-Cookie=urlprefix="
            + "aHR0cHM6Ly9jZG4uZXhhbXBsZS9maWxtLw==:sign=1\"}]}}";

    private static final String FILES = "{\"data\":{\"streams\":[],\"resources\":["
            + "{\"resolution\":\"2160p\",\"url\":\"https://cdn.example/4k.mp4\"},"
            + "{\"resolution\":\"360p\",\"url\":\"https://cdn.example/360.mp4\"},"
            + "{\"resolution\":\"720p\",\"url\":\"\"}]}}";

    private static final String HLS = "{\"data\":{\"streams\":[{\"format\":\"HLS\",\"resolutions\":\"1080\"}]}}";

    @Test
    public void filesAreListedFromLowestToTallest() throws JSONException {
        TvVideo video = video(FILM, FILES);

        Assertions.assertThat(video.qualities).containsExactly("360P", "4K");
        Assertions.assertThat(video.url(0)).isEqualTo("https://cdn.example/360.mp4");
        Assertions.assertThat(video.url(1)).isEqualTo("https://cdn.example/4k.mp4");
    }

    @Test
    public void signedStreamIsDownloadedAsOneFile() throws JSONException {
        TvVideo video = video(EPISODE, SIGNED_480P);

        Assertions.assertThat(video.qualities).containsExactly("480P");
        Assertions.assertThat(video.url(0)).contains("127.0.0.1").contains("/dash/78/1/2/480.mp4");
    }

    @Test
    public void hlsStreamIsNotOffered() throws JSONException {
        Assertions.assertThat(video(FILM, HLS).qualities).isEmpty();
    }

    @Test
    public void fileNameCarriesEpisodeAndQuality() throws JSONException {
        Assertions.assertThat(video(EPISODE, FILES).fileName("What/If? #1", 0)).isEqualTo("WhatIf 1 S01E02 360P.mp4");
        Assertions.assertThat(video(FILM, FILES).fileName("Piper", 1)).isEqualTo("Piper 4K.mp4");
    }

    private static TvVideo video(String url, String playInfo) throws JSONException {
        return TvVideo.fromPlayInfo(Uri.parse(url), playInfo.getBytes(StandardCharsets.UTF_8));
    }

}
