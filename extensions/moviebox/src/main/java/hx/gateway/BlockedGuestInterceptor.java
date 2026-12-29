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
import java.util.Map;

import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;
import hx.okhttp.ChainInterceptor;
import hx.source.Endpoints;
import hx.util.Logs;
import hx.util.Reflect;
import org.json.JSONException;
import org.json.JSONObject;

public final class BlockedGuestInterceptor extends ChainInterceptor {

    static final long GUEST_LOGIN_PAUSE_MS = 12L * 60 * 60 * 1000;

    static final long RECOVERY_BUDGET_MS = 5000L;

    private static final int NOT_ACCEPTABLE = 406;

    private static final String REFUSAL_MESSAGE = "find no content";

    private static final String SUGGESTIONS = Endpoints.API_PATH_PREFIX
            + "subject-api/search-suggest?keyword=a&perPage=1";

    private static final String BOTTOM_TABS = "/" + Endpoints.APP_TAB;

    private static final String USER_HEADER = "X-User";

    private static final String AUTHORIZATION_HEADER = "Authorization";

    private static final String BEARER = "Bearer ";

    private final Object recoveryClient;

    private final ClientIdentity clientIdentity;

    private final GuestAccount account;

    private final byte[] signingKey;

    private final MillisClock clock;

    private volatile GuestLogin newGuest;

    private Thread recovery;

    private long recoveryDeadlineMs;

    public BlockedGuestInterceptor(Object recoveryClient, ClientIdentity clientIdentity, GuestAccount account) {
        this(recoveryClient, clientIdentity, account, SigningKey.VALUE, System::currentTimeMillis);
    }

    BlockedGuestInterceptor(Object recoveryClient, ClientIdentity clientIdentity, GuestAccount account,
            byte[] signingKey, MillisClock clock) {
        super("MovieBoxBlockedGuestInterceptor", "MovieBox guest recovery failed");
        this.recoveryClient = recoveryClient;
        this.clientIdentity = clientIdentity;
        this.account = account;
        this.signingKey = signingKey;
        this.clock = clock;
    }

    @Override
    protected Object intercept(Object chain) throws ReflectiveOperationException {
        Object request = request(chain);
        String token = bearerToken(request);
        if (token == null || this.signingKey == null || !Endpoints.isSubjectApi(path(request))
                || header(request, ClientAddressInterceptor.CLIENT_INFO_HEADER) == null) {
            return proceed(chain, request);
        }
        if (isReplaced(token)) {
            return proceed(chain, sentBy(this.newGuest, request));
        }
        Object response = proceed(chain, request);
        if (!isGuestRefusal(response) || !isReplacedInTime(request, token)) {
            return response;
        }
        Reflect.call(response, "close");
        return proceed(chain, sentBy(this.newGuest, request));
    }

    private boolean isReplacedInTime(Object request, String token) {
        startRecovery(request, token);
        awaitRecovery();
        return isReplaced(token);
    }

    private synchronized void startRecovery(Object request, String token) {
        if (this.recovery != null || !isCurrentGuest(token)) {
            return;
        }
        this.recoveryDeadlineMs = SystemClock.elapsedRealtime() + RECOVERY_BUDGET_MS;
        this.recovery = new Thread(() -> replaceGuest(request, token), "hx-guest-recovery");
        this.recovery.start();
    }

    private void awaitRecovery() {
        Thread running;
        long remainingMs;
        synchronized (this) {
            running = this.recovery;
            remainingMs = this.recoveryDeadlineMs - SystemClock.elapsedRealtime();
        }
        if (running == null || remainingMs <= 0) {
            return;
        }
        try {
            running.join(remainingMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private void replaceGuest(Object request, String token) {
        try {
            if (!refusesSuggestions(request, token)) {
                Log.i(Logs.TAG, "a title request was refused, the guest account still works");
                return;
            }
            if (!this.clientIdentity.tryRecordGuestLogin(this.clock.nowMillis(), GUEST_LOGIN_PAUSE_MS)) {
                Log.w(Logs.TAG, "guest account blocked, the last guest login is too recent for another one");
                return;
            }
            logInAsNewGuest(request, token);
        } catch (ReflectiveOperationException | IOException | JSONException | RuntimeException ex) {
            Throwable failure = (ex.getCause() != null) ? ex.getCause() : ex;
            Log.w(Logs.TAG, "blocked guest account not replaced: " + failure.getClass().getSimpleName());
        }
    }

    private boolean refusesSuggestions(Object request, String token) throws ReflectiveOperationException, IOException {
        Object response = send(
                signedGet(request, SUGGESTIONS, header(request, ClientAddressInterceptor.CLIENT_INFO_HEADER), token));
        try {
            return isGuestRefusal(response);
        } finally {
            Reflect.call(response, "close");
        }
    }

    private void logInAsNewGuest(Object request, String token)
            throws ReflectiveOperationException, IOException, JSONException {
        String deviceId = ClientIdentity.newDeviceId();
        Object login = send(signedGet(request, BOTTOM_TABS, clientInfoWith(request, deviceId), null));
        Reflect.call(login, "close");
        String user = isSuccessful(login) ? header(login, USER_HEADER) : null;
        if (user == null) {
            Log.w(Logs.TAG, "guest account blocked, the server gave no new guest");
            return;
        }
        GuestLogin guest = GuestLogin.parse(user, deviceId, token);
        Object answer = send(sentBy(guest, request));
        Reflect.call(answer, "close");
        if (!isSuccessful(answer)) {
            Log.w(Logs.TAG, "guest account blocked, a new guest got no better answer, keeping the account");
        } else if (isCurrentGuest(token)) {
            this.clientIdentity.useDeviceId(deviceId);
            this.account.replaceWith(login);
            this.newGuest = guest;
            Log.i(Logs.TAG, "blocked guest account replaced by a new one");
        }
    }

    private boolean isCurrentGuest(String token) {
        try {
            return token.equals(this.account.guestToken());
        } catch (ReflectiveOperationException ex) {
            Log.w(Logs.TAG, "guest account not readable: " + ex.getClass().getSimpleName());
            return false;
        }
    }

    private boolean isReplaced(String token) {
        GuestLogin guest = this.newGuest;
        return guest != null && guest.replacedToken.equals(token);
    }

    private Object send(Object request) throws ReflectiveOperationException {
        Object call = Reflect.call(this.recoveryClient, "newCall", new Class<?>[] { request.getClass() }, request);
        return Reflect.call(call, "execute");
    }

    private Object signedGet(Object request, String pathAndQuery, String clientInfo, String token)
            throws ReflectiveOperationException, IOException {
        Uri url = urlOf(request);
        Object builder = Reflect.call(request, "newBuilder");
        Reflect.call(builder, "url", new Class<?>[] { String.class },
                url.getScheme() + "://" + url.getAuthority() + pathAndQuery);
        Reflect.call(builder, "get");
        Reflect.call(builder, "removeHeader", new Class<?>[] { String.class }, AUTHORIZATION_HEADER);
        Map<String, String> headers = new GatewayHeaders(clientInfo, null).create(this.signingKey, "GET", pathAndQuery,
                null, token);
        headers.remove(ClientAddressInterceptor.FORWARDED_FOR_HEADER);
        for (Map.Entry<String, String> header : headers.entrySet()) {
            setHeader(builder, header.getKey(), header.getValue());
        }
        return Reflect.call(builder, "build");
    }

    private static Object sentBy(GuestLogin guest, Object request) throws ReflectiveOperationException {
        Object builder = Reflect.call(request, "newBuilder");
        setHeader(builder, AUTHORIZATION_HEADER, BEARER + guest.token);
        try {
            setHeader(builder, ClientAddressInterceptor.CLIENT_INFO_HEADER, clientInfoWith(request, guest.deviceId));
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "client info of the replaced guest kept");
        }
        return Reflect.call(builder, "build");
    }

    private static String clientInfoWith(Object request, String deviceId)
            throws ReflectiveOperationException, JSONException {
        return new JSONObject(header(request, ClientAddressInterceptor.CLIENT_INFO_HEADER))
            .put(ClientIdentity.DEVICE_ID, deviceId)
            .toString();
    }

    private static String bearerToken(Object request) throws ReflectiveOperationException {
        String authorization = header(request, AUTHORIZATION_HEADER);
        return (authorization != null && authorization.startsWith(BEARER)) ? authorization.substring(BEARER.length())
                : null;
    }

    private static boolean isGuestRefusal(Object response) throws ReflectiveOperationException {
        return isRefusedWith(response, NOT_ACCEPTABLE, REFUSAL_MESSAGE);
    }

}
