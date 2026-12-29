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
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import android.content.Context;
import android.content.SharedPreferences;
import hx.okhttp.ClientInterceptors;
import hx.testing.PrivateLogs;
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
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public final class BlockedGuestInterceptorTest {

    private static final String API = "https://api6.aoneroom.com/wefeed-mobile-bff/";

    private static final String SEARCH = API + "subject-api/search/v2";

    private static final String TITLE = API + "subject-api/get?subjectId=784222266707137040";

    private static final String BLOCKED_TOKEN = "blocked-guest-token";

    private static final String NEW_TOKEN = "new-guest-token";

    private static final String BLOCKED_DEVICE = "blocked-device";

    private static final String GUEST_REFUSAL = "{\"code\":406,\"reason\":\"Not Acceptable\","
            + "\"message\":\"find no content\",\"metadata\":{}}";

    private static final String REGION_BLOCK = "{\"code\":403,\"reason\":\"FORBIDDEN\","
            + "\"message\":\"Service not available in current region\",\"metadata\":{}}";

    private static final String MISSING_TITLE = "{\"code\":404,\"reason\":\"NOT_FOUND\","
            + "\"message\":\"Content not found\",\"metadata\":{}}";

    private static final String RESULTS = "{\"code\":0,\"message\":\"ok\","
            + "\"data\":{\"results\":[{\"title\":\"Arrival\"}]}}";

    private static final String NEW_GUEST = "{\"token\":\"" + NEW_TOKEN + "\",\"userId\":\"2\",\"userType\":0}";

    private static final long NOW_MS = 1_800_000_000_000L;

    private final SharedPreferences preferences = RuntimeEnvironment.getApplication()
        .getSharedPreferences("blocked_guest_test", Context.MODE_PRIVATE);

    private final Server server = new Server();

    private final Account account = new Account();

    private long nowMs = NOW_MS;

    private ClientIdentity identity;

    private OkHttpClient client = startApp();

    @Test
    public void answersTheRefusedSearchWithANewGuest() throws IOException, JSONException {
        // when
        Response response = search();

        // then
        Assertions.assertThat(response.body().string()).isEqualTo(RESULTS);
        Assertions.assertThat(this.account.token).isEqualTo(NEW_TOKEN);
        Request repeated = this.server.last();
        Assertions.assertThat(repeated.url().toString()).isEqualTo(SEARCH);
        Assertions.assertThat(repeated.method()).isEqualTo("POST");
        Assertions.assertThat(repeated.header("Authorization")).isEqualTo("Bearer " + NEW_TOKEN);
        Assertions.assertThat(deviceId(repeated)).isEqualTo(this.identity.deviceId()).isNotEqualTo(BLOCKED_DEVICE);
    }

    @Test
    public void logsInWithTheNewDeviceIdAndWithoutTheOldToken() throws IOException, JSONException {
        // when
        search();

        // then
        Request login = this.server.logins().get(0);
        Assertions.assertThat(login.header("Authorization")).isNull();
        Assertions.assertThat(login.header("x-client-token")).isNotEmpty();
        Assertions.assertThat(login.header("x-tr-signature")).isNotEqualTo("search-signature");
        Assertions.assertThat(deviceId(login)).isEqualTo(this.identity.deviceId());
    }

    @Test
    public void keepsTheNewGuestAfterARestart() throws IOException {
        // given
        search();
        String deviceId = this.identity.deviceId();

        // when
        this.client = startApp();
        Response response = search();

        // then
        Assertions.assertThat(response.code()).isEqualTo(200);
        Assertions.assertThat(this.identity.deviceId()).isEqualTo(deviceId);
        Assertions.assertThat(this.server.logins()).hasSize(1);
    }

    @Test
    public void neverReplacesASignedInAccount() throws IOException {
        // given
        this.account.signedIn = true;

        // when
        Response response = search();

        // then
        assertRefusalKept(response, 0);
        Assertions.assertThat(this.server.sent).hasSize(1);
    }

    @Test
    public void keepsAnAccountThatSignsInDuringTheRecovery() throws IOException {
        // given
        this.server.beforeLogin = () -> this.account.signedIn = true;

        // when
        Response response = search();

        // then
        assertRefusalKept(response, 1);
    }

    @Test
    public void keepsTheGuestWhenOnlyOneTitleIsRefused() throws IOException {
        // given
        this.server.refusesSuggestions = false;

        // when
        Response response = search();

        // then
        assertRefusalKept(response, 0);
    }

    @Test
    public void keepsTheGuestWhenTheNewOneIsRefusedToo() throws IOException {
        // given
        this.server.refusesNewGuest = true;

        // when
        Response response = search();

        // then
        assertRefusalKept(response, 1);
    }

    @Test
    public void keepsTheGuestWhenTheNewOneFindsNoTitle() throws IOException {
        // given
        this.server.newGuestCode = 404;
        this.server.newGuestBody = MISSING_TITLE;

        // when
        Response response = send(get(TITLE));

        // then
        assertRefusalKept(response, 1);
    }

    @Test
    public void keepsTheGuestWhenTheServerGivesNoNewOne() throws IOException {
        // given
        this.server.user = null;

        // when
        Response response = search();

        // then
        assertRefusalKept(response, 1);
    }

    @Test
    public void keepsTheGuestWhenTheLoginReturnsASignedInUser() throws IOException {
        // given
        this.server.user = "{\"token\":\"" + NEW_TOKEN + "\",\"userType\":1}";

        // when
        Response response = search();

        // then
        assertRefusalKept(response, 1);
    }

    @Test
    public void keepsTheGuestWhenTheLoginTimesOut() throws IOException {
        // given
        this.server.failsLogin = true;

        // when
        Response response = search();

        // then
        assertRefusalKept(response, 1);
    }

    @Test
    public void logsInOncePerAppStart() throws IOException {
        // given
        this.server.refusesNewGuest = true;

        // when
        search();
        this.nowMs += BlockedGuestInterceptor.GUEST_LOGIN_PAUSE_MS;
        search();

        // then
        Assertions.assertThat(this.server.logins()).hasSize(1);
    }

    @Test
    public void waitsForThePauseAfterARestart() throws IOException {
        // given
        this.server.refusesNewGuest = true;
        search();

        // when
        this.nowMs += BlockedGuestInterceptor.GUEST_LOGIN_PAUSE_MS - 1;
        this.client = startApp();
        search();

        // then
        Assertions.assertThat(this.server.logins()).hasSize(1);
    }

    @Test
    public void logsInAgainAfterThePauseAndARestart() throws IOException {
        // given
        this.server.refusesNewGuest = true;
        search();

        // when
        this.nowMs += BlockedGuestInterceptor.GUEST_LOGIN_PAUSE_MS;
        this.client = startApp();
        search();

        // then
        Assertions.assertThat(this.server.logins()).hasSize(2);
    }

    @Test
    public void ignoresARegionBlock() throws IOException {
        assertIgnored(403, REGION_BLOCK);
    }

    @Test
    public void ignoresAMissingTitle() throws IOException {
        assertIgnored(404, MISSING_TITLE);
    }

    @Test
    public void ignoresAServerError() throws IOException {
        assertIgnored(503, "find no content");
    }

    @Test
    public void ignoresAnotherNotAcceptableAnswer() throws IOException {
        assertIgnored(406, "<html>Not Acceptable</html>");
    }

    @Test
    public void ignoresTheRefusalOfAWebsiteFile() throws IOException {
        // when
        Response response = send(get("https://movie-box.co/wefeed-h5api-bff/subject/play?subjectId=1"));

        // then
        assertRefusalKept(response, 0);
    }

    @Test
    public void ignoresATimeout() {
        // given
        this.server.failsBlockedGuest = true;

        // when
        Throwable failure = Assertions.catchThrowable(this::search);

        // then
        Assertions.assertThat(failure).isInstanceOf(IOException.class);
        Assertions.assertThat(this.server.sent).hasSize(1);
    }

    @Test
    public void leavesAHealthyGuestAlone() throws IOException {
        // given
        this.server.blocksGuest = false;

        // when
        search();

        // then
        Assertions.assertThat(this.server.sent).hasSize(1);
        Assertions.assertThat(this.account.token).isEqualTo(BLOCKED_TOKEN);
    }

    @Test
    public void answersALateRequestOfTheReplacedGuest() throws IOException {
        // given
        search();

        // when
        Response response = send(get(TITLE).newBuilder().header("Authorization", "Bearer " + BLOCKED_TOKEN).build());

        // then
        Assertions.assertThat(response.code()).isEqualTo(200);
        Assertions.assertThat(this.server.logins()).hasSize(1);
    }

    @Test
    public void replacesTheGuestWhenTheAppCancelsTheRefusedRequest() {
        // given
        this.server.beforeLogin = () -> this.client.dispatcher().cancelAll();

        // when
        Throwable failure = Assertions.catchThrowable(this::search);

        // then
        Assertions.assertThat(failure).isInstanceOf(IOException.class);
        Assertions.assertThat(this.account.token).isEqualTo(NEW_TOKEN);
    }

    @Test
    public void returnsTheRefusalWhileTheLoginHangs() throws IOException {
        // given
        CountDownLatch answered = new CountDownLatch(1);
        this.server.beforeLogin = () -> await(answered);

        // when
        Response response = search();

        // then
        assertRefusalKept(response, 1);
        answered.countDown();
    }

    @Test
    public void sharesOneLoginBetweenParallelRequests() throws Exception {
        // given
        int requests = 6;
        this.server.refusedTogether = new CountDownLatch(requests);
        ExecutorService threads = Executors.newFixedThreadPool(requests);
        List<Future<Integer>> codes = new ArrayList<>();

        // when
        for (int i = 0; i < requests; i++) {
            codes.add(threads.submit(() -> search().code()));
        }

        // then
        for (Future<Integer> code : codes) {
            Assertions.assertThat(code.get(20, TimeUnit.SECONDS)).isEqualTo(200);
        }
        threads.shutdown();
        Assertions.assertThat(this.server.logins()).hasSize(1);
        Assertions.assertThat(this.account.replacements).isEqualTo(1);
    }

    @Test
    public void keepsAccountsAndDeviceIdsOutOfTheLog() throws IOException {
        // when
        search();

        // then
        PrivateLogs.assertLogOmits(BLOCKED_TOKEN);
        PrivateLogs.assertLogOmits(NEW_TOKEN);
        PrivateLogs.assertLogOmits(BLOCKED_DEVICE);
        PrivateLogs.assertLogOmits(this.identity.deviceId());
    }

    private void assertIgnored(int code, String body) throws IOException {
        this.server.refusalCode = code;
        this.server.refusalBody = body;
        Response response = search();
        Assertions.assertThat(response.code()).isEqualTo(code);
        Assertions.assertThat(response.body().string()).isEqualTo(body);
        Assertions.assertThat(this.server.sent).hasSize(1);
        Assertions.assertThat(this.account.replacements).isZero();
    }

    private void assertRefusalKept(Response response, int logins) throws IOException {
        Assertions.assertThat(response.code()).isEqualTo(406);
        Assertions.assertThat(response.body().string()).isEqualTo(GUEST_REFUSAL);
        Assertions.assertThat(this.server.logins()).hasSize(logins);
        Assertions.assertThat(this.account.token).isEqualTo(BLOCKED_TOKEN);
        Assertions.assertThat(this.account.replacements).isZero();
        Assertions.assertThat(this.identity.deviceId()).isNull();
    }

    private OkHttpClient startApp() {
        this.identity = new ClientIdentity("{}", this.preferences);
        OkHttpClient recoveryClient = new OkHttpClient.Builder().addInterceptor(this.server).build();
        BlockedGuestInterceptor recovery = new BlockedGuestInterceptor(recoveryClient, this.identity, this.account,
                "signing-key".getBytes(), () -> this.nowMs);
        try {
            Interceptor proxy = (Interceptor) ClientInterceptors.proxy(getClass().getClassLoader(), recovery);
            return new OkHttpClient.Builder().addInterceptor(proxy).addInterceptor(this.server).build();
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private Response search() throws IOException {
        return send(get(SEARCH).newBuilder()
            .post(RequestBody.create("{\"keyword\":\"arrival\"}", MediaType.get("application/json")))
            .header("x-tr-signature", "search-signature")
            .build());
    }

    private Request get(String url) {
        String device = (this.identity.deviceId() != null) ? this.identity.deviceId() : BLOCKED_DEVICE;
        return new Request.Builder().url(url)
            .header("Authorization", "Bearer " + this.account.token)
            .header("X-Client-Info", "{\"device_id\":\"" + device + "\",\"gaid\":\"g\"}")
            .build();
    }

    private Response send(Request request) throws IOException {
        return this.client.newCall(request).execute();
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static String deviceId(Request request) throws JSONException {
        return new JSONObject(request.header("X-Client-Info")).getString("device_id");
    }

    private static final class Account implements GuestAccount {

        volatile String token = BLOCKED_TOKEN;

        volatile boolean signedIn;

        int replacements;

        @Override
        public String guestToken() {
            return this.signedIn ? null : this.token;
        }

        @Override
        public void replaceWith(Object loginResponse) {
            this.token = NEW_TOKEN;
            this.replacements++;
        }

    }

    private static final class Server implements Interceptor {

        final List<Request> sent = new ArrayList<>();

        boolean blocksGuest = true;

        boolean refusesSuggestions = true;

        boolean refusesNewGuest;

        boolean failsLogin;

        boolean failsBlockedGuest;

        int refusalCode = 406;

        String refusalBody = GUEST_REFUSAL;

        int newGuestCode = 200;

        String newGuestBody = RESULTS;

        String user = NEW_GUEST;

        Runnable beforeLogin = () -> {
        };

        CountDownLatch refusedTogether = new CountDownLatch(0);

        @Override
        public Response intercept(Chain chain) throws IOException {
            Request request = chain.request();
            if (chain.call().isCanceled()) {
                throw new IOException("Canceled");
            }
            synchronized (this.sent) {
                this.sent.add(request);
            }
            String authorization = request.header("Authorization");
            if (authorization == null) {
                return login(request);
            }
            if (authorization.endsWith(NEW_TOKEN)) {
                return this.refusesNewGuest ? answer(request, 406, GUEST_REFUSAL)
                        : answer(request, this.newGuestCode, this.newGuestBody);
            }
            if (this.failsBlockedGuest) {
                throw new IOException("timeout");
            }
            boolean suggestions = request.url().encodedPath().endsWith("search-suggest");
            if (!this.blocksGuest || (suggestions && !this.refusesSuggestions)) {
                return answer(request, 200, RESULTS);
            }
            if (!suggestions) {
                this.refusedTogether.countDown();
                await(this.refusedTogether);
            }
            return answer(request, this.refusalCode, this.refusalBody);
        }

        private Response login(Request request) throws IOException {
            this.beforeLogin.run();
            if (this.failsLogin) {
                throw new IOException("timeout");
            }
            Response response = answer(request, 200, "{\"code\":0,\"data\":{}}");
            return (this.user != null) ? response.newBuilder().header("X-User", this.user).build() : response;
        }

        List<Request> logins() {
            List<Request> logins = new ArrayList<>();
            for (Request request : this.sent) {
                if (request.header("Authorization") == null) {
                    logins.add(request);
                }
            }
            return logins;
        }

        Request last() {
            return this.sent.get(this.sent.size() - 1);
        }

        private static Response answer(Request request, int code, String body) {
            return new Response.Builder().request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("")
                .body(ResponseBody.create(body, MediaType.get("application/json")))
                .build();
        }

    }

}
