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
package hx.gateway;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.SocketTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import hx.source.EpisodeLengths;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.assertj.core.api.Assertions;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;
import org.robolectric.shadows.ShadowSystemClock;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class ClientAddressInterceptorTest {

    private static final String API = "https://api.example.com/wefeed-mobile-bff/subject-api/";

    private static final String RESOURCE_LIST = API + "resource/v2?subjectId=77&isVip=true";

    private static final String V1_RESOURCE_LIST = API + "resource?subjectId=77";

    private static final String RESOURCE_POSITION = API + "resource-position/v2?subjectId=77&resourceId=5";

    private static final String PLAY_INFO = API + "play-info/v2?subjectId=77";

    private static final String SEARCH = API + "search/v2";

    private static final String UPLOADS = "https://api.example.com/wefeed-mobile-bff/ugc/";

    private static final List<String> LINK_REQUESTS = Arrays.asList(RESOURCE_LIST, V1_RESOURCE_LIST, RESOURCE_POSITION,
            PLAY_INFO, API + "play-info?subjectId=77", UPLOADS + "video/first-by-subject?subjectId=77",
            UPLOADS + "video/download?ugcVideoId=5", UPLOADS + "collection/download-list?collectionId=9&page=1");

    private static final int SLOW_ANSWER_MS = 3000;

    private static final String APP_ADDRESS = "103.145.50.154";

    private static final String LINKED_ROWS = "{\"data\":{\"list\":[{\"resolution\":360,"
            + "\"resourceLink\":\"https://bcdn.example.com/360.mp4\"},{\"resolution\":1080,"
            + "\"resourceLink\":\"https://bcdn.example.com/1080.mp4\"}]}}";

    private static final String ROWS_WITHOUT_HD_LINKS = "{\"data\":{\"list\":[{\"resolution\":360,"
            + "\"resourceLink\":\"https://bcdn.example.com/360.mp4\"},{\"resolution\":720,\"resourceLink\":\"\"},"
            + "{\"resolution\":1080,\"resourceLink\":\"\"}]}}";

    private static final String HOME_FEED = "https://api.example.com/wefeed-mobile-bff/tab-operating-page?tabCode=Trending";

    private static final String AD_DISTRIBUTION = "https://ads.example.com/distribute/candidate";

    private static final String REGION_BLOCK = "{\"code\":403,\"reason\":\"FORBIDDEN\",\"message\":\""
            + ClientAddressInterceptor.REGION_BLOCK_MESSAGE + "\",\"metadata\":{}}";

    private static final String FEED = "{\"code\":0,\"message\":\"ok\",\"data\":{\"items\":[]}}";

    private static final String INDIAN_CARRIER_INFO = "{\"sp_code\":\"405840\",\"region\":\"IN\"}";

    private static final String DIRECT_FILE_CARRIER_INFO = "{\"sp_code\":\"21403\"}";

    private static final String UNREADABLE_CLIENT_INFO = "sp_code=405840";

    private static final String THROTTLED_PLAY_INFO = playInfo(1, "https://sacdn.example.com/dash/77/index.mpd", 6261);

    private static final String FREE_PLAY_INFO = playInfo(0, "https://sacdn.example.com/dash/77/index.mpd", 6261);

    private static final String NO_STREAMS = "{\"data\":{\"cdnThrottleLevel\":0,\"streams\":[]}}";

    private static final String EPISODE_PLAY_INFO = PLAY_INFO + "&se=0&ep=0";

    private static final String EPISODE_ROWS = "{\"data\":{\"list\":[{\"se\":0,\"ep\":0,\"resolution\":480,"
            + "\"resourceLink\":\"https://bcdn.example.com/480.mp4\",\"duration\":6261}]}}";

    private static final String AUTHORIZATION = "Authorization";

    private static final String ACCOUNT_TOKEN = "Bearer signed-in-account";

    private static final String PREVIEW = playInfo(0, "https://sbcdn5.example.com/preview/77/v1/1/index.mpd", 900);

    private static final String THROTTLED_PREVIEW = playInfo(1, "https://sbcdn5.example.com/preview/77/v1/1/index.mpd",
            900);

    private static final String FULL_LENGTH = playInfo(0, "https://sbcdn7.example.com/low/480p/77/v1/1/index.mpd",
            6618);

    private static final String THROTTLED_FULL_LENGTH = playInfo(1,
            "https://sbcdn7.example.com/low/480p/77/v1/1/index.mpd", 6618);

    private static final String EMPTY_POSITION = "{\"data\":{\"list\":[]}}";

    private static final String DUTCH_VIEWER_ADDRESS = "145\\.112\\.0\\.\\d+:443";

    private static final String NO_LINK_WARNING = "2 of 3 rows have no link with every profile";

    private final ClassLoader loader = getClass().getClassLoader();

    private final List<String> addressesSent = new ArrayList<>();

    private final List<String> clientInfosSent = new ArrayList<>();

    private final List<String> viewerAddressesSent = new ArrayList<>();

    private final List<String> urlsSent = new ArrayList<>();

    private long nowMillis = 1_000_000L;

    private String laboratoryCountry = "";

    private String appClientInfo;

    @Test
    public void withholdsTheClientAddressFromResourceListRequests() throws IOException {
        // when
        send(RESOURCE_LIST, true, answering(200, LINKED_ROWS));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void withholdsTheClientAddressFromTheV1ResourceList() throws IOException {
        // when
        send(V1_RESOURCE_LIST, true, answering(200, LINKED_ROWS));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void withholdsTheClientAddressFromResourcePositionRequests() throws IOException {
        // when
        send(RESOURCE_POSITION, true, answering(200, LINKED_ROWS));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void withholdsTheClientAddressFromPlayInfoRequests() throws IOException {
        // when
        send(PLAY_INFO, true, answering(200, FREE_PLAY_INFO));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void keepsTheClientAddressOnOtherRequests() throws IOException {
        // when
        send(HOME_FEED, true, answering(200, FEED));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(APP_ADDRESS);
    }

    @Test
    public void withholdsTheCarrierFromPlayInfoRequests() throws IOException, JSONException {
        // given
        this.appClientInfo = INDIAN_CARRIER_INFO;

        // when
        send(PLAY_INFO, true, answering(200, FREE_PLAY_INFO));

        // then
        JSONObject sent = new JSONObject(this.clientInfosSent.get(0));
        Assertions.assertThat(sent.getString(ClientAddressInterceptor.CARRIER_FIELD))
            .isEqualTo(ClientAddressInterceptor.WITHHELD_CARRIER);
        Assertions.assertThat(sent.getString("region")).isEqualTo("IN");
    }

    @Test
    public void withholdsTheCarrierFromResourceListRequests() throws IOException, JSONException {
        // given
        this.appClientInfo = INDIAN_CARRIER_INFO;

        // when
        send(RESOURCE_LIST, true, answering(200, LINKED_ROWS));

        // then
        Assertions
            .assertThat(new JSONObject(this.clientInfosSent.get(0)).getString(ClientAddressInterceptor.CARRIER_FIELD))
            .isEqualTo(ClientAddressInterceptor.WITHHELD_CARRIER);
    }

    @Test
    public void keepsTheCarrierOfResourcePositionRequests() throws IOException {
        // given
        this.appClientInfo = DIRECT_FILE_CARRIER_INFO;

        // when
        send(RESOURCE_POSITION, true, answering(200, LINKED_ROWS));

        // then
        Assertions.assertThat(this.clientInfosSent).containsExactly(DIRECT_FILE_CARRIER_INFO);
    }

    @Test
    public void keepsTheCarrierOnOtherRequests() throws IOException {
        // given
        this.appClientInfo = INDIAN_CARRIER_INFO;

        // when
        send(HOME_FEED, true, answering(200, FEED));

        // then
        Assertions.assertThat(this.clientInfosSent).containsExactly(INDIAN_CARRIER_INFO);
    }

    @Test
    public void keepsTheCarrierWithoutPremium() throws IOException {
        // given
        this.appClientInfo = INDIAN_CARRIER_INFO;

        // when
        send(PLAY_INFO, false, answering(200, FEED));

        // then
        Assertions.assertThat(this.clientInfosSent).containsExactly(INDIAN_CARRIER_INFO);
    }

    @Test
    public void sendsUnreadableClientInfoUnchanged() throws IOException {
        // given
        this.appClientInfo = UNREADABLE_CLIENT_INFO;

        // when
        send(PLAY_INFO, true, answering(200, FREE_PLAY_INFO));

        // then
        Assertions.assertThat(this.clientInfosSent).containsExactly(UNREADABLE_CLIENT_INFO);
        Assertions.assertThat(this.addressesSent).containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void withholdsTheCarrierFromARegionBlockedRequest() throws IOException, JSONException {
        // given
        this.appClientInfo = INDIAN_CARRIER_INFO;

        // when
        send(HOME_FEED, false, blockingTheAppAddress());

        // then
        Assertions.assertThat(this.clientInfosSent.get(0)).isEqualTo(INDIAN_CARRIER_INFO);
        Assertions
            .assertThat(new JSONObject(this.clientInfosSent.get(1)).getString(ClientAddressInterceptor.CARRIER_FIELD))
            .isEqualTo(ClientAddressInterceptor.WITHHELD_CARRIER);
    }

    @Test
    public void keepsTheClientAddressWithoutPremium() throws IOException {
        // when
        send(RESOURCE_LIST, false, answering(200, ROWS_WITHOUT_HD_LINKS));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(APP_ADDRESS);
    }

    @Test
    public void resendsTheAppRequestWhenTheWithheldAddressIsRefused() throws IOException {
        // when
        Response response = send(RESOURCE_LIST, true, refusingTheWithheldAddress());

        // then
        Assertions.assertThat(response.code()).isEqualTo(200);
        Assertions.assertThat(this.addressesSent)
            .containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS, APP_ADDRESS);
    }

    @Test
    public void failsWithoutResendingWhenTheWithheldRequestCannotConnect() {
        // given
        Interceptor unreachable = (chain) -> {
            throw new IOException("connection reset");
        };

        // when
        Throwable failure = Assertions.catchThrowable(() -> send(RESOURCE_LIST, true, unreachable));

        // then
        Assertions.assertThat(failure).isInstanceOf(IOException.class);
        Assertions.assertThat(this.addressesSent).containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void resendsARegionBlockedRequestWithTheAddressWithheld() throws IOException {
        // when
        Response response = send(HOME_FEED, false, blockingTheAppAddress());

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(FEED);
        Assertions.assertThat(this.addressesSent)
            .containsExactly(APP_ADDRESS, ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void withholdsTheAddressFromEveryFirstAttemptAfterARegionBlock() throws IOException {
        // given
        Interceptor interceptor = proxy(false);
        send(HOME_FEED, interceptor, blockingTheAppAddress());
        this.addressesSent.clear();

        // when
        send(PLAY_INFO, interceptor, blockingTheAppAddress());

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void resendsTheAppRequestOnceWhenTheWithheldAddressIsRefusedAfterARegionBlock() throws IOException {
        // given
        Interceptor interceptor = proxy(true);
        send(HOME_FEED, interceptor, blockingTheAppAddress());
        this.addressesSent.clear();

        // when
        Response response = send(RESOURCE_LIST, interceptor, refusingTheWithheldAddress());

        // then
        Assertions.assertThat(response.code()).isEqualTo(200);
        Assertions.assertThat(this.addressesSent)
            .containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS, APP_ADDRESS);
    }

    @Test
    public void resendsTheAppRequestOnceWhenTheWithheldAddressIsRefusedAfterAHomeFeedRegionBlock() throws IOException {
        // given
        Interceptor interceptor = proxy(false);
        send(HOME_FEED, interceptor, blockingTheAppAddress());
        this.addressesSent.clear();

        // when
        Response response = send(HOME_FEED, interceptor, refusingTheWithheldAddress());

        // then
        Assertions.assertThat(response.code()).isEqualTo(200);
        Assertions.assertThat(this.addressesSent)
            .containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS, APP_ADDRESS);
    }

    @Test
    public void sendsAPostOnceWhenItFailsAfterARegionBlock() throws IOException {
        // given
        Interceptor interceptor = proxy(false);
        send(HOME_FEED, interceptor, blockingTheAppAddress());
        this.addressesSent.clear();

        // when
        Response response = send(post(HOME_FEED), interceptor, answering(500, "{}"));

        // then
        Assertions.assertThat(response.code()).isEqualTo(500);
        Assertions.assertThat(this.addressesSent).containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void sendsAGetOnceWhenItFailsWithAServerErrorAfterARegionBlock() throws IOException {
        // given
        Interceptor interceptor = proxy(false);
        send(HOME_FEED, interceptor, blockingTheAppAddress());
        this.addressesSent.clear();

        // when
        Response response = send(HOME_FEED, interceptor, answering(500, "{}"));

        // then
        Assertions.assertThat(response.code()).isEqualTo(500);
        Assertions.assertThat(this.addressesSent).containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void sendsTheDeviceAddressOnceTheLaboratoryCountryIsRegionBlocked() throws IOException {
        // given
        Interceptor interceptor = proxy(false);
        this.laboratoryCountry = "us";
        send(HOME_FEED, interceptor, blocking(CountryAddresses.addressIn("US")));
        this.addressesSent.clear();
        this.viewerAddressesSent.clear();

        // when
        send(HOME_FEED, interceptor, blocking(CountryAddresses.addressIn("US")));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(APP_ADDRESS);
        Assertions.assertThat(this.viewerAddressesSent).containsOnlyNulls();
    }

    @Test
    public void withholdsTheAddressWhenTheDeviceAndTheLaboratoryCountryAreRegionBlocked() throws IOException {
        // given
        this.laboratoryCountry = "us";

        // when
        Response response = send(HOME_FEED, true, blockingTheAppAddress());

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(FEED);
        Assertions.assertThat(this.addressesSent)
            .containsExactly(CountryAddresses.addressIn("US"), APP_ADDRESS, ClientAddressInterceptor.WITHHELD_ADDRESS);
        Assertions.assertThat(this.viewerAddressesSent.get(2)).isNull();
    }

    @Test
    public void passesOnAForbiddenAnswerThatIsNoRegionBlock() throws IOException {
        // when
        Response response = send(HOME_FEED, false, answering(403, "{}"));

        // then
        Assertions.assertThat(response.code()).isEqualTo(403);
        Assertions.assertThat(this.addressesSent).containsExactly(APP_ADDRESS);
    }

    @Test
    public void sendsAnAddressInTheLaboratoryCountry() throws IOException {
        // given
        this.laboratoryCountry = "nl";

        // when
        send(HOME_FEED, true, answering(200, FEED));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(CountryAddresses.addressIn("NL"));
    }

    @Test
    public void sendsAViewerAddressInTheLaboratoryCountry() throws IOException {
        // given
        this.laboratoryCountry = "in";

        // when
        send(HOME_FEED, true, answering(200, FEED));
        send(post(SEARCH), proxy(false), answering(200, FEED));

        // then
        String indianAddress = CountryAddresses.addressIn("IN") + ":443";
        Assertions.assertThat(this.viewerAddressesSent).containsExactly(indianAddress, indianAddress);
    }

    @Test
    public void sendsCatalogRequestsWithACountryToAHostThatReadsTheViewerAddress() throws IOException {
        // given
        this.laboratoryCountry = "in";

        // when
        send(HOME_FEED, true, answering(200, FEED));
        send(HOME_FEED.replace("api.example.com", "api5.aoneroom.com"), true, answering(200, FEED));

        // then
        Assertions.assertThat(this.urlsSent)
            .containsExactly(HOME_FEED.replace("api.example.com", ClientAddressInterceptor.VIEWER_ADDRESS_HOST),
                    HOME_FEED.replace("api.example.com", "api5.aoneroom.com"));
    }

    @Test
    public void keepsTheCountryOnAnotherHostWhenOneCannotConnect() throws IOException {
        // given
        this.laboratoryCountry = "in";
        Interceptor interceptor = proxy(true);
        Interceptor network = unreachable(CloudFrontPlayInfoClient.API_HOSTS[0]);

        // when
        send(HOME_FEED, interceptor, network);
        send(post(SEARCH), interceptor, network);

        // then
        String indianAddress = CountryAddresses.addressIn("IN");
        Assertions.assertThat(this.addressesSent).containsExactly(indianAddress, indianAddress, indianAddress);
        Assertions.assertThat(this.urlsSent)
            .containsExactly(HOME_FEED.replace("api.example.com", CloudFrontPlayInfoClient.API_HOSTS[0]),
                    HOME_FEED.replace("api.example.com", CloudFrontPlayInfoClient.API_HOSTS[1]),
                    SEARCH.replace("api.example.com", CloudFrontPlayInfoClient.API_HOSTS[1]));
    }

    @Test
    public void startsWithTheHostThatAnsweredWhenTheAppUsesTheUnreachableOne() throws IOException {
        // given
        this.laboratoryCountry = "in";
        Interceptor interceptor = proxy(true);
        String silentHost = CloudFrontPlayInfoClient.API_HOSTS[0];
        String answeringHost = CloudFrontPlayInfoClient.API_HOSTS[1];
        String appUrl = HOME_FEED.replace("api.example.com", silentHost);
        send(appUrl, interceptor, unreachable(silentHost));
        this.urlsSent.clear();

        // when
        send(appUrl, interceptor, unreachable(silentHost));

        // then
        Assertions.assertThat(this.urlsSent).containsExactly(appUrl.replace(silentHost, answeringHost));
    }

    @Test
    public void resendsToTheAppHostWhenNoCountryHostConnects() throws IOException {
        // given
        this.laboratoryCountry = "in";

        // when
        Response response = send(HOME_FEED, true, unreachable(CloudFrontPlayInfoClient.API_HOSTS));

        // then
        Assertions.assertThat(response.code()).isEqualTo(200);
        Assertions.assertThat(this.urlsSent).last().isEqualTo(HOME_FEED);
        Assertions.assertThat(this.addressesSent).last().isEqualTo(APP_ADDRESS);
    }

    @Test
    public void resendsToTheAppHostWithinTheRetryBudgetWhenCountryHostsStaySilent() throws IOException {
        // given
        this.laboratoryCountry = "in";
        List<Integer> waitsMs = new ArrayList<>();
        Interceptor silent = (chain) -> {
            if (!Arrays.asList(CloudFrontPlayInfoClient.API_HOSTS).contains(chain.request().url().host())) {
                return response(chain.request(), 200, FEED);
            }
            waitsMs.add(chain.connectTimeoutMillis());
            this.nowMillis += chain.connectTimeoutMillis();
            throw new SocketTimeoutException("timeout");
        };
        long startMillis = this.nowMillis;

        // when
        Response response = send(HOME_FEED, true, silent);

        // then
        Assertions.assertThat(response.code()).isEqualTo(200);
        Assertions.assertThat(this.urlsSent).last().isEqualTo(HOME_FEED);
        Assertions.assertThat(this.nowMillis - startMillis - waitsMs.get(0))
            .isEqualTo(ClientAddressInterceptor.COUNTRY_HOST_RETRY_BUDGET_MS);
    }

    @Test
    public void triesNoOtherHostAndKeepsTheCountryAfterACanceledCall() throws IOException {
        // given
        this.laboratoryCountry = "in";
        Interceptor interceptor = proxy(true);
        Interceptor canceled = (chain) -> {
            chain.call().cancel();
            throw new IOException("Canceled");
        };

        // when
        Assertions.assertThatThrownBy(() -> send(HOME_FEED, interceptor, canceled)).isInstanceOf(IOException.class);
        send(HOME_FEED, interceptor, answering(200, FEED));

        // then
        String countryUrl = HOME_FEED.replace("api.example.com", CloudFrontPlayInfoClient.API_HOSTS[0]);
        Assertions.assertThat(this.urlsSent).containsExactly(countryUrl, HOME_FEED, countryUrl);
    }

    @Test
    public void sendsAPostToTheAppHostAfterAGetFoundEveryCountryHostUnreachable() throws IOException {
        // given
        this.laboratoryCountry = "in";
        Interceptor interceptor = proxy(true);
        Interceptor network = unreachable(CloudFrontPlayInfoClient.API_HOSTS);
        send(HOME_FEED, interceptor, network);
        this.urlsSent.clear();

        // when
        Response response = send(post(SEARCH), interceptor, network);

        // then
        Assertions.assertThat(response.code()).isEqualTo(200);
        Assertions.assertThat(this.urlsSent).containsExactly(SEARCH);
    }

    @Test
    public void sendsTheCountryAddressAgainAfterTheUnreachableHostPause() throws IOException {
        // given
        this.laboratoryCountry = "in";
        Interceptor interceptor = proxy(true);
        send(HOME_FEED, interceptor, unreachable(CloudFrontPlayInfoClient.API_HOSTS));
        this.addressesSent.clear();

        // when
        this.nowMillis += ClientAddressInterceptor.UNREACHABLE_HOST_PAUSE_MS;
        send(HOME_FEED, interceptor, answering(200, FEED));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(CountryAddresses.addressIn("IN"));
    }

    @Test
    public void keepsTheCountryAddressAfterARequestWhileOffline() throws IOException {
        // given
        this.laboratoryCountry = "in";
        Interceptor interceptor = proxy(true);
        Interceptor offline = (chain) -> {
            throw new IOException("network unreachable");
        };
        Assertions.assertThatThrownBy(() -> send(HOME_FEED, interceptor, offline)).isInstanceOf(IOException.class);
        this.addressesSent.clear();

        // when
        send(HOME_FEED, interceptor, answering(200, FEED));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(CountryAddresses.addressIn("IN"));
    }

    @Test
    public void sendsAPostOnceWhenTheCountryRequestCannotConnect() {
        // given
        this.laboratoryCountry = "in";

        // when
        Throwable failure = Assertions.catchThrowable(
                () -> send(post(SEARCH), proxy(true), unreachable(ClientAddressInterceptor.VIEWER_ADDRESS_HOST)));

        // then
        Assertions.assertThat(failure).isInstanceOf(IOException.class);
        Assertions.assertThat(this.addressesSent).hasSize(1);
    }

    @Test
    public void sendsTheSameLinkRequestsWithALaboratoryCountry() throws IOException {
        for (String url : LINK_REQUESTS) {
            for (boolean premiumUnlocked : new boolean[] { true, false }) {
                for (String body : new String[] { LINKED_ROWS, ROWS_WITHOUT_HD_LINKS, THROTTLED_PLAY_INFO }) {
                    // given
                    List<String> automatic = locationsSent(url, premiumUnlocked, body, "");

                    // when
                    List<String> withCountry = locationsSent(url, premiumUnlocked, body, "in");

                    // then
                    Assertions.assertThat(withCountry).as(url).isNotEmpty().isEqualTo(automatic);
                }
            }
        }
    }

    @Test
    public void keepsTheLearnedLinkProfileOutOfTheCatalog() throws IOException {
        // given
        Interceptor interceptor = proxy(true);
        this.laboratoryCountry = "in";
        send(RESOURCE_LIST, interceptor, withholdingLinksWithoutAViewerAddress(ROWS_WITHOUT_HD_LINKS));
        this.viewerAddressesSent.clear();

        // when
        send(HOME_FEED, interceptor, answering(200, FEED));
        send(RESOURCE_LIST, interceptor, answering(200, LINKED_ROWS));

        // then
        Assertions.assertThat(this.viewerAddressesSent.get(0)).isEqualTo(CountryAddresses.viewerAddressIn("IN"));
        Assertions.assertThat(this.viewerAddressesSent.get(1)).matches(DUTCH_VIEWER_ADDRESS);
    }

    @Test
    public void followsAChangedLaboratoryCountry() throws IOException {
        // given
        Interceptor interceptor = proxy(true);
        this.laboratoryCountry = "nl";
        send(HOME_FEED, interceptor, answering(200, FEED));
        this.laboratoryCountry = "";

        // when
        send(HOME_FEED, interceptor, answering(200, FEED));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(CountryAddresses.addressIn("NL"), APP_ADDRESS);
        Assertions.assertThat(this.viewerAddressesSent).containsExactly(CountryAddresses.viewerAddressIn("NL"), null);
    }

    @Test
    public void keepsWithholdingTheAddressFromResourceListsWithALaboratoryCountry() throws IOException {
        // given
        this.laboratoryCountry = "in";

        // when
        send(RESOURCE_LIST, true, answering(200, LINKED_ROWS));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void keepsTheClientAddressForACountryWithoutAnAddress() throws IOException {
        // given
        this.laboratoryCountry = "n/a";

        // when
        send(HOME_FEED, true, answering(200, FEED));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(APP_ADDRESS);
    }

    @Test
    public void resendsWithTheClientAddressWhenTheLaboratoryCountryIsRegionBlocked() throws IOException {
        // given
        this.laboratoryCountry = "us";

        // when
        Response response = send(HOME_FEED, true, blocking(CountryAddresses.addressIn("US")));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(FEED);
        Assertions.assertThat(this.addressesSent).containsExactly(CountryAddresses.addressIn("US"), APP_ADDRESS);
    }

    @Test
    public void keepsTheClientAddressAfterABlockedLaboratoryCountryIsCleared() throws IOException {
        // given
        Interceptor interceptor = proxy(true);
        this.laboratoryCountry = "us";
        send(HOME_FEED, interceptor, blocking(CountryAddresses.addressIn("US")));
        this.addressesSent.clear();
        this.laboratoryCountry = "";

        // when
        send(HOME_FEED, interceptor, blocking(CountryAddresses.addressIn("US")));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(APP_ADDRESS);
    }

    @Test
    public void resendsWithTheClientAddressWhenTheCountryAddressIsRefused() throws IOException {
        // given
        this.laboratoryCountry = "nl";

        // when
        Response response = send(HOME_FEED, true, refusing(CountryAddresses.addressIn("NL")));

        // then
        Assertions.assertThat(response.code()).isEqualTo(200);
        Assertions.assertThat(this.addressesSent).containsExactly(CountryAddresses.addressIn("NL"), APP_ADDRESS);
        Assertions.assertThat(this.viewerAddressesSent).containsExactly(CountryAddresses.viewerAddressIn("NL"), null);
    }

    @Test
    public void triesTheCountryAddressAgainAfterARefusal() throws IOException {
        // given
        Interceptor interceptor = proxy(true);
        this.laboratoryCountry = "nl";
        send(HOME_FEED, interceptor, refusing(CountryAddresses.addressIn("NL")));
        this.addressesSent.clear();

        // when
        send(HOME_FEED, interceptor, answering(200, FEED));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(CountryAddresses.addressIn("NL"));
    }

    @Test
    public void keepsTheClientAddressOutsideTheApi() throws IOException {
        // given
        this.laboratoryCountry = "nl";

        // when
        send(AD_DISTRIBUTION, true, answering(200, FEED));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(APP_ADDRESS);
    }

    @Test
    public void warnsWhenRowsStillHaveNoLinkWithTheAddressWithheld() throws IOException {
        // when
        Response response = send(RESOURCE_LIST, true, answering(200, ROWS_WITHOUT_HD_LINKS));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(ROWS_WITHOUT_HD_LINKS);
        Assertions.assertThat(ShadowLog.getLogs()).anyMatch((entry) -> entry.msg.contains(NO_LINK_WARNING));
    }

    @Test
    public void stopsTryingEveryProfileOnceNoneIssuesLinks() throws IOException {
        // given
        Interceptor interceptor = proxy(true);
        send(RESOURCE_LIST, interceptor, answering(200, ROWS_WITHOUT_HD_LINKS));
        this.viewerAddressesSent.clear();

        // when
        send(RESOURCE_LIST, interceptor, answering(200, ROWS_WITHOUT_HD_LINKS));

        // then
        Assertions.assertThat(this.viewerAddressesSent).hasSize(1);
    }

    @Test
    public void staysQuietWhenEveryRowHasALink() throws IOException {
        // when
        send(RESOURCE_LIST, true, answering(200, LINKED_ROWS));

        // then
        Assertions.assertThat(ShadowLog.getLogs()).noneMatch((entry) -> entry.msg.contains("have no link"));
    }

    @Test
    public void retriesAThrottledPlayInfoWithACountryAddress() throws IOException {
        // when
        Response response = send(PLAY_INFO, true, throttlingTheWithheldAddress());

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(FREE_PLAY_INFO);
        Assertions.assertThat(this.addressesSent).hasSize(2);
        Assertions.assertThat(this.addressesSent.get(0)).isEqualTo(ClientAddressInterceptor.WITHHELD_ADDRESS);
        Assertions.assertThat(this.addressesSent.get(1))
            .isNotIn(ClientAddressInterceptor.WITHHELD_ADDRESS, APP_ADDRESS);
    }

    @Test
    public void keepsTheFirstPlayInfoWhenTheRetryIsStillThrottled() throws IOException {
        // when
        Response response = send(PLAY_INFO, true, answering(200, THROTTLED_PLAY_INFO));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(THROTTLED_PLAY_INFO);
        Assertions.assertThat(this.addressesSent).hasSize(2);
    }

    @Test
    public void doesNotRetryAnUnthrottledPlayInfo() throws IOException {
        // when
        send(PLAY_INFO, true, answering(200, FREE_PLAY_INFO));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void doesNotRetryAThrottledResourceList() throws IOException {
        // when
        send(RESOURCE_LIST, true, answering(200, THROTTLED_PLAY_INFO));

        // then
        Assertions.assertThat(this.addressesSent).containsExactly(ClientAddressInterceptor.WITHHELD_ADDRESS);
    }

    @Test
    public void sendsNoViewerAddressWhileLinksAreIssued() throws IOException {
        // when
        send(RESOURCE_LIST, true, answering(200, LINKED_ROWS));

        // then
        Assertions.assertThat(this.viewerAddressesSent).containsExactly((String) null);
    }

    @Test
    public void triesAViewerAddressWhenLinksAreWithheld() throws IOException {
        // when
        Response response = send(RESOURCE_LIST, true, withholdingLinksWithoutAViewerAddress(ROWS_WITHOUT_HD_LINKS));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(LINKED_ROWS);
        Assertions.assertThat(this.viewerAddressesSent).hasSize(2);
        Assertions.assertThat(this.viewerAddressesSent.get(0)).isNull();
        Assertions.assertThat(this.viewerAddressesSent.get(1)).matches(DUTCH_VIEWER_ADDRESS);
    }

    @Test
    public void triesTheProfileThatIssuedLinksFirstOnTheNextRequest() throws IOException {
        // given
        Interceptor interceptor = proxy(true);
        send(RESOURCE_LIST, interceptor, withholdingLinksWithoutAViewerAddress(ROWS_WITHOUT_HD_LINKS));
        this.viewerAddressesSent.clear();

        // when
        send(RESOURCE_POSITION, interceptor, withholdingLinksWithoutAViewerAddress(ROWS_WITHOUT_HD_LINKS));

        // then
        Assertions.assertThat(this.viewerAddressesSent).singleElement().asString().matches(DUTCH_VIEWER_ADDRESS);
    }

    @Test
    public void sendsTheLearnedViewerAddressWithPlayInfo() throws IOException {
        // given
        Interceptor interceptor = proxy(true);
        send(RESOURCE_LIST, interceptor, withholdingLinksWithoutAViewerAddress(ROWS_WITHOUT_HD_LINKS));
        this.viewerAddressesSent.clear();

        // when
        send(PLAY_INFO, interceptor, answering(200, FREE_PLAY_INFO));

        // then
        Assertions.assertThat(this.viewerAddressesSent).singleElement().asString().matches(DUTCH_VIEWER_ADDRESS);
    }

    @Test
    public void triesEveryProfileOnceWhenLinksStayWithheld() throws IOException {
        // when
        Response response = send(RESOURCE_LIST, true, answering(200, ROWS_WITHOUT_HD_LINKS));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(ROWS_WITHOUT_HD_LINKS);
        Assertions.assertThat(this.viewerAddressesSent).hasSize(LinkProfile.values().length).doesNotHaveDuplicates();
    }

    @Test
    public void triesAViewerAddressWhenAResourcePositionIsEmpty() throws IOException {
        // when
        Response response = send(RESOURCE_POSITION, true, withholdingLinksWithoutAViewerAddress(EMPTY_POSITION));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(LINKED_ROWS);
        Assertions.assertThat(this.viewerAddressesSent).hasSize(2);
    }

    @Test
    public void sendsAPostToALinkEndpointOnce() throws IOException {
        // when
        send(post(RESOURCE_LIST), proxy(true), answering(200, ROWS_WITHOUT_HD_LINKS));

        // then
        Assertions.assertThat(this.viewerAddressesSent).containsExactly((String) null);
    }

    @Test
    public void doesNotTryOtherProfilesForAPlayInfo() throws IOException {
        // when
        send(PLAY_INFO, true, answering(200, FREE_PLAY_INFO));

        // then
        Assertions.assertThat(this.viewerAddressesSent).containsExactly((String) null);
    }

    @Test
    public void replacesAPreviewWithTheFullLengthAnswerToAViewerAddress() throws IOException {
        // when
        Response response = send(PLAY_INFO, true, answeringTheViewerAddress(PREVIEW, FULL_LENGTH));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(FULL_LENGTH);
        Assertions.assertThat(this.viewerAddressesSent).hasSize(2);
        Assertions.assertThat(this.viewerAddressesSent.get(0)).isNull();
        Assertions.assertThat(this.viewerAddressesSent.get(1)).matches(DUTCH_VIEWER_ADDRESS);
    }

    @Test
    public void retriesAPreviewOnAHostThatReadsTheViewerAddress() throws IOException {
        // when
        send(PLAY_INFO, true, answeringTheViewerAddress(PREVIEW, FULL_LENGTH));

        // then
        Assertions.assertThat(this.urlsSent)
            .containsExactly(PLAY_INFO,
                    PLAY_INFO.replace("api.example.com", ClientAddressInterceptor.VIEWER_ADDRESS_HOST));
    }

    @Test
    public void retriesAPreviewWithTheTokenOfTheSignedInAccount() throws IOException {
        // given
        Request app = new Request.Builder().url(PLAY_INFO).header(AUTHORIZATION, ACCOUNT_TOKEN).build();
        List<String> tokensSent = new ArrayList<>();
        Interceptor server = answeringTheViewerAddress(PREVIEW, FULL_LENGTH);

        // when
        Response response = send(app, proxy(true), (chain) -> {
            tokensSent.add(chain.request().header(AUTHORIZATION));
            return server.intercept(chain);
        });

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(FULL_LENGTH);
        Assertions.assertThat(tokensSent).containsExactly(ACCOUNT_TOKEN, ACCOUNT_TOKEN);
    }

    @Test
    public void requestsAFullLengthPlayInfoOnce() throws IOException {
        // when
        Response response = send(PLAY_INFO, true, answering(200, FULL_LENGTH));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(FULL_LENGTH);
        Assertions.assertThat(this.urlsSent).containsExactly(PLAY_INFO);
    }

    @Test
    public void keepsAPreviewThatEveryProfileAnswers() throws IOException {
        // when
        Response response = send(PLAY_INFO, true, answering(200, PREVIEW));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(PREVIEW);
        Assertions.assertThat(this.viewerAddressesSent).hasSize(LinkProfile.values().length).doesNotHaveDuplicates();
    }

    @Test
    public void keepsAPreviewWhenAViewerAddressGetsNoStreams() throws IOException {
        // when
        Response response = send(PLAY_INFO, true, answeringTheViewerAddress(PREVIEW, NO_STREAMS));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(PREVIEW);
    }

    @Test
    public void keepsAPreviewWhenTheViewerAddressRequestFails() throws IOException {
        // given
        Interceptor server = (chain) -> {
            if (chain.request().header(ClientAddressInterceptor.VIEWER_ADDRESS_HEADER) != null) {
                throw new IOException("connection reset");
            }
            return response(chain.request(), 200, PREVIEW);
        };

        // when
        Response response = send(PLAY_INFO, true, server);

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(PREVIEW);
        Assertions.assertThat(this.viewerAddressesSent).hasSize(LinkProfile.values().length);
    }

    @Test
    public void retriesAnAnswerWithoutStreams() throws IOException {
        // when
        Response response = send(PLAY_INFO, true, answeringTheViewerAddress(NO_STREAMS, FULL_LENGTH));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(FULL_LENGTH);
    }

    @Test
    public void retriesAStreamShorterThanTheListedEpisodeWhenItsPathNamesNoPreview() throws IOException {
        // given
        Interceptor interceptor = proxy(true);
        send(RESOURCE_LIST, interceptor, answering(200, EPISODE_ROWS));
        String shortened = PREVIEW.replace("/preview/", "/trial/");

        // when
        Response response = send(EPISODE_PLAY_INFO, interceptor, answeringTheViewerAddress(shortened, FULL_LENGTH));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(FULL_LENGTH);
    }

    @Test
    public void retriesAPreviewOnTheNextHostWhenOneIsUnreachable() throws IOException {
        // given
        Interceptor server = answeringTheViewerAddress(PREVIEW, FULL_LENGTH);

        // when
        Response response = send(PLAY_INFO, true, (chain) -> {
            if (ClientAddressInterceptor.VIEWER_ADDRESS_HOST.equals(chain.request().url().host())) {
                throw new IOException("connection reset");
            }
            return server.intercept(chain);
        });

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(FULL_LENGTH);
        Assertions.assertThat(this.urlsSent.get(this.urlsSent.size() - 1))
            .isEqualTo(PLAY_INFO.replace("api.example.com", CloudFrontPlayInfoClient.API_HOSTS[1]));
    }

    @Test
    public void skipsTheAppHostThatGaveNoAnswer() throws IOException {
        // given
        String appHost = CloudFrontPlayInfoClient.API_HOSTS[1];
        Interceptor server = answeringTheViewerAddress(PREVIEW, FULL_LENGTH);

        // when
        Response response = send(PLAY_INFO.replace("api.example.com", appHost), true, (chain) -> {
            boolean located = chain.request().header(ClientAddressInterceptor.VIEWER_ADDRESS_HEADER) != null;
            if (located && appHost.equals(chain.request().url().host())) {
                throw new IOException("connection reset");
            }
            return server.intercept(chain);
        });

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(FULL_LENGTH);
        Assertions.assertThat(this.viewerAddressesSent).hasSize(3);
    }

    @Test
    public void triesTheNextViewerAddressWhenOneGetsNoAnswer() throws IOException {
        // given
        String unanswered = LinkProfile.VIEWER_IN_NL.viewerAddress();
        Interceptor server = answeringTheViewerAddress(PREVIEW, FULL_LENGTH);

        // when
        Response response = send(PLAY_INFO, true, (chain) -> {
            if (unanswered.equals(chain.request().header(ClientAddressInterceptor.VIEWER_ADDRESS_HEADER))) {
                throw new IOException("connection reset");
            }
            return server.intercept(chain);
        });

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(FULL_LENGTH);
        Assertions.assertThat(this.viewerAddressesSent)
            .containsExactly(null, unanswered, LinkProfile.VIEWER_IN_DE.viewerAddress());
    }

    @Test
    public void stopsTryingViewerAddressesWhenTheRetryBudgetIsSpent() throws IOException {
        // given
        List<Integer> connectTimeouts = new ArrayList<>();
        List<Integer> readTimeouts = new ArrayList<>();

        // when
        Response response = send(PLAY_INFO, true, (chain) -> {
            if (chain.request().header(ClientAddressInterceptor.VIEWER_ADDRESS_HEADER) != null) {
                connectTimeouts.add(chain.connectTimeoutMillis());
                readTimeouts.add(chain.readTimeoutMillis());
                ShadowSystemClock.advanceBy(Duration.ofMillis(SLOW_ANSWER_MS));
            }
            return response(chain.request(), 200, PREVIEW);
        });

        // then
        int budgetMs = (int) ClientAddressInterceptor.FULL_LENGTH_RETRY_BUDGET_MS;
        Assertions.assertThat(response.body().string()).isEqualTo(PREVIEW);
        Assertions.assertThat(connectTimeouts)
            .containsExactly((int) ClientAddressInterceptor.RETRY_TIMEOUT_MS, budgetMs - SLOW_ANSWER_MS);
        Assertions.assertThat(readTimeouts).isEqualTo(connectTimeouts);
    }

    @Test
    public void keepsAPreviewWithoutPremium() throws IOException {
        // when
        Response response = send(PLAY_INFO, false, answeringTheViewerAddress(PREVIEW, FULL_LENGTH));

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(PREVIEW);
    }

    @Test
    public void keepsTheFullLengthAnswerWhenTheThrottleRetryIsAPreview() throws IOException {
        // given
        Interceptor server = (chain) -> {
            boolean withheld = ClientAddressInterceptor.WITHHELD_ADDRESS
                .equals(chain.request().header(ClientAddressInterceptor.FORWARDED_FOR_HEADER));
            boolean located = chain.request().header(ClientAddressInterceptor.VIEWER_ADDRESS_HEADER) != null;
            return response(chain.request(), 200,
                    (withheld && located) ? THROTTLED_FULL_LENGTH : withheld ? THROTTLED_PREVIEW : PREVIEW);
        };

        // when
        Response response = send(PLAY_INFO, true, server);

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(THROTTLED_FULL_LENGTH);
    }

    @Test
    public void keepsTheFullLengthAnswerWhenTheThrottleRetryGetsNoAnswer() throws IOException {
        // given
        Interceptor server = answeringTheViewerAddress(PREVIEW, THROTTLED_FULL_LENGTH);

        // when
        Response response = send(PLAY_INFO, true, (chain) -> {
            boolean withheld = ClientAddressInterceptor.WITHHELD_ADDRESS
                .equals(chain.request().header(ClientAddressInterceptor.FORWARDED_FOR_HEADER));
            if (!withheld) {
                throw new IOException("connection reset");
            }
            return server.intercept(chain);
        });

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(THROTTLED_FULL_LENGTH);
    }

    @Test
    public void sendsNoViewerAddressWithLinkRequestsAfterAPreview() throws IOException {
        // given
        Interceptor interceptor = proxy(true);
        send(PLAY_INFO, interceptor, answeringTheViewerAddress(PREVIEW, FULL_LENGTH));
        this.viewerAddressesSent.clear();

        // when
        send(RESOURCE_LIST, interceptor, answering(200, LINKED_ROWS));

        // then
        Assertions.assertThat(this.viewerAddressesSent).containsExactly((String) null);
    }

    @Test
    public void sendsNoViewerAddressWithOtherRequests() throws IOException {
        // when
        send(HOME_FEED, true, answering(200, FEED));

        // then
        Assertions.assertThat(this.viewerAddressesSent).containsOnlyNulls();
    }

    @Test
    public void sendsNoViewerAddressWithoutPremium() throws IOException {
        // when
        send(RESOURCE_LIST, false, answering(200, LINKED_ROWS));

        // then
        Assertions.assertThat(this.viewerAddressesSent).containsOnlyNulls();
    }

    private List<String> locationsSent(String url, boolean premiumUnlocked, String body, String country)
            throws IOException {
        this.urlsSent.clear();
        this.addressesSent.clear();
        this.viewerAddressesSent.clear();
        this.laboratoryCountry = country;
        send(url, premiumUnlocked, answering(200, body));
        List<String> locations = new ArrayList<>(this.urlsSent);
        locations.addAll(this.addressesSent);
        locations.addAll(this.viewerAddressesSent);
        return locations;
    }

    private Response send(String url, boolean premiumUnlocked, Interceptor server) throws IOException {
        return send(url, proxy(premiumUnlocked), server);
    }

    private Response send(String url, Interceptor interceptor, Interceptor server) throws IOException {
        return send(new Request.Builder().url(url).build(), interceptor, server);
    }

    private Response send(Request app, Interceptor interceptor, Interceptor server) throws IOException {
        Interceptor appAddress = (chain) -> {
            Request.Builder request = chain.request()
                .newBuilder()
                .header(ClientAddressInterceptor.FORWARDED_FOR_HEADER, APP_ADDRESS);
            if (this.appClientInfo != null) {
                request.header(ClientAddressInterceptor.CLIENT_INFO_HEADER, this.appClientInfo);
            }
            return chain.proceed(request.build());
        };
        Interceptor recorder = (chain) -> {
            this.urlsSent.add(chain.request().url().toString());
            this.addressesSent.add(chain.request().header(ClientAddressInterceptor.FORWARDED_FOR_HEADER));
            this.clientInfosSent.add(chain.request().header(ClientAddressInterceptor.CLIENT_INFO_HEADER));
            this.viewerAddressesSent.add(chain.request().header(ClientAddressInterceptor.VIEWER_ADDRESS_HEADER));
            return server.intercept(chain);
        };
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor(appAddress)
            .addInterceptor(interceptor)
            .addInterceptor(recorder)
            .build();
        return client.newCall(app).execute();
    }

    private Interceptor proxy(boolean premiumUnlocked) {
        return (Interceptor) Proxy.newProxyInstance(this.loader, new Class<?>[] { Interceptor.class },
                new ClientAddressInterceptor(premiumUnlocked, () -> this.laboratoryCountry, new EpisodeLengths(),
                        () -> this.nowMillis));
    }

    private static Interceptor withholdingLinksWithoutAViewerAddress(String withheldBody) {
        return answeringTheViewerAddress(withheldBody, LINKED_ROWS);
    }

    private static Interceptor answeringTheViewerAddress(String withheldBody, String locatedBody) {
        return (chain) -> {
            boolean located = chain.request().header(ClientAddressInterceptor.VIEWER_ADDRESS_HEADER) != null;
            return response(chain.request(), 200, located ? locatedBody : withheldBody);
        };
    }

    private static String playInfo(int throttleLevel, String url, int seconds) {
        return "{\"data\":{\"cdnThrottleLevel\":" + throttleLevel + ",\"streams\":[{\"format\":\"DASH\",\"url\":\""
                + url + "\",\"duration\":" + seconds + "}]}}";
    }

    private static Interceptor blockingTheAppAddress() {
        return (chain) -> {
            boolean withheld = ClientAddressInterceptor.WITHHELD_ADDRESS
                .equals(chain.request().header(ClientAddressInterceptor.FORWARDED_FOR_HEADER));
            return withheld ? response(chain.request(), 200, FEED) : response(chain.request(), 403, REGION_BLOCK);
        };
    }

    private static Interceptor throttlingTheWithheldAddress() {
        return (chain) -> {
            boolean withheld = ClientAddressInterceptor.WITHHELD_ADDRESS
                .equals(chain.request().header(ClientAddressInterceptor.FORWARDED_FOR_HEADER));
            return response(chain.request(), 200, withheld ? THROTTLED_PLAY_INFO : FREE_PLAY_INFO);
        };
    }

    private static Interceptor refusingTheWithheldAddress() {
        return (chain) -> {
            boolean withheld = ClientAddressInterceptor.WITHHELD_ADDRESS
                .equals(chain.request().header(ClientAddressInterceptor.FORWARDED_FOR_HEADER));
            return withheld ? response(chain.request(), 403, "{}") : response(chain.request(), 200, LINKED_ROWS);
        };
    }

    private static Interceptor unreachable(String... hosts) {
        return (chain) -> {
            if (Arrays.asList(hosts).contains(chain.request().url().host())) {
                throw new IOException("connection reset");
            }
            return response(chain.request(), 200, FEED);
        };
    }

    private static Request post(String url) {
        return new Request.Builder().url(url).post(RequestBody.create("{}", MediaType.get("application/json"))).build();
    }

    private static Interceptor blocking(String address) {
        return (chain) -> {
            boolean blocked = address.equals(chain.request().header(ClientAddressInterceptor.FORWARDED_FOR_HEADER));
            return blocked ? response(chain.request(), 403, REGION_BLOCK) : response(chain.request(), 200, FEED);
        };
    }

    private static Interceptor refusing(String address) {
        return (chain) -> {
            boolean refused = address.equals(chain.request().header(ClientAddressInterceptor.FORWARDED_FOR_HEADER));
            return refused ? response(chain.request(), 429, "{}") : response(chain.request(), 200, FEED);
        };
    }

    private static Interceptor answering(int code, String body) {
        return (chain) -> response(chain.request(), code, body);
    }

    private static Response response(Request request, int code, String body) {
        return new Response.Builder().request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("HTTP " + code)
            .body(ResponseBody.create(body, MediaType.get("application/json")))
            .build();
    }

}
