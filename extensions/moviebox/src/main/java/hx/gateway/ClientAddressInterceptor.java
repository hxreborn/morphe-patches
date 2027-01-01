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
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;

import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;
import hx.okhttp.ChainInterceptor;
import hx.source.Endpoints;
import hx.source.EpisodeLengths;
import hx.source.SignedResource;
import hx.util.Logs;
import hx.util.PlayBudget;
import hx.util.Reflect;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class ClientAddressInterceptor extends ChainInterceptor {

    static final String FORWARDED_FOR_HEADER = "x-forwarded-for";

    static final String WITHHELD_ADDRESS = "unknown";

    static final String VIEWER_ADDRESS_HEADER = "CloudFront-Viewer-Address";

    static final String CLIENT_INFO_HEADER = "X-Client-Info";

    static final String CARRIER_FIELD = "sp_code";

    static final String WITHHELD_CARRIER = "";

    static final String REGION_BLOCK_MESSAGE = "Service not available in current region";

    static final String VIEWER_ADDRESS_HOST = CloudFrontPlayInfoClient.API_HOSTS[0];

    static final long UNREACHABLE_HOST_PAUSE_MS = 2L * 60 * 1000;

    static final long FULL_LENGTH_RETRY_BUDGET_MS = 5000L;

    static final long COUNTRY_HOST_RETRY_BUDGET_MS = 5000L;

    static final long RETRY_TIMEOUT_MS = 2500L;

    private static final String VIEWER_ADDRESS_DOMAIN = ".aoneroom.com";

    private static final int FORBIDDEN = 403;

    private static final int TOO_MANY_REQUESTS = 429;

    private static final long PEEKED_BYTES = 4L * 1024 * 1024;

    private static final String DEVICE_COUNTRY = "";

    private static final String THROTTLE_RETRY_COUNTRY = "BD";

    private static final String THROTTLE_FIELD = "cdnThrottleLevel";

    private final boolean premiumUnlocked;

    private final ChosenCountry chosenCountry;

    private final MillisClock clock;

    private final LinkProfiles linkProfiles;

    private final EpisodeLengths lengths;

    private final Set<String> regionBlockedCountries = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private final AtomicReference<String> loggedCountry = new AtomicReference<>(DEVICE_COUNTRY);

    private volatile boolean deviceAddressBlocked;

    private volatile long countryRequestsPausedUntilMs;

    private volatile String answeringCountryHost;

    public ClientAddressInterceptor(boolean premiumUnlocked, ChosenCountry chosenCountry, EpisodeLengths lengths) {
        this(premiumUnlocked, chosenCountry, lengths, System::currentTimeMillis);
    }

    ClientAddressInterceptor(boolean premiumUnlocked, ChosenCountry chosenCountry, EpisodeLengths lengths,
            MillisClock clock) {
        super("MovieBoxClientAddressInterceptor", "MovieBox client address override failed");
        this.premiumUnlocked = premiumUnlocked;
        this.chosenCountry = chosenCountry;
        this.lengths = lengths;
        this.clock = clock;
        this.linkProfiles = new LinkProfiles(clock);
    }

    @Override
    protected Object intercept(Object chain) throws ReflectiveOperationException {
        Object request = request(chain);
        String path = path(request);
        String country = chosenCountryWithAddress();
        if (!this.premiumUnlocked || !Endpoints.limitsStreamsByLocation(path)) {
            return proceedWithChosenCountry(chain, request, country, path);
        }
        if (Endpoints.isPlayInfo(path)) {
            return proceedWithPlayInfo(chain, request, path);
        }
        Object response = proceedWithLinkProfiles(chain, request, path);
        return isSuccessful(response) ? response : resendAppRequest(chain, request, response, path);
    }

    private Object proceedWithPlayInfo(Object chain, Object request, String path) throws ReflectiveOperationException {
        LinkProfile profile = this.linkProfiles.preferred();
        Object response = proceed(chain, withLocationReplaced(request, path, profile));
        PlayBudget.start();
        if (!isSuccessful(response)) {
            return resendAppRequest(chain, request, response, path);
        }
        if (isSafeMethod(request) && !hasFullLengthStreams(request, response)) {
            Object fullLength = fullLengthPlayInfoOrNull(chain, request, path, profile);
            if (fullLength != null) {
                Reflect.call(response, "close");
                return fullLength;
            }
        }
        return retryIfThrottled(chain, request, response, path, profile);
    }

    private Object fullLengthPlayInfoOrNull(Object chain, Object request, String path, LinkProfile previewed)
            throws ReflectiveOperationException {
        Object viewerHostRequest = withViewerAddressHost(request);
        Set<String> unansweredHosts = new HashSet<>();
        long budgetMs = PlayBudget.remainingMs(FULL_LENGTH_RETRY_BUDGET_MS, PlayBudget.LIMITS_AND_FILES_RESERVE_MS);
        long deadlineMs = SystemClock.elapsedRealtime() + budgetMs;
        for (LinkProfile profile : LinkProfile.values()) {
            if (profile == previewed) {
                continue;
            }
            long remainingMs = deadlineMs - SystemClock.elapsedRealtime();
            if (remainingMs <= 0) {
                Log.w(Logs.TAG,
                        path + " answered without a full-length stream, no full length within " + budgetMs + " ms");
                return null;
            }
            String host = urlOf(viewerHostRequest).getHost();
            Object limitedChain = withTimeouts(chain, (int) Math.min(remainingMs, RETRY_TIMEOUT_MS));
            try {
                Object response = proceed(limitedChain, withLocationReplaced(viewerHostRequest, path, profile));
                if (isSuccessful(response) && hasFullLengthStreams(request, response)) {
                    Log.i(Logs.TAG, path + " answered without a full-length stream, full length with " + profile
                            + " on " + host);
                    return retryIfThrottled(chain, viewerHostRequest, response, path, profile);
                }
                Reflect.call(response, "close");
            } catch (InvocationTargetException ex) {
                rethrowUnlessIoFailure(ex);
                Log.w(Logs.TAG,
                        path + " answered without a full-length stream, no answer with " + profile + " on " + host);
                unansweredHosts.add(host);
                viewerHostRequest = withHost(viewerHostRequest, firstHostNotIn(unansweredHosts));
            }
        }
        Log.w(Logs.TAG, path + " answered without a full-length stream, no full length with any profile");
        return null;
    }

    private static String firstHostNotIn(Set<String> unansweredHosts) {
        for (String host : CloudFrontPlayInfoClient.API_HOSTS) {
            if (!unansweredHosts.contains(host)) {
                return host;
            }
        }
        return VIEWER_ADDRESS_HOST;
    }

    private static Object withTimeouts(Object chain, int timeoutMs) throws ReflectiveOperationException {
        Class<?>[] types = { int.class, TimeUnit.class };
        Object connectLimited = Reflect.call(chain, "withConnectTimeout", types, timeoutMs, TimeUnit.MILLISECONDS);
        return Reflect.call(connectLimited, "withReadTimeout", types, timeoutMs, TimeUnit.MILLISECONDS);
    }

    private Object retryIfThrottled(Object chain, Object request, Object response, String path, LinkProfile profile)
            throws ReflectiveOperationException {
        long remainingMs = PlayBudget.remainingMs(RETRY_TIMEOUT_MS, PlayBudget.LIMITS_AND_FILES_RESERVE_MS);
        return (remainingMs > 0 && isThrottled(response))
                ? retryWithCountryAddress(withTimeouts(chain, (int) remainingMs), request, response, path, profile)
                : response;
    }

    private Object proceedWithLinkProfiles(Object chain, Object request, String path)
            throws ReflectiveOperationException {
        List<LinkProfile> attempts = isSafeMethod(request) ? this.linkProfiles.attemptOrder()
                : Collections.singletonList(this.linkProfiles.preferred());
        List<LinkProfile> withheld = new ArrayList<>();
        Object response = null;
        for (LinkProfile profile : attempts) {
            if (response != null) {
                Reflect.call(response, "close");
            }
            response = proceed(chain, withLocationReplaced(request, path, profile));
            if (!isSuccessful(response)) {
                return response;
            }
            JSONObject data = peekedData(response);
            if (data != null) {
                recordLengths(request, data.optJSONArray("list"));
            }
            if (!WithheldLinks.areWithheld(path, data)) {
                recordLinks(path, profile, withheld);
                return response;
            }
            withheld.add(profile);
            if (withheld.size() == attempts.size()) {
                JSONArray rows = data.optJSONArray("list");
                Log.w(Logs.TAG, path + ": " + WithheldLinks.countWithoutLink(rows) + " of " + rows.length()
                        + " rows have no link with every profile " + withheld);
                this.linkProfiles.recordWithheldEverywhere(withheld);
            }
        }
        return response;
    }

    private void recordLengths(Object request, JSONArray rows) throws ReflectiveOperationException {
        String subjectId = urlOf(request).getQueryParameter("subjectId");
        if (subjectId != null) {
            this.lengths.recordRows(subjectId, rows);
        }
    }

    private void recordLinks(String path, LinkProfile issuing, List<LinkProfile> withheld) {
        if (withheld.isEmpty()) {
            return;
        }
        boolean changed = this.linkProfiles.preferred() != issuing;
        this.linkProfiles.recordLinks(issuing, withheld);
        if (changed) {
            Log.i(Logs.TAG, path + ": links withheld with " + withheld + ", issued with " + issuing
                    + ", which link requests now try first");
        }
    }

    private String chosenCountryWithAddress() {
        String country = this.chosenCountry.isoCode().toUpperCase(Locale.ROOT);
        if (CountryAddresses.addressIn(country) == null) {
            country = DEVICE_COUNTRY;
        }
        if (!country.equals(this.loggedCountry.getAndSet(country))) {
            Log.i(Logs.TAG, country.equals(DEVICE_COUNTRY) ? "catalog requests use the device address"
                    : "catalog requests use an address in " + country + ", the chosen content country");
        }
        return country;
    }

    private Object proceedWithChosenCountry(Object chain, Object request, String country, String path)
            throws ReflectiveOperationException {
        if (country.equals(DEVICE_COUNTRY) || this.regionBlockedCountries.contains(country)
                || !path.startsWith(Endpoints.API_PATH_PREFIX) || Endpoints.issuesLinks(path)
                || this.clock.nowMillis() < this.countryRequestsPausedUntilMs) {
            return proceedWithDeviceAddress(chain, request, path);
        }
        Object accepted;
        try {
            accepted = acceptedCountryResponseOrNull(chain, request, country, path);
        } catch (InvocationTargetException ex) {
            if (!(ex.getCause() instanceof IOException) || !isSafeMethod(request)) {
                throw ex;
            }
            Log.w(Logs.TAG, path + " got no answer to the address in " + country + " ("
                    + ex.getCause().getClass().getSimpleName() + "), resending with the device address");
            Object response = proceedWithDeviceAddress(chain, request, path);
            this.countryRequestsPausedUntilMs = this.clock.nowMillis() + UNREACHABLE_HOST_PAUSE_MS;
            return response;
        }
        return (accepted != null) ? accepted : proceedWithDeviceAddress(chain, request, path);
    }

    private Object acceptedCountryResponseOrNull(Object chain, Object request, String country, String path)
            throws ReflectiveOperationException {
        Object response = proceedOnAnsweringHost(chain, withCountryAddress(request, country), path);
        int code = (Integer) Reflect.call(response, "code");
        if (!isRefusal(code)) {
            return response;
        }
        if (isRegionBlock(response)) {
            Log.w(Logs.TAG, path + " is blocked in " + country + ", using the device address from now on");
            this.regionBlockedCountries.add(country);
        } else {
            Log.w(Logs.TAG, path + " answered HTTP " + code + " to the address in " + country
                    + ", resending with the device address");
        }
        Reflect.call(response, "close");
        return null;
    }

    private Object proceedOnAnsweringHost(Object chain, Object request, String path)
            throws ReflectiveOperationException {
        try {
            return proceed(chain, request);
        } catch (InvocationTargetException ex) {
            rethrowUnlessIoFailure(ex);
            if (!isSafeMethod(request)) {
                throw ex;
            }
            return retryOnOtherHosts(chain, request, path, ex);
        }
    }

    private Object retryOnOtherHosts(Object chain, Object request, String path, InvocationTargetException failure)
            throws ReflectiveOperationException {
        InvocationTargetException lastFailure = failure;
        String unansweredHost = urlOf(request).getHost();
        long deadlineMs = this.clock.nowMillis() + COUNTRY_HOST_RETRY_BUDGET_MS;
        for (String host : CloudFrontPlayInfoClient.API_HOSTS) {
            if (host.equals(unansweredHost)) {
                continue;
            }
            long remainingMs = deadlineMs - this.clock.nowMillis();
            if (remainingMs <= 0 || isCanceled(chain)) {
                break;
            }
            Log.w(Logs.TAG, path + " got no answer, keeping the country on another host, " + host);
            Object limitedChain = withTimeouts(chain, (int) Math.min(remainingMs, RETRY_TIMEOUT_MS));
            try {
                Object response = proceed(limitedChain, withHost(request, host));
                this.answeringCountryHost = host;
                return response;
            } catch (InvocationTargetException ex) {
                rethrowUnlessIoFailure(ex);
                lastFailure = ex;
            }
        }
        throw lastFailure;
    }

    private static boolean isCanceled(Object chain) throws ReflectiveOperationException {
        return (Boolean) Reflect.call(Reflect.call(chain, "call"), "isCanceled");
    }

    private Object proceedWithDeviceAddress(Object chain, Object request, String path)
            throws ReflectiveOperationException {
        if (this.deviceAddressBlocked) {
            Object response = proceed(chain, withLocationReplaced(request, path, this.linkProfiles.preferred()));
            return (isSafeMethod(request) && isRefusal((Integer) Reflect.call(response, "code")))
                    ? resendAppRequest(chain, request, response, path) : response;
        }
        Object response = proceed(chain, request);
        if (!isRegionBlock(response)) {
            return response;
        }
        Log.w(Logs.TAG, path + " is blocked in this region, withholding the client location from now on");
        this.deviceAddressBlocked = true;
        Reflect.call(response, "close");
        return proceed(chain, withLocationReplaced(request, path, this.linkProfiles.preferred()));
    }

    private Object resendAppRequest(Object chain, Object request, Object refused, String path)
            throws ReflectiveOperationException {
        Log.w(Logs.TAG, path + " answered HTTP " + Reflect.call(refused, "code")
                + " with the client location withheld, resending the app's request");
        Reflect.call(refused, "close");
        return proceed(chain, request);
    }

    private Object retryWithCountryAddress(Object chain, Object request, Object throttled, String path,
            LinkProfile profile) throws ReflectiveOperationException {
        Log.w(Logs.TAG,
                path + " answered with a CDN throttle level, retrying with an address in " + THROTTLE_RETRY_COUNTRY);
        Object located = withLocationReplaced(request, path, profile);
        try {
            Object retry = proceed(chain,
                    withForwardedFor(located, CountryAddresses.addressIn(THROTTLE_RETRY_COUNTRY)));
            if (isSuccessful(retry) && !isThrottled(retry)
                    && (!hasFullLengthStreams(request, throttled) || hasFullLengthStreams(request, retry))) {
                Reflect.call(throttled, "close");
                return retry;
            }
            Reflect.call(retry, "close");
        } catch (InvocationTargetException ex) {
            rethrowUnlessIoFailure(ex);
        }
        Log.w(Logs.TAG, path + " retry in " + THROTTLE_RETRY_COUNTRY
                + " failed, was throttled or gave a preview, keeping the first answer");
        return throttled;
    }

    private static void rethrowUnlessIoFailure(InvocationTargetException failure) throws InvocationTargetException {
        if (!(failure.getCause() instanceof IOException)) {
            throw failure;
        }
    }

    private static boolean isThrottled(Object response) throws ReflectiveOperationException {
        JSONObject data = peekedData(response);
        return data != null && data.optInt(THROTTLE_FIELD) > 0;
    }

    private boolean hasFullLengthStreams(Object request, Object response) throws ReflectiveOperationException {
        String key = SignedResource.key(urlOf(request));
        return this.lengths.hasFullLengthStreams(key, peekedData(response));
    }

    private static boolean isRefusal(int code) {
        return code == FORBIDDEN || code == TOO_MANY_REQUESTS;
    }

    private static boolean isSafeMethod(Object request) throws ReflectiveOperationException {
        String method = (String) Reflect.call(request, "method");
        return "GET".equals(method) || "HEAD".equals(method);
    }

    private static boolean isRegionBlock(Object response) throws ReflectiveOperationException {
        return isRefusedWith(response, FORBIDDEN, REGION_BLOCK_MESSAGE);
    }

    private static Object withForwardedFor(Object request, String address) throws ReflectiveOperationException {
        Object builder = Reflect.call(request, "newBuilder");
        setHeader(builder, FORWARDED_FOR_HEADER, address);
        return Reflect.call(builder, "build");
    }

    private Object withCountryAddress(Object request, String country) throws ReflectiveOperationException {
        Object builder = Reflect.call(request, "newBuilder");
        setHeader(builder, FORWARDED_FOR_HEADER, CountryAddresses.addressIn(country));
        setHeader(builder, VIEWER_ADDRESS_HEADER, CountryAddresses.viewerAddressIn(country));
        Object located = Reflect.call(builder, "build");
        String host = this.answeringCountryHost;
        return (host != null) ? withHost(located, host) : withViewerAddressHost(located);
    }

    private static Object withViewerAddressHost(Object request) throws ReflectiveOperationException {
        return urlOf(request).getHost().endsWith(VIEWER_ADDRESS_DOMAIN) ? request
                : withHost(request, VIEWER_ADDRESS_HOST);
    }

    private static Object withHost(Object request, String host) throws ReflectiveOperationException {
        Uri url = urlOf(request);
        Object builder = Reflect.call(request, "newBuilder");
        Reflect.call(builder, "url", new Class<?>[] { String.class },
                url.toString().replaceFirst(Pattern.quote(url.getHost()), host));
        return Reflect.call(builder, "build");
    }

    private static Object withLocationReplaced(Object request, String path, LinkProfile profile)
            throws ReflectiveOperationException {
        Object builder = Reflect.call(request, "newBuilder");
        setHeader(builder, FORWARDED_FOR_HEADER, WITHHELD_ADDRESS);
        if (profile.viewerAddress() != null) {
            setHeader(builder, VIEWER_ADDRESS_HEADER, profile.viewerAddress());
        }
        String clientInfo = header(request, CLIENT_INFO_HEADER);
        if (clientInfo != null && !Endpoints.isResourcePosition(path)) {
            setHeader(builder, CLIENT_INFO_HEADER, withCarrierWithheld(clientInfo));
        }
        return Reflect.call(builder, "build");
    }

    private static String withCarrierWithheld(String clientInfo) {
        try {
            return new JSONObject(clientInfo).put(CARRIER_FIELD, WITHHELD_CARRIER).toString();
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "cannot withhold the carrier, the client info is not a JSON object");
            return clientInfo;
        }
    }

    private static JSONObject peekedData(Object response) throws ReflectiveOperationException {
        if (Reflect.call(response, "body") == null) {
            return null;
        }
        Object peeked = Reflect.call(response, "peekBody", new Class<?>[] { long.class }, PEEKED_BYTES);
        try {
            return new JSONObject((String) Reflect.call(peeked, "string")).optJSONObject("data");
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "API response data not read");
            return null;
        }
    }

}
