/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package hx.gateway;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import android.util.Log;
import hx.okhttp.ChainInterceptor;
import hx.source.Endpoints;
import hx.util.Logs;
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

    private static final int FORBIDDEN = 403;

    private static final int TOO_MANY_REQUESTS = 429;

    private static final long PEEKED_BYTES = 4L * 1024 * 1024;

    private static final long REGION_BLOCK_PEEKED_BYTES = 1024;

    private static final String DEVICE_COUNTRY = "";

    private static final String THROTTLE_RETRY_COUNTRY = "BD";

    private static final String THROTTLE_FIELD = "cdnThrottleLevel";

    private final boolean premiumUnlocked;

    private final ChosenCountry chosenCountry;

    private final LinkProfiles linkProfiles;

    private final Set<String> regionBlockedCountries = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private final AtomicReference<String> loggedCountry = new AtomicReference<>(DEVICE_COUNTRY);

    public ClientAddressInterceptor(boolean premiumUnlocked, ChosenCountry chosenCountry) {
        this(premiumUnlocked, chosenCountry, new LinkProfiles(System::currentTimeMillis));
    }

    ClientAddressInterceptor(boolean premiumUnlocked, ChosenCountry chosenCountry, LinkProfiles linkProfiles) {
        super("MovieBoxClientAddressInterceptor", "MovieBox client address override failed");
        this.premiumUnlocked = premiumUnlocked;
        this.chosenCountry = chosenCountry;
        this.linkProfiles = linkProfiles;
    }

    @Override
    protected Object intercept(Object chain) throws ReflectiveOperationException {
        Object request = request(chain);
        String path = path(request);
        String country = chosenCountryWithAddress();
        if (!this.premiumUnlocked || !Endpoints.limitsStreamsByLocation(path)) {
            return proceedWithCountryAddress(chain, request, country, path);
        }
        Object response = proceedWithLinkProfiles(chain, request, path);
        if (!isSuccessful(response)) {
            return resendAppRequest(chain, request, response, path);
        }
        if (Endpoints.isPlayInfo(path)) {
            return isThrottled(response) ? retryWithCountryAddress(chain, request, response, path) : response;
        }
        return response;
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
            JSONObject data = Endpoints.listsResourceLinks(path) ? peekedData(response) : null;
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
            Log.i(Logs.TAG, country.equals(DEVICE_COUNTRY) ? "API requests use the device address"
                    : "API requests use an address in " + country + ", chosen in the Laboratory");
        }
        return country;
    }

    private Object proceedWithCountryAddress(Object chain, Object request, String country, String path)
            throws ReflectiveOperationException {
        if (country.equals(DEVICE_COUNTRY) || !path.startsWith(Endpoints.API_PATH_PREFIX)) {
            return proceedWithinRegion(chain, request, DEVICE_COUNTRY, path);
        }
        Object response = proceedWithinRegion(chain, withForwardedFor(request, CountryAddresses.addressIn(country)),
                country, path);
        int code = (Integer) Reflect.call(response, "code");
        if (!isRefusal(code)) {
            return response;
        }
        Log.w(Logs.TAG, path + " answered HTTP " + code + " to the address in " + country
                + ", resending with the device address");
        Reflect.call(response, "close");
        return proceedWithinRegion(chain, request, DEVICE_COUNTRY, path);
    }

    private Object proceedWithinRegion(Object chain, Object request, String country, String path)
            throws ReflectiveOperationException {
        if (this.regionBlockedCountries.contains(country)) {
            Object response = proceed(chain, withLocationReplaced(request, path, this.linkProfiles.preferred()));
            return (country.equals(DEVICE_COUNTRY) && isSafeMethod(request)
                    && isRefusal((Integer) Reflect.call(response, "code")))
                            ? resendAppRequest(chain, request, response, path) : response;
        }
        Object response = proceed(chain, request);
        if (!isRegionBlock(response)) {
            return response;
        }
        Log.w(Logs.TAG, path + " is blocked in " + (country.equals(DEVICE_COUNTRY) ? "this region" : country)
                + ", withholding the client location from now on");
        this.regionBlockedCountries.add(country);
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

    private Object retryWithCountryAddress(Object chain, Object request, Object throttled, String path)
            throws ReflectiveOperationException {
        Log.w(Logs.TAG,
                path + " answered with a CDN throttle level, retrying with an address in " + THROTTLE_RETRY_COUNTRY);
        Object located = withLocationReplaced(request, path, this.linkProfiles.preferred());
        Object retry = proceed(chain, withForwardedFor(located, CountryAddresses.addressIn(THROTTLE_RETRY_COUNTRY)));
        if (isSuccessful(retry) && !isThrottled(retry)) {
            Reflect.call(throttled, "close");
            return retry;
        }
        Log.w(Logs.TAG,
                path + " retry in " + THROTTLE_RETRY_COUNTRY + " failed or was throttled, keeping the first answer");
        Reflect.call(retry, "close");
        return throttled;
    }

    private static boolean isThrottled(Object response) throws ReflectiveOperationException {
        JSONObject data = peekedData(response);
        return data != null && data.optInt(THROTTLE_FIELD) > 0;
    }

    private static boolean isRefusal(int code) {
        return code == FORBIDDEN || code == TOO_MANY_REQUESTS;
    }

    private static boolean isSafeMethod(Object request) throws ReflectiveOperationException {
        String method = (String) Reflect.call(request, "method");
        return "GET".equals(method) || "HEAD".equals(method);
    }

    private static boolean isSuccessful(Object response) throws ReflectiveOperationException {
        return (Boolean) Reflect.call(response, "isSuccessful");
    }

    private static boolean isRegionBlock(Object response) throws ReflectiveOperationException {
        if ((Integer) Reflect.call(response, "code") != FORBIDDEN || Reflect.call(response, "body") == null) {
            return false;
        }
        Object peeked = Reflect.call(response, "peekBody", new Class<?>[] { long.class }, REGION_BLOCK_PEEKED_BYTES);
        return ((String) Reflect.call(peeked, "string")).contains(REGION_BLOCK_MESSAGE);
    }

    private static Object withForwardedFor(Object request, String address) throws ReflectiveOperationException {
        Object builder = Reflect.call(request, "newBuilder");
        setHeader(builder, FORWARDED_FOR_HEADER, address);
        return Reflect.call(builder, "build");
    }

    private static Object withLocationReplaced(Object request, String path, LinkProfile profile)
            throws ReflectiveOperationException {
        Object builder = Reflect.call(request, "newBuilder");
        setHeader(builder, FORWARDED_FOR_HEADER, WITHHELD_ADDRESS);
        if (profile.viewerAddress() != null) {
            setHeader(builder, VIEWER_ADDRESS_HEADER, profile.viewerAddress());
        }
        String clientInfo = (String) Reflect.call(request, "header", new Class<?>[] { String.class },
                CLIENT_INFO_HEADER);
        if (clientInfo != null && !Endpoints.isResourcePosition(path)) {
            setHeader(builder, CLIENT_INFO_HEADER, withCarrierWithheld(clientInfo));
        }
        return Reflect.call(builder, "build");
    }

    private static void setHeader(Object builder, String name, String value) throws ReflectiveOperationException {
        Reflect.call(builder, "header", new Class<?>[] { String.class, String.class }, name, value);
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
