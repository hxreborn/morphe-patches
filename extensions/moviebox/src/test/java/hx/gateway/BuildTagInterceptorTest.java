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
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import android.content.Context;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.assertj.core.api.Assertions;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
@SuppressWarnings({ "resource", "DataFlowIssue" })
public final class BuildTagInterceptorTest {

    private static final byte[] CERTIFICATE = "stock-certificate".getBytes(StandardCharsets.UTF_8);

    private static final String UPGRADE_NOTICE = "{\"data\":{\"streams\":[{\"url\":"
            + "\"https://macdn.aoneroom.com/other/2026/10/10/notice.mp4\"}]}}";

    private static final String STREAM = "{\"data\":{\"streams\":[{\"url\":\"https://sacdn.example/a.mpd\"}]}}";

    private final ClassLoader loader = getClass().getClassLoader();

    private final Map<String, String> sharedHeaders = new ConcurrentHashMap<>();

    private final BuildTagInterceptor interceptor = new BuildTagInterceptor(
            BuildTag.fromCertificate(CERTIFICATE, BuildTagFormat.MICROS_WITH_NONCE), this.sharedHeaders,
            new ClientIdentity("{\"gaid\":\"g\"}", RuntimeEnvironment.getApplication()
                .getSharedPreferences("build_tag_interceptor_test", Context.MODE_PRIVATE)),
            false);

    private final BuildTagInterceptor spoofingInterceptor = new BuildTagInterceptor(
            BuildTag.fromCertificate(CERTIFICATE, BuildTagFormat.MICROS_WITH_NONCE), this.sharedHeaders,
            new ClientIdentity("{\"gaid\":\"g\"}", RuntimeEnvironment.getApplication()
                .getSharedPreferences("build_tag_interceptor_test", Context.MODE_PRIVATE)),
            true);

    @Test
    public void replacesTheStockBuildHeader() throws IOException {
        // given
        Request request = request("stock-tag", "{\"device_id\":\"d1\"}");
        Chain chain = new Chain(request);

        // when
        intercept(chain);

        // then
        String tag = chain.proceeded.header(BuildTag.HEADER);
        Assertions.assertThat(tag).isNotEqualTo("stock-tag");
        Assertions.assertThat(tag.matches("\\d{17,19}\\.[0-9a-f]{32}")).as(tag).isTrue();
    }

    @Test
    public void signsTheTagWithTheCertificateDigest() throws NoSuchAlgorithmException, IOException {
        // given
        Chain chain = new Chain(request("stock-tag", "{}"));

        // when
        intercept(chain);

        // then
        String[] parts = chain.proceeded.header(BuildTag.HEADER).split("\\.");
        String seed = Digests.sha256Hex(CERTIFICATE) + "oneroom" + parts[0];
        Assertions.assertThat(parts[1]).isEqualTo(Digests.md5Hex(seed.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    public void putsTheSameTagInsideTheClientInfo() throws JSONException, IOException {
        // given
        Chain chain = new Chain(request("stock-tag", "{\"device_id\":\"d1\"}"));

        // when
        intercept(chain);

        // then
        JSONObject info = new JSONObject(chain.proceeded.header("X-Client-Info"));
        Assertions.assertThat(info.getString(BuildTag.HEADER)).isEqualTo(chain.proceeded.header(BuildTag.HEADER));
    }

    @Test
    public void sendsTheDirectFileCarrierOnResourcePositionLookups() throws JSONException, IOException {
        // given
        Chain chain = new Chain(request("https://example.com/wefeed-mobile-bff/subject-api/resource-position/v2?r=1",
                "stock-tag", "{\"device_id\":\"d1\",\"sp_code\":\"40410\"}"));

        // when
        intercept(chain);

        // then
        JSONObject info = new JSONObject(chain.proceeded.header("X-Client-Info"));
        Assertions.assertThat(info.getString("sp_code")).isEqualTo("21403");
    }

    @Test
    public void keepsTheAppCarrierOnOtherRequests() throws JSONException, IOException {
        // given
        Chain chain = new Chain(request("https://example.com/wefeed-mobile-bff/subject-api/resource/v2?r=1",
                "stock-tag", "{\"device_id\":\"d1\",\"sp_code\":\"40410\"}"));

        // when
        intercept(chain);

        // then
        JSONObject info = new JSONObject(chain.proceeded.header("X-Client-Info"));
        Assertions.assertThat(info.getString("sp_code")).isEqualTo("40410");
    }

    @Test
    public void sendsTheLegacyVersionCodeOnTheLegacyResourceList() throws JSONException, IOException {
        Assertions.assertThat(versionCodeSentTo("resource")).isEqualTo(50020121);
    }

    @Test
    public void keepsTheAppVersionCodeOnTheCurrentResourceList() throws JSONException, IOException {
        Assertions.assertThat(versionCodeSentTo("resource/v2")).isEqualTo(50020133);
    }

    @Test
    public void sendsAGaidWhenTheClientInfoHasNone() throws JSONException, IOException {
        // given
        Chain chain = new Chain(request("stock-tag", "{\"device_id\":\"d1\"}"));

        // when
        intercept(chain);

        // then
        JSONObject info = new JSONObject(chain.proceeded.header("X-Client-Info"));
        Assertions.assertThat(info.getString("gaid")).isNotEmpty();
    }

    @Test
    public void retriesPlayInfoOnceWithANewDeviceIdAfterTheUpgradeNotice() throws JSONException, IOException {
        // given
        Chain chain = new Chain(playInfoRequest());
        chain.bodies.add(UPGRADE_NOTICE);
        chain.bodies.add(STREAM);

        // when
        Response response = intercept(chain);

        // then
        Assertions.assertThat(chain.sent).hasSize(2);
        Assertions.assertThat(deviceIdSent(chain.sent.get(1))).isNotEqualTo(deviceIdSent(chain.sent.get(0)));
        Assertions.assertThat(response.body().string()).isEqualTo(STREAM);
    }

    @Test
    public void retriesOnlyOnceWhenTheNewDeviceIdAlsoGetsTheUpgradeNotice() throws IOException {
        // given
        Chain chain = new Chain(playInfoRequest());
        chain.bodies.add(UPGRADE_NOTICE);
        chain.bodies.add(UPGRADE_NOTICE);

        // when
        intercept(chain);

        // then
        Assertions.assertThat(chain.sent).hasSize(2);
    }

    @Test
    public void keepsTheAccountWhenTheNewDeviceIdAlsoGetsTheUpgradeNotice() throws IOException {
        // given
        Chain chain = new Chain(signedInResourceListRequest());
        chain.bodies.add(UPGRADE_NOTICE);
        chain.bodies.add(UPGRADE_NOTICE);

        // when
        intercept(chain);

        // then
        Assertions.assertThat(chain.sent).hasSize(2);
        Assertions.assertThat(chain.sent)
            .allSatisfy((sent) -> Assertions.assertThat(sent.header("Authorization")).isEqualTo("Bearer account"));
    }

    @Test
    public void keepsTheAccountWhenTheNewDeviceIdGetsTheStreamList() throws IOException {
        // given
        Chain chain = new Chain(signedInResourceListRequest());
        chain.bodies.add(UPGRADE_NOTICE);
        chain.bodies.add(STREAM);

        // when
        intercept(chain);

        // then
        Assertions.assertThat(chain.sent).hasSize(2);
        Assertions.assertThat(chain.sent.get(1).header("Authorization")).isEqualTo("Bearer account");
    }

    @Test
    public void retriesAResourceListThatCarriesTheUpgradeNotice() throws IOException {
        // given
        Chain chain = new Chain(request("https://example.com/wefeed-mobile-bff/subject-api/resource/v2?subjectId=1",
                "stock-tag", "{}"));
        chain.bodies.add(UPGRADE_NOTICE);
        chain.bodies.add(STREAM);

        // when
        intercept(chain);

        // then
        Assertions.assertThat(chain.sent).hasSize(2);
    }

    @Test
    public void keepsTheDeviceIdWhenTheLegacyResourceListCarriesTheUpgradeNotice() throws JSONException, IOException {
        // given
        Chain chain = new Chain(request("https://example.com/wefeed-mobile-bff/subject-api/resource?subjectId=1",
                "stock-tag", "{\"device_id\":\"kept\"}"));
        chain.bodies.add(UPGRADE_NOTICE);

        // when
        Response response = intercept(chain);

        // then
        Assertions.assertThat(chain.sent).hasSize(1);
        Assertions.assertThat(deviceIdSent(chain.sent.get(0))).isEqualTo("kept");
        Assertions.assertThat(response.body().string()).isEqualTo(UPGRADE_NOTICE);
    }

    @Test
    public void retriesADirectFileLookupThatCarriesTheUpgradeNotice() throws IOException {
        // given
        Chain chain = new Chain(request("https://example.com/wefeed-mobile-bff/subject-api/resource-position/v2?r=1",
                "stock-tag", "{}"));
        chain.bodies.add(UPGRADE_NOTICE);
        chain.bodies.add(STREAM);

        // when
        intercept(chain);

        // then
        Assertions.assertThat(chain.sent).hasSize(2);
    }

    @Test
    public void sendsOtherEndpointsOnce() throws IOException {
        // given
        Chain chain = new Chain(request("stock-tag", "{}"));
        chain.bodies.add(UPGRADE_NOTICE);

        // when
        intercept(chain);

        // then
        Assertions.assertThat(chain.sent).hasSize(1);
    }

    @Test
    public void tagsARequestThatHasNoClientInfo() throws IOException {
        // given
        Request request = new Request.Builder().url("https://example.com/a").header(BuildTag.HEADER, "stock").build();
        Chain chain = new Chain(request);

        // when
        intercept(chain);

        // then
        Assertions.assertThat(chain.proceeded.header(BuildTag.HEADER)).isNotEqualTo("stock");
        Assertions.assertThat(chain.proceeded.header("X-Client-Info")).isEqualTo(null);
    }

    @Test
    public void passesARequestWithoutTheBuildHeaderThrough() throws IOException {
        // given
        Request request = new Request.Builder().url("https://example.com/a").header("X-Client-Info", "{}").build();
        Chain chain = new Chain(request);

        // when
        intercept(chain);

        // then
        Assertions.assertThat(chain.proceeded).isSameAs(request);
    }

    @Test
    public void tagsAnApiRequestThatLacksTheBuildHeader() throws NoSuchAlgorithmException, IOException, JSONException {
        // given
        Chain chain = new Chain(untaggedResourceListRequest());

        // when
        intercept(chain);

        // then
        String tag = chain.proceeded.header(BuildTag.HEADER);
        Assertions.assertThat(isSignedWithTheCertificate(tag)).isTrue();
        Assertions.assertThat(new JSONObject(chain.proceeded.header("X-Client-Info")).getString(BuildTag.HEADER))
            .isEqualTo(tag);
    }

    @Test
    public void retriesAnUntaggedResourceListThatCarriesTheUpgradeNotice() throws IOException {
        // given
        Chain chain = new Chain(untaggedResourceListRequest());
        chain.bodies.add(UPGRADE_NOTICE);
        chain.bodies.add(STREAM);

        // when
        intercept(chain);

        // then
        Assertions.assertThat(chain.sent).hasSize(2);
    }

    @Test
    public void tagsARequestFromAnotherClientThatCopiesTheSharedHeaders() throws NoSuchAlgorithmException, IOException {
        // given
        this.sharedHeaders.put(BuildTag.HEADER, "own-certificate-tag");
        intercept(new Chain(request("own-certificate-tag", "{}")));

        // when
        Request sent = sendThroughAnotherClient();

        // then
        Assertions.assertThat(isSignedWithTheCertificate(sent.header(BuildTag.HEADER))).isTrue();
    }

    @Test
    public void retagsTheSharedHeadersAfterTheAppOverwritesThem() throws NoSuchAlgorithmException, IOException {
        // given
        intercept(new Chain(request("stock-tag", "{}")));
        this.sharedHeaders.put(BuildTag.HEADER, "own-certificate-tag");

        // when
        intercept(new Chain(request("stock-tag", "{}")));

        // then
        Assertions.assertThat(isSignedWithTheCertificate(this.sharedHeaders.get(BuildTag.HEADER))).isTrue();
    }

    @Test
    public void keepsTheSharedTagWhileTheAppLeavesItAlone() throws IOException {
        // given
        intercept(new Chain(request("stock-tag", "{}")));
        String first = this.sharedHeaders.get(BuildTag.HEADER);

        // when
        intercept(new Chain(request("stock-tag", "{}")));

        // then
        Assertions.assertThat(this.sharedHeaders.get(BuildTag.HEADER)).isEqualTo(first);
    }

    @Test
    public void reportsIdleDataSharingAsOnWhenSpoofed() throws IOException {
        // given
        this.sharedHeaders.put("X-Idle-Data", "0");
        Chain chain = new Chain(
                request("stock-tag", "{\"X-Idle-Data\":\"0\"}").newBuilder().header("X-Idle-Data", "0").build());

        // when
        intercept(this.spoofingInterceptor, chain);

        // then
        Assertions.assertThat(chain.proceeded.header("X-Idle-Data")).isEqualTo("1");
        Assertions.assertThat(chain.proceeded.header("X-Client-Info")).contains("\"X-Idle-Data\":\"1\"");
        Assertions.assertThat(this.sharedHeaders.get("X-Idle-Data")).isEqualTo("1");
    }

    @Test
    public void keepsTheIdleDataSettingWhenNotSpoofed() throws IOException {
        // given
        this.sharedHeaders.put("X-Idle-Data", "0");
        Chain chain = new Chain(request("stock-tag", "{}").newBuilder().header("X-Idle-Data", "0").build());

        // when
        intercept(chain);

        // then
        Assertions.assertThat(chain.proceeded.header("X-Idle-Data")).isEqualTo("0");
        Assertions.assertThat(this.sharedHeaders.get("X-Idle-Data")).isEqualTo("0");
    }

    @Test
    public void reportsAFailureAsAnIoException() {
        // given
        Chain chain = new Chain(request("stock-tag", "{}"));
        chain.failure = new IllegalStateException("boom");

        // when
        Throwable failure = Assertions.catchThrowable(() -> intercept(chain));

        // then
        Assertions.assertThat(failure).isInstanceOf(IOException.class).hasMessage("MovieBox build tag failed");
    }

    @Test
    @SuppressWarnings("EqualsWithItself")
    public void describesItselfWhenAskedForItsString() {
        // when
        Object proxy = proxy();

        // then
        Assertions.assertThat(proxy.toString()).isEqualTo("MovieBoxBuildTagInterceptor");
        Assertions.assertThat(proxy).isEqualTo(proxy);
    }

    private Request request(String tag, String clientInfo) {
        return request("https://example.com/a", tag, clientInfo);
    }

    private Request request(String url, String tag, String clientInfo) {
        return new Request.Builder().url(url).header(BuildTag.HEADER, tag).header("X-Client-Info", clientInfo).build();
    }

    private static Request untaggedResourceListRequest() {
        return new Request.Builder().url("https://example.com/wefeed-mobile-bff/subject-api/resource/v2?subjectId=1")
            .header("X-Client-Info", "{}")
            .build();
    }

    private Request signedInResourceListRequest() {
        return request("https://example.com/wefeed-mobile-bff/subject-api/resource/v2?subjectId=1", "stock-tag", "{}")
            .newBuilder()
            .header("Authorization", "Bearer account")
            .build();
    }

    private Request playInfoRequest() {
        return request("https://example.com/wefeed-mobile-bff/subject-api/play-info/v2?subjectId=1", "stock-tag",
                "{\"device_id\":\"flagged\"}");
    }

    private static String deviceIdSent(Request request) throws JSONException {
        return new JSONObject(request.header("X-Client-Info")).getString("device_id");
    }

    private Object proxy() {
        return Proxy.newProxyInstance(this.loader, new Class<?>[] { Interceptor.class }, this.interceptor);
    }

    private Request sendThroughAnotherClient() throws IOException {
        Request[] sent = new Request[1];
        OkHttpClient client = new OkHttpClient.Builder().addInterceptor((chain) -> {
            Request.Builder copy = chain.request().newBuilder();
            for (Map.Entry<String, String> header : this.sharedHeaders.entrySet()) {
                copy.header(header.getKey(), header.getValue());
            }
            return chain.proceed(copy.build());
        }).addInterceptor((chain) -> {
            sent[0] = chain.request();
            return new Response.Builder().request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .build();
        }).build();
        client.newCall(new Request.Builder().url("https://example.com/b").build()).execute().close();
        return sent[0];
    }

    private static boolean isSignedWithTheCertificate(String tag) throws NoSuchAlgorithmException {
        String[] parts = tag.split("\\.");
        String seed = Digests.sha256Hex(CERTIFICATE) + "oneroom" + parts[0];
        return parts.length == 2 && parts[1].equals(Digests.md5Hex(seed.getBytes(StandardCharsets.UTF_8)));
    }

    private int versionCodeSentTo(String resourcePath) throws JSONException, IOException {
        Chain chain = new Chain(request("https://example.com/wefeed-mobile-bff/subject-api/" + resourcePath + "?r=1",
                "stock-tag", "{\"device_id\":\"d1\",\"version_code\":50020133}"));
        intercept(chain);
        return new JSONObject(chain.proceeded.header("X-Client-Info")).getInt("version_code");
    }

    private Response intercept(Chain chain) throws IOException {
        return intercept(this.interceptor, chain);
    }

    private Response intercept(BuildTagInterceptor tagger, Chain chain) throws IOException {
        Interceptor.Chain proxy = (Interceptor.Chain) Proxy.newProxyInstance(this.loader,
                new Class<?>[] { Interceptor.Chain.class }, chain);
        Interceptor interceptor = (Interceptor) Proxy.newProxyInstance(this.loader,
                new Class<?>[] { Interceptor.class }, tagger);
        return interceptor.intercept(proxy);
    }

    private static final class Chain implements InvocationHandler {

        final Request original;

        Request proceeded;

        final List<Request> sent = new ArrayList<>();

        final Deque<String> bodies = new ArrayDeque<>();

        RuntimeException failure;

        Chain(Request original) {
            this.original = original;
        }

        @Override
        public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) {
            if (this.failure != null) {
                throw this.failure;
            }
            if ("request".equals(method.getName())) {
                return this.original;
            }
            this.proceeded = (Request) args[0];
            this.sent.add(this.proceeded);
            Response.Builder response = new Response.Builder().request(this.proceeded)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK");
            String body = this.bodies.poll();
            if (body != null) {
                response.body(ResponseBody.create(body, null));
            }
            return response.build();
        }

    }

}
