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

import java.util.Map;

import android.util.Log;
import hx.okhttp.ChainInterceptor;
import hx.source.Endpoints;
import hx.util.Logs;
import hx.util.Reflect;
import org.json.JSONException;
import org.json.JSONObject;

public final class BuildTagInterceptor extends ChainInterceptor {

    private static final String INFO_HEADER = "X-Client-Info";

    private static final String ACCOUNT_HEADER = "Authorization";

    private static final String CARRIER_FIELD = "sp_code";

    private static final String DIRECT_FILE_CARRIER = "21403";

    private static final long PEEKED_BYTES = 256 * 1024;

    private final BuildTag buildTag;

    private final Map<String, String> sharedHeaders;

    private final ClientIdentity clientIdentity;

    private volatile String sharedTag;

    public BuildTagInterceptor(BuildTag buildTag, Map<String, String> sharedHeaders) {
        this(buildTag, sharedHeaders, ClientIdentity.forInstalledApp());
    }

    BuildTagInterceptor(BuildTag buildTag, Map<String, String> sharedHeaders, ClientIdentity clientIdentity) {
        super("MovieBoxBuildTagInterceptor", "MovieBox build tag failed");
        this.buildTag = buildTag;
        this.sharedHeaders = sharedHeaders;
        this.clientIdentity = clientIdentity;
    }

    public void tagSharedHeaders() {
        String current = this.sharedHeaders.get(BuildTag.HEADER);
        if (current == null || !current.equals(this.sharedTag)) {
            String tag = this.buildTag.next();
            this.sharedTag = tag;
            this.sharedHeaders.put(BuildTag.HEADER, tag);
        }
    }

    @Override
    protected Object intercept(Object chain) throws ReflectiveOperationException {
        tagSharedHeaders();
        Object request = request(chain);
        String deviceId = this.clientIdentity.deviceId();
        Object response = proceed(chain, withStockCertificateTag(request));
        if (!carriesUpgradeNotice(request, response)) {
            return response;
        }
        this.clientIdentity.replaceDeviceId(deviceId);
        Reflect.call(response, "close");
        response = proceed(chain, withStockCertificateTag(request));
        if (header(request, ACCOUNT_HEADER) == null || !carriesUpgradeNotice(request, response)) {
            return response;
        }
        Log.w(Logs.TAG, "upgrade notice for the signed-in account, requesting the stream list without it");
        Reflect.call(response, "close");
        return proceed(chain, withStockCertificateTag(withoutAccount(request)));
    }

    private static Object withoutAccount(Object request) throws ReflectiveOperationException {
        Object builder = Reflect.call(request, "newBuilder");
        removeHeader(builder, ACCOUNT_HEADER);
        return Reflect.call(builder, "build");
    }

    private Object withStockCertificateTag(Object request) throws ReflectiveOperationException {
        if (header(request, BuildTag.HEADER) == null && !Endpoints.isApi(path(request))) {
            return request;
        }
        String tag = this.buildTag.next();
        Object builder = Reflect.call(request, "newBuilder");
        setHeader(builder, BuildTag.HEADER, tag);
        String clientInfo = header(request, INFO_HEADER);
        if (clientInfo != null) {
            String rewritten = this.clientIdentity.rewrite(clientInfo);
            if (isDirectFileLookup(request)) {
                rewritten = withDirectFileCarrier(rewritten);
            }
            setHeader(builder, INFO_HEADER, BuildTag.addTo(rewritten, tag));
        }
        return Reflect.call(builder, "build");
    }

    private static boolean carriesUpgradeNotice(Object request, Object response) throws ReflectiveOperationException {
        if (header(request, INFO_HEADER) == null || !Endpoints.limitsStreamsByLocation(path(request))
                || Reflect.call(response, "body") == null) {
            return false;
        }
        Object peeked = Reflect.call(response, "peekBody", new Class<?>[] { long.class }, PEEKED_BYTES);
        return Endpoints.carriesUpgradeNotice((String) Reflect.call(peeked, "string"));
    }

    private static boolean isDirectFileLookup(Object request) throws ReflectiveOperationException {
        return Endpoints.isResourcePosition(path(request));
    }

    private static String withDirectFileCarrier(String clientInfo) {
        try {
            return new JSONObject(clientInfo).put(CARRIER_FIELD, DIRECT_FILE_CARRIER).toString();
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "direct file lookup carrier not set: " + ex.getMessage());
            return clientInfo;
        }
    }

    private static String header(Object request, String name) throws ReflectiveOperationException {
        return (String) Reflect.call(request, "header", new Class<?>[] { String.class }, name);
    }

    private static void setHeader(Object builder, String name, String value) throws ReflectiveOperationException {
        Reflect.call(builder, "header", new Class<?>[] { String.class, String.class }, name, value);
    }

    private static void removeHeader(Object builder, String name) throws ReflectiveOperationException {
        Reflect.call(builder, "removeHeader", new Class<?>[] { String.class }, name);
    }

}
