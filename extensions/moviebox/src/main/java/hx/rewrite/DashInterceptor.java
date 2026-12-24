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
package hx.rewrite;

import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import android.net.Uri;
import android.util.Log;
import hx.ads.PromotionRewriter;
import hx.okhttp.ChainInterceptor;
import hx.playback.PlayInfoRewriter;
import hx.playback.ResourceListRewriter;
import hx.premium.MemberInfoRewriter;
import hx.source.Endpoints;
import hx.source.MovieBoxSource;
import hx.source.PlayAnswer;
import hx.source.SignedResource;
import hx.tabs.HomeTabs;
import hx.util.Logs;
import hx.util.PlayBudget;
import hx.util.Reflect;

public final class DashInterceptor extends ChainInterceptor {

    private static final String RESPONSE_BODY = "okhttp3.ResponseBody";

    private static final String MEDIA_TYPE = "okhttp3.MediaType";

    private final ClassLoader loader;

    private final MovieBoxSource source;

    private final boolean routeDownloads;

    private final Set<String> hiddenHomeTabs;

    private final boolean premiumUnlocked;

    public DashInterceptor(ClassLoader loader, MovieBoxSource source, boolean routeDownloads,
            Set<String> hiddenHomeTabs, boolean premiumUnlocked) {
        super("MovieBoxDashInterceptor", "MovieBox interceptor failed");
        this.loader = loader;
        this.source = source;
        this.routeDownloads = routeDownloads;
        this.hiddenHomeTabs = hiddenHomeTabs;
        this.premiumUnlocked = premiumUnlocked;
    }

    @Override
    protected Object intercept(Object chain) throws ReflectiveOperationException {
        Object request = request(chain);
        Object requestUrl = Reflect.call(request, "url");
        String url = String.valueOf(requestUrl);
        String path = (String) Reflect.call(requestUrl, "encodedPath");
        Endpoint endpoint = classify(path);
        if (endpoint != Endpoint.PLAY_INFO) {
            Object response = proceed(chain, request);
            return (endpoint != Endpoint.OTHER) ? rewriteResponse(endpoint, url, response) : response;
        }
        try {
            Object response = proceed(chain, request);
            PlayBudget.startIfAbsent();
            return rewriteResponse(endpoint, url, response);
        } finally {
            PlayBudget.end();
        }
    }

    private Object rewriteResponse(Endpoint endpoint, String url, Object response) throws ReflectiveOperationException {
        Object body = Reflect.call(response, "body");
        if (body == null) {
            return response;
        }
        boolean successful = (Boolean) Reflect.call(response, "isSuccessful");
        if (!successful && (endpoint != Endpoint.PLAY_INFO || !this.premiumUnlocked || isUnauthorized(response))) {
            return response;
        }
        byte[] bytes = (byte[]) Reflect.call(body, "bytes");
        byte[] rewritten = rewriteOrKeep(endpoint, url, response, bytes);
        Object answered = (successful || rewritten == bytes) ? response : withStatusOk(response);
        return withBody(answered, body, rewritten);
    }

    private static boolean isUnauthorized(Object response) throws ReflectiveOperationException {
        return (Integer) Reflect.call(response, "code") == HttpURLConnection.HTTP_UNAUTHORIZED;
    }

    private Endpoint classify(String path) {
        if (Endpoints.isPlayInfo(path)) {
            return Endpoint.PLAY_INFO;
        }
        if (Endpoints.isResourceList(path)) {
            return Endpoint.RESOURCE_LIST;
        }
        if (this.premiumUnlocked && path.contains(Endpoints.OPERATING_PAGE)) {
            return Endpoint.OPERATING_PAGE;
        }
        if (this.premiumUnlocked && path.contains(Endpoints.SKU_PROMOTION)) {
            return Endpoint.SKU_PROMOTION;
        }
        boolean appTab = !this.hiddenHomeTabs.isEmpty() && path.contains(Endpoints.APP_TAB);
        boolean memberInfo = this.premiumUnlocked
                && (path.contains(Endpoints.USER_PROFILE) || path.contains(Endpoints.MEMBER_DETAIL));
        if (!appTab && !memberInfo) {
            return Endpoint.OTHER;
        }
        return path.contains(Endpoints.APP_TAB) ? Endpoint.APP_TAB : Endpoint.MEMBER_INFO;
    }

    private byte[] rewriteOrKeep(Endpoint endpoint, String url, Object response, byte[] bytes) {
        try {
            return rewriteBody(endpoint, url, response, bytes);
        } catch (Throwable ex) {
            Log.e(Logs.TAG, Uri.parse(url).getPath() + " not rewritten", ex);
            return bytes;
        }
    }

    private byte[] rewriteBody(Endpoint endpoint, String url, Object response, byte[] bytes)
            throws ReflectiveOperationException {
        String text = new String(bytes, StandardCharsets.UTF_8);
        String rewritten = rewriteText(endpoint, url, response, text);
        return rewritten.equals(text) ? bytes : rewritten.getBytes(StandardCharsets.UTF_8);
    }

    @SuppressWarnings("EnhancedSwitchMigration")
    private String rewriteText(Endpoint endpoint, String url, Object response, String text)
            throws ReflectiveOperationException {
        switch (endpoint) {
            case PLAY_INFO:
                return rewritePlayInfo(url, response, text);
            case RESOURCE_LIST:
                return this.routeDownloads ? ResourceListRewriter.rewrite(this.source.withDirectFileSizes(text)) : text;
            case APP_TAB:
                return HomeTabs.withoutTabs(text, this.hiddenHomeTabs);
            case MEMBER_INFO:
                return MemberInfoRewriter.rewrite(text);
            case OPERATING_PAGE:
                return PromotionRewriter.withoutFeedPromotions(text);
            case SKU_PROMOTION:
                return PromotionRewriter.withoutSkuPromotion(text);
            default:
                throw new IllegalArgumentException("no rewrite for " + endpoint);
        }
    }

    private String rewritePlayInfo(String url, Object response, String text) throws ReflectiveOperationException {
        Uri requested = Uri.parse(url);
        String playInfo = withUnpacedCdn(requested, text);
        String subjectId = requested.getQueryParameter("subjectId");
        int season = MovieBoxSource.queryInt(requested, "se");
        int episode = MovieBoxSource.queryInt(requested, "ep");
        String apiHost = urlOf(Reflect.call(response, "request")).getHost();
        PlayAnswer answer = PlayAnswer.unlimited(playInfo, subjectId, season, episode);
        PlayAnswer limited = this.premiumUnlocked ? this.source.findLimit(answer) : answer;
        long reservedMs = limited.shortened ? PlayBudget.TV_RESERVE_MS : 0;
        String direct = (SignedResource.fromPlayInfo(playInfo) == null)
                ? this.source.directFilePlayInfo(limited, reservedMs)
                : this.source.directFilePlayInfoBeyond(limited, reservedMs);
        if (direct == null) {
            direct = this.source.tvPlayInfoLongerThan(limited);
        }
        if (direct != null) {
            Log.i(Logs.TAG, "play-info " + subjectId + "/" + season + "/" + episode + ": app API host " + apiHost);
            return direct;
        }
        if (limited.shortened) {
            Log.w(Logs.TAG, limited.describeRoutes());
        }
        playInfo = limited.playInfoWithPlayableHeights();
        this.source.observePlayInfo(url, playInfo, apiHost);
        return this.routeDownloads ? PlayInfoRewriter.rewrite(playInfo, subjectId, season, episode)
                : PlayInfoRewriter.pointAtManifests(playInfo);
    }

    private String withUnpacedCdn(Uri requested, String playInfo) {
        if (!SignedResource.isEdgeCachePlayInfo(playInfo)) {
            return playInfo;
        }
        String replacement = this.source
            .fetchReplacementPlayInfo(requested.getEncodedPath() + "?" + requested.getEncodedQuery(), playInfo);
        return (replacement != null) ? replacement : playInfo;
    }

    private static Object withStatusOk(Object response) throws ReflectiveOperationException {
        Object builder = Reflect.call(response, "newBuilder");
        Reflect.call(builder, "code", new Class<?>[] { int.class }, HttpURLConnection.HTTP_OK);
        return Reflect.call(builder, "build");
    }

    private Object withBody(Object response, Object body, byte[] payload) throws ReflectiveOperationException {
        Object newBody = createResponseBody(Reflect.call(body, "contentType"), payload);
        Object builder = Reflect.call(response, "newBuilder");
        Class<?> bodyClass = Class.forName(RESPONSE_BODY, false, this.loader);
        Reflect.call(builder, "body", new Class<?>[] { bodyClass }, newBody);
        Reflect.call(builder, "removeHeader", new Class<?>[] { String.class }, "Content-Length");
        return Reflect.call(builder, "build");
    }

    private Object createResponseBody(Object mediaType, byte[] bytes) throws ReflectiveOperationException {
        Class<?> bodyClass = Class.forName(RESPONSE_BODY, false, this.loader);
        Class<?> mediaTypeClass = Class.forName(MEDIA_TYPE, false, this.loader);
        for (Method create : bodyClass.getMethods()) {
            Class<?>[] parameters = create.getParameterTypes();
            if (!"create".equals(create.getName()) || parameters.length != 2) {
                continue;
            }
            if (parameters[0] == mediaTypeClass && parameters[1] == byte[].class) {
                return create.invoke(null, mediaType, bytes);
            }
            if (parameters[0] == byte[].class && parameters[1] == mediaTypeClass) {
                return create.invoke(null, bytes, mediaType);
            }
        }
        throw new IllegalStateException("no ResponseBody.create(byte[], MediaType) overload");
    }

    private enum Endpoint {

        PLAY_INFO, RESOURCE_LIST, APP_TAB, MEMBER_INFO, OPERATING_PAGE, SKU_PROMOTION, OTHER

    }

}
