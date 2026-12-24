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
package hx.debuginfo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.regex.Pattern;

import android.app.Activity;
import android.content.ClipboardManager;
import android.content.Intent;
import hx.testing.PrivateLogs;
import org.assertj.core.api.Assertions;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class DebugReportTest {

    private static final String TITLE = "784222266707137040/0/0";

    private static final String SOURCES = "resource list 784222266707137040 links: 0/0 480p app, 0/0 1080p website, "
            + "added, 0/0 2160p legacy list";

    private static final String STREAM_LOG = String.join("\n", SOURCES,
            "play-info " + TITLE + ": app API host api6.example.com",
            "play-info " + TITLE + ": direct files at 480,1080p on a.example.com, b.example.com",
            "website files " + TITLE + ": 5 on movie-box.example, files on bcdnxw.example.com",
            "website CDN " + TITLE + " web1080-id6061706999673285936.mp4 on bcdnxw.example.com",
            "DASH file " + TITLE + "@720: 1048576 bytes from dash.example.com, ready in 300 ms, 16 x 48 KiB reads",
            "CDN file web1080.mp4: 2097152 bytes in 400 ms", "CDN read attempt 1 of 3 failed",
            "CDN read attempt 2 of 3 failed", "loopback port 47291 is taken, using a free port",
            "DASH interceptor installed");

    private static final String DEVICE_LOG = String.join("\n", "alternative play-info is on sbcdn5.hakunaymatata.com",
            "play-info from api4sg.aoneroom.com not used, 2289 ms",
            "play-info from api6.aoneroom.com: unpaced CDN instead of Edge-Cache, 900 ms",
            "user upload 784222266707137040: filled 0 of 2 items without a link",
            "legacy resource list 784222266707137040: filled 1 of 2 items without a link",
            "resource list 784222266707137040: routed 2 of 4 items",
            "play-info: no unpaced CDN from [api6.aoneroom.com, api4sg.aoneroom.com] within 5000 ms, "
                    + "staying on Edge-Cache",
            "/wefeed-mobile-bff/subject-api/resource: 2 of 4 rows have no link with every profile "
                    + "[address withheld, viewer address in IN]");

    private static final String REFUSED_WEBSITE_LOG = String.join("\n",
            "website play " + TITLE + ": HTTP 403 PLAY_V2_REQUIRED, referer host movie-box.co",
            "website files " + TITLE + " not read",
            "java.io.IOException: HTTP 403 PLAY_V2_REQUIRED for /wefeed-h5api-bff/subject/play",
            "resource list 784222266707137040 links: 0/0 360p app, 0/0 480p app, 0/0 1080p none, 0/0 2160p none",
            "play-info " + TITLE + ": no direct file above 480p", "website page of 784222266707137040 not read",
            "legacy resource list of 784222266707137040 not read, response not parsed",
            "user uploads of 784222266707137040 not read",
            "resource list 784222266707137040: direct file size not read",
            "resource list 784222266707137040/0/0 at 1080p not read");

    private static final String PREVIEW_LOG = String.join("\n",
            "/wefeed-mobile-bff/subject-api/play-info/v2 answered without a full-length stream, "
                    + "no answer with viewer address in NL on api6.example.com",
            "play-info " + TITLE + ": 900 s preview, looking for a longer direct file",
            "play-info " + TITLE + ": no direct file",
            "play-info " + TITLE + ": TV files at 360,480p on tv.example.com",
            "TV CDN " + TITLE + " tv480.mp4 on tv.example.com");

    private static final String PRIVATE_LOG = String.join("\n", "java.io.IOException: " + PrivateLogs.UNTERMINATED_JSON,
            "origin https://cdn.example.com/file?sign=secret",
            "website CDN " + TITLE + " web1080.mp4 on cdn.example.com?token=secret", "Authorization: Bearer secret",
            "Cookie: secret", "client_id=secret", "play-info " + TITLE + ": direct files at 480p on 203.0.113.9",
            "play-info " + TITLE + ": DASH on 2001:db8::1",
            "/wefeed-mobile-bff/subject-api/resource: 2 of 4 rows have no link with every profile [203.0.113.9]",
            "play-info from 198.51.100.7 not used, 10 ms",
            "website play " + TITLE + ": HTTP 403 PLAY_V2_REQUIRED, referer host 203.0.113.9");

    private static final Pattern IP_LITERAL = Pattern
        .compile("\\b\\d{1,3}(?:\\.\\d{1,3}){3}\\b|[0-9a-f]{1,4}::[0-9a-f]");

    @Test
    public void groupsTheSourceAndServerOfEachStreamByTitle() throws IOException, JSONException {
        // when
        JSONObject report = summarize(STREAM_LOG);

        // then
        JSONObject title = report.getJSONObject("titles").getJSONObject(TITLE);
        Assertions.assertThat(title.getJSONArray("links").getJSONObject(1).toString())
            .isEqualTo("{\"height\":1080,\"source\":\"website\",\"addedByPatch\":true}");
        Assertions.assertThat(title.getJSONArray("links").getJSONObject(2).getString("source"))
            .isEqualTo("legacy list");
        Assertions.assertThat(title.getString("apiHost")).isEqualTo("api6.example.com");
        Assertions.assertThat(title.getJSONObject("directFiles").toString())
            .isEqualTo("{\"heights\":[480,1080],\"hosts\":[\"a.example.com\",\"b.example.com\"]}");
        Assertions.assertThat(title.getJSONObject("website").getJSONArray("fileHosts").getString(0))
            .isEqualTo("bcdnxw.example.com");
        Assertions.assertThat(title.getJSONArray("websiteCdn").toString())
            .isEqualTo("[{\"height\":1080,\"host\":\"bcdnxw.example.com\"}]");
        Assertions.assertThat(title.getJSONArray("dashFiles").getJSONObject(0).getString("host"))
            .isEqualTo("dash.example.com");
        Assertions.assertThat(report.getJSONObject("websiteFileReads").getJSONObject("1080").toString())
            .isEqualTo("{\"count\":1,\"bytes\":2097152,\"ms\":400}");
        Assertions.assertThat(report.getJSONObject("failures").getInt("CDN read attempt failed")).isEqualTo(2);
        Assertions.assertThat(report.getJSONObject("failures").has("loopback port 47291 is taken, using a free port"))
            .isTrue();
        Assertions.assertThat(report.getJSONArray("hooks").getString(0)).isEqualTo("DASH interceptor installed");
        Assertions.assertThat(report.getString("log")).isEqualTo("read");
    }

    @Test
    public void recordsHowAPreviewWasReplaced() throws IOException, JSONException {
        // when
        JSONObject report = summarize(PREVIEW_LOG);

        // then
        JSONObject title = report.getJSONObject("titles").getJSONObject(TITLE);
        Assertions.assertThat(title.getJSONObject("TVFiles").toString())
            .isEqualTo("{\"heights\":[360,480],\"hosts\":[\"tv.example.com\"]}");
        Assertions.assertThat(title.getJSONArray("TVCdn").toString())
            .isEqualTo("[{\"height\":480,\"host\":\"tv.example.com\"}]");
        Assertions.assertThat(title.getJSONArray("notes").toString())
            .isEqualTo("[\"900 s preview, looking for a longer direct file\",\"no direct file\"]");
        Assertions
            .assertThat(report.getJSONObject("playInfo").getJSONObject("cdn").getString("answerWithoutFullLength"))
            .isEqualTo("no answer with viewer address in NL on api6.example.com");
    }

    @Test
    public void recordsTheResultOfEachRouteWhenNoneHasTheFullLength() throws IOException, JSONException {
        // when
        JSONObject report = summarize(
                "play-info " + TITLE + ": no full length, app answer 900 s, direct none, website failed, TV no answer");

        // then
        Assertions.assertThat(report.getJSONObject("titles").getJSONObject(TITLE).getJSONArray("notes").getString(0))
            .isEqualTo("no full length, app answer 900 s, direct none, website failed, TV no answer");
    }

    @Test
    public void recordsThatNoViewerAddressReplacedThePreview() throws IOException, JSONException {
        // when
        JSONObject report = summarize(
                PREVIEW_LOG + "\n/wefeed-mobile-bff/subject-api/play-info/v2 answered without a full-length stream, "
                        + "no full length within 5000 ms");

        // then
        Assertions
            .assertThat(report.getJSONObject("playInfo").getJSONObject("cdn").getString("answerWithoutFullLength"))
            .isEqualTo("no full length within 5000 ms");
    }

    @Test
    public void recordsHowThePlayInfoAndResourceListWereChosen() throws IOException, JSONException {
        // when
        JSONObject report = summarize(DEVICE_LOG);

        // then
        JSONObject playInfo = report.getJSONObject("playInfo");
        Assertions.assertThat(playInfo.getJSONObject("cdn").toString())
            .isEqualTo("{\"choice\":\"Edge-Cache\",\"reason\":\"no unpaced CDN in 5000 ms\"}");
        Assertions.assertThat(playInfo.getJSONObject("apiHosts").getJSONObject("api4sg.aoneroom.com").toString())
            .isEqualTo("{\"usedForCdn\":false,\"ms\":2289}");
        Assertions.assertThat(playInfo.getJSONArray("alternativeHosts").getString(0))
            .isEqualTo("sbcdn5.hakunaymatata.com");
        Assertions.assertThat(report.getJSONObject("resourceLists").getJSONObject("784222266707137040").toString())
            .isEqualTo("{\"userUploadFilled\":\"0 of 2\",\"legacyListFilled\":\"1 of 2\",\"routed\":2,\"items\":4}");
        Assertions
            .assertThat(report.getJSONObject("linksWithheldEverywhere")
                .getJSONObject("/wefeed-mobile-bff/subject-api/resource")
                .toString())
            .isEqualTo("{\"rowsWithoutLink\":2,\"rows\":4,"
                    + "\"profiles\":[\"address withheld\",\"viewer address in IN\"]}");
    }

    @Test
    public void explainsEachMissingQualityWithTheWebsiteAnswer() throws IOException, JSONException {
        // when
        JSONObject report = summarize(REFUSED_WEBSITE_LOG);

        // then
        JSONObject title = report.getJSONObject("titles").getJSONObject(TITLE);
        JSONObject missing = title.getJSONArray("links").getJSONObject(2);
        Assertions.assertThat(missing.toString())
            .isEqualTo("{\"height\":1080,\"source\":\"none\",\"addedByPatch\":false,\"websitePlay\":"
                    + "{\"status\":403,\"reason\":\"PLAY_V2_REQUIRED\",\"refererHost\":\"movie-box.co\"}}");
        Assertions.assertThat(title.getJSONArray("links").getJSONObject(0).has("websitePlay")).isFalse();
        Assertions.assertThat(title.has("websitePlay")).isFalse();
        Assertions
            .assertThat(
                    report.getJSONObject("resourceLists").getJSONObject("784222266707137040").getString("websitePage"))
            .isEqualTo("not read");
    }

    @Test
    public void keepsTheWebsiteAnswerOfATitleWithoutDownloadRows() throws IOException, JSONException {
        // when
        JSONObject report = summarize("website play " + TITLE + ": HTTP 200, code 0, 0 streams, referer host "
                + "moviebox01.com\nwebsite play 784222266707137040/1/1: no answer (SocketTimeoutException), "
                + "referer host moviebox01.com");

        // then
        Assertions
            .assertThat(report.getJSONObject("titles").getJSONObject(TITLE).getJSONObject("websitePlay").toString())
            .isEqualTo("{\"status\":200,\"code\":0,\"streams\":0,\"refererHost\":\"moviebox01.com\"}");
        Assertions
            .assertThat(report.getJSONObject("titles")
                .getJSONObject("784222266707137040/1/1")
                .getJSONObject("websitePlay")
                .getString("failure"))
            .isEqualTo("SocketTimeoutException");
    }

    @Test
    public void keepsTheLinksOfALongSeriesResourceList() throws IOException, JSONException {
        // given
        StringBuilder line = new StringBuilder("resource list 56988683026712168 links: ");
        for (int episode = 1; episode <= 60; episode++) {
            line.append((episode == 1) ? "" : ", ").append("1/").append(episode).append(" 480p legacy list");
        }

        // when
        JSONObject report = summarize(line.toString());

        // then
        Assertions
            .assertThat(report.getJSONObject("titles")
                .getJSONObject("56988683026712168/1/60")
                .getJSONArray("links")
                .getJSONObject(0)
                .getString("source"))
            .isEqualTo("legacy list");
    }

    @Test
    public void leavesOutSecretsAndIpAddresses() throws IOException, JSONException {
        // when
        String report = summarize(PRIVATE_LOG).toString();

        // then
        Assertions.assertThat(report)
            .doesNotContain("secret", "sign=", "token", "Bearer", PrivateLogs.UNTERMINATED_JSON);
        Assertions.assertThat(IP_LITERAL.matcher(report).find()).isFalse();
    }

    @Test
    public void writesTitleKeysWithPlainSlashes() throws IOException, JSONException {
        // when
        String report = DebugReport.format(summarize(STREAM_LOG));

        // then
        Assertions.assertThat(report).contains("\"" + TITLE + "\": {").doesNotContain("\\/");
        Assertions.assertThat(new JSONObject(report).getJSONObject("titles").has(TITLE)).isTrue();
    }

    @Test
    public void saysWhenThereAreNoLogsToShare() throws IOException, JSONException {
        // when
        JSONObject report = summarize("--------- beginning of main");

        // then
        Assertions.assertThat(report.getString("log")).isEqualTo("empty");
        Assertions.assertThat(report.getJSONObject("titles").length()).isZero();
    }

    @Test
    public void copiesAndSharesTheSameReport() {
        // given
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        // when
        DebugReport.share(activity, DebugReport.MARKER);

        // then
        ClipboardManager clipboard = activity.getSystemService(ClipboardManager.class);
        Assertions.assertThat(clipboard.getPrimaryClip().getItemAt(0).getText().toString())
            .isEqualTo(DebugReport.MARKER);
        Intent chooser = Shadows.shadowOf(activity).getNextStartedActivity();
        Assertions.assertThat(chooser.getAction()).isEqualTo(Intent.ACTION_CHOOSER);
        Intent send = chooser.getParcelableExtra(Intent.EXTRA_INTENT);
        Assertions.assertThat(send.getType()).isEqualTo("text/plain");
        Assertions.assertThat(send.getStringExtra(Intent.EXTRA_TEXT)).isEqualTo(DebugReport.MARKER);
    }

    private static JSONObject summarize(String log) throws IOException, JSONException {
        JSONObject report = new JSONObject();
        DebugReport.summarize(new BufferedReader(new StringReader(log)), report);
        return report;
    }

}
