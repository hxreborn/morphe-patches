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

    private static final String CARRIER_FIELD = "sp_code";

    private static final String DIRECT_FILE_CARRIER = "21403";

    private static final String VERSION_CODE_FIELD = "version_code";

    private static final int LEGACY_LIST_VERSION_CODE = 50020121;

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
        return proceed(chain, withStockCertificateTag(request));
    }

    private Object withStockCertificateTag(Object request) throws ReflectiveOperationException {
        String path = path(request);
        if (header(request, BuildTag.HEADER) == null && !Endpoints.isApi(path)) {
            return request;
        }
        String tag = this.buildTag.next();
        Object builder = Reflect.call(request, "newBuilder");
        setHeader(builder, BuildTag.HEADER, tag);
        String clientInfo = header(request, INFO_HEADER);
        if (clientInfo != null) {
            String rewritten = this.clientIdentity.rewrite(clientInfo);
            if (Endpoints.isResourcePosition(path)) {
                rewritten = withField(rewritten, CARRIER_FIELD, DIRECT_FILE_CARRIER);
            } else if (Endpoints.isLegacyResourceList(path)) {
                rewritten = withField(rewritten, VERSION_CODE_FIELD, LEGACY_LIST_VERSION_CODE);
            }
            setHeader(builder, INFO_HEADER, BuildTag.addTo(rewritten, tag));
        }
        return Reflect.call(builder, "build");
    }

    private static boolean carriesUpgradeNotice(Object request, Object response) throws ReflectiveOperationException {
        String path = path(request);
        if (header(request, INFO_HEADER) == null || !Endpoints.limitsStreamsByLocation(path)
                || Endpoints.isLegacyResourceList(path) || Reflect.call(response, "body") == null) {
            return false;
        }
        Object peeked = Reflect.call(response, "peekBody", new Class<?>[] { long.class }, PEEKED_BYTES);
        return Endpoints.carriesUpgradeNotice((String) Reflect.call(peeked, "string"));
    }

    private static String withField(String clientInfo, String field, Object value) {
        try {
            return new JSONObject(clientInfo).put(field, value).toString();
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "client info " + field + " not set");
            return clientInfo;
        }
    }

    private static String header(Object request, String name) throws ReflectiveOperationException {
        return (String) Reflect.call(request, "header", new Class<?>[] { String.class }, name);
    }

    private static void setHeader(Object builder, String name, String value) throws ReflectiveOperationException {
        Reflect.call(builder, "header", new Class<?>[] { String.class, String.class }, name, value);
    }

}
