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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import hx.dash.CdnFile;
import hx.dash.DashFile;
import hx.loopback.DashServer;
import hx.okhttp.ApiClient;
import hx.testing.LocalCdn;
import hx.testing.PlayInfoFixtures;
import hx.testing.PrivateLogs;
import okhttp3.OkHttpClient;
import org.assertj.core.api.Assertions;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class MovieBoxSourceTest {

    private static final String PLAY_INFO = "/" + Endpoints.PLAY_INFO;

    private static final String POSITION = "/" + Endpoints.RESOURCE_POSITION;

    private static final String UPGRADE_NOTICE = "/macdn." + Endpoints.UPGRADE_NOTICE_PATH + "notice.mp4";

    private static final String PREVIEW = "https://cdn.example/preview/1/v1/2/";

    private static final int ORIGIN_SIZE = 2048;

    private static final String SIGNATURE = "private-signature-marker";

    private static final String WEBSITE_FILE = "/web1080.mp4";

    private static final int WEBSITE_FILE_SIZE = 2_500_000;

    private static final long FIRST_READ_BYTES = 48 * 1024;

    private static final long WEBSITE_READ_BYTES = 1024 * 1024;

    private LocalCdn server;

    private MovieBoxSource source;

    @Before
    public void startServerWithoutSignedStreams() throws IOException {
        this.server = new LocalCdn(null);
        this.server.put(PLAY_INFO, "{\"data\":{\"streams\":[]}}".getBytes(StandardCharsets.UTF_8));
        this.server.put(POSITION, "{\"data\":{\"list\":[]}}".getBytes(StandardCharsets.UTF_8));
        this.server.put("/origin.mp4", new byte[ORIGIN_SIZE]);
        this.server.put(UPGRADE_NOTICE, new byte[ORIGIN_SIZE]);
        this.server.put(WEBSITE_FILE, new byte[WEBSITE_FILE_SIZE]);
        ApiClient api = new ApiClient(getClass().getClassLoader(), new OkHttpClient(), this.server.url("/"));
        this.source = new MovieBoxSource(api, (path, accepted) -> null);
    }

    @After
    public void stopServer() {
        this.server.close();
    }

    @Test
    public void redirectsToTheOriginWithoutASignedResourceWhenItsSizeMatches() throws IOException {
        // when
        DashFile file = this.source.open("77", 1, 2, 720, this.server.url("/origin.mp4"), ORIGIN_SIZE, "r1", false);

        // then
        Assertions.assertThat(file).isNull();
    }

    @Test
    public void logsTheOriginWithoutItsUrlSignature() throws IOException {
        // when
        this.source.open("77", 1, 2, 720, this.server.url("/origin.mp4?sign=" + SIGNATURE), ORIGIN_SIZE, "r1", false);

        // then
        Assertions.assertThat(ShadowLog.getLogs())
            .anyMatch((entry) -> entry.msg.equals("origin 127.0.0.1/origin.mp4: " + ORIGIN_SIZE + " bytes"));
        PrivateLogs.assertLogOmits(SIGNATURE);
    }

    @Test
    public void refusesToRedirectToTheUpgradeNoticeEvenWhenItsSizeMatches() {
        // when
        Throwable failure = Assertions.catchThrowable(
                () -> this.source.open("77", 1, 2, 1080, this.server.url(UPGRADE_NOTICE), ORIGIN_SIZE, "r1", false));

        // then
        Assertions.assertThat(failure).isInstanceOf(DashServer.UnavailableException.class);
    }

    @Test
    public void refusesWithoutASignedResourceWhenTheOriginSizeDiffers() {
        // when
        Throwable failure = Assertions.catchThrowable(
                () -> this.source.open("77", 1, 2, 720, this.server.url("/origin.mp4"), ORIGIN_SIZE + 1, "r1", false));

        // then
        Assertions.assertThat(failure).isInstanceOf(DashServer.UnavailableException.class);
    }

    @Test
    public void redirectsToTheOriginInsteadOfServingAPreview() throws IOException {
        // given
        servePreviewPlayInfo();

        // when
        DashFile file = this.source.open("77", 1, 2, 480, this.server.url("/origin.mp4"), ORIGIN_SIZE + 1, "r1", true);

        // then
        Assertions.assertThat(file).isNull();
    }

    @Test
    public void refusesToServeAPreviewWithoutAnOrigin() {
        // given
        servePreviewPlayInfo();

        // when
        Throwable failure = Assertions
            .catchThrowable(() -> this.source.open("77", 1, 2, 1080, null, ORIGIN_SIZE, "r1", true));

        // then
        Assertions.assertThat(failure).isInstanceOf(DashServer.UnavailableException.class);
    }

    @Test
    public void readsAWebsiteFileInMebibyteChunks() throws IOException {
        // given
        serveWebsiteFile();

        // when
        CdnFile file = this.source.openCdnFile("77", 0, 0, "web1080.mp4", 0, false);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        file.write(out, file.length - 1);

        // then
        Assertions.assertThat(out.size()).isEqualTo(WEBSITE_FILE_SIZE);
        Assertions.assertThat(this.server.rangesOn(WEBSITE_FILE))
            .startsWith("0-" + (FIRST_READ_BYTES - 1))
            .contains(WEBSITE_READ_BYTES + "-" + (2 * WEBSITE_READ_BYTES - 1))
            .hasSize(4);
    }

    @Test
    public void aPlayerThatReconnectsReadsEachPartOnce() throws IOException {
        // given
        serveWebsiteFile();
        long reopenedAt = WEBSITE_READ_BYTES + FIRST_READ_BYTES;

        // when
        ByteArrayOutputStream dropped = new ByteArrayOutputStream();
        this.source.openCdnFile("77", 0, 0, "web1080.mp4", 0, false).write(dropped, WEBSITE_FILE_SIZE - 1);
        ByteArrayOutputStream reopened = new ByteArrayOutputStream();
        this.source.openCdnFile("77", 0, 0, "web1080.mp4", reopenedAt, false).write(reopened, WEBSITE_FILE_SIZE - 1);

        // then
        Assertions.assertThat(dropped.size()).isEqualTo(WEBSITE_FILE_SIZE);
        Assertions.assertThat(reopened.size()).isEqualTo(WEBSITE_FILE_SIZE - reopenedAt);
        Assertions.assertThat(this.server.rangesOn(WEBSITE_FILE))
            .filteredOn((range) -> !range.endsWith("-" + (FIRST_READ_BYTES - 1)) && !range.startsWith(reopenedAt + "-"))
            .hasSize(3)
            .doesNotHaveDuplicates();
    }

    @Test
    public void readsATvFileFromTheTvServer() throws IOException {
        // given
        this.server.put("/tv.mp4", new byte[WEBSITE_FILE_SIZE]);
        this.server.put("/" + Endpoints.TV_PLAY_INFO, ("{\"data\":{\"resources\":[{\"resolution\":\"480p\",\"url\":\""
                + this.server.url("/tv.mp4") + "\",\"duration\":6617}]}}")
            .getBytes(StandardCharsets.UTF_8));

        // when
        CdnFile file = this.source.openCdnFile("77", 0, 0, "tv480.mp4", 0, false);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        file.write(out, file.length - 1);

        // then
        Assertions.assertThat(out.size()).isEqualTo(WEBSITE_FILE_SIZE);
    }

    @Test
    public void refusesAnMp4OutsideTheWebsiteFilesBesideTheSignedManifest() {
        // when
        Throwable failure = Assertions.catchThrowable(() -> this.source.openCdnFile("77", 1, 2, "movie.mp4", 0, false));

        // then
        Assertions.assertThat(failure)
            .isInstanceOf(IOException.class)
            .hasMessageContaining("no website or TV file movie.mp4");
    }

    private void servePreviewPlayInfo() {
        this.server.put(PLAY_INFO,
                PlayInfoFixtures.playInfo(PlayInfoFixtures.edgeCacheCookie(PREVIEW)).getBytes(StandardCharsets.UTF_8));
    }

    private void serveWebsiteFile() {
        this.server.put("/" + Endpoints.SUBJECT,
                ("{\"data\":{\"detailUrl\":\"" + this.server.url("/detail/moana") + "\"}}")
                    .getBytes(StandardCharsets.UTF_8));
        this.server.put("/" + Endpoints.WEBSITE_PLAY, ("{\"data\":{\"streams\":[{\"url\":\""
                + this.server.url(WEBSITE_FILE) + "\",\"resolutions\":\"1080\"}]}}")
            .getBytes(StandardCharsets.UTF_8));
    }

}
