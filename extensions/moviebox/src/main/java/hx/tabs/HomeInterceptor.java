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
package hx.tabs;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import hx.okhttp.ChainInterceptor;
import hx.okhttp.ResponseBodies;
import hx.source.Endpoints;
import hx.util.Logs;
import hx.util.Reflect;
import org.json.JSONException;

public final class HomeInterceptor extends ChainInterceptor {

    static final String TV_CHANNEL_TAB_ID = "42";

    private static final String TRENDING_REQUEST_TAB_ID = "0";

    private static final String TAB_PARAMETER = "tabId";

    private static final String PAGE_PARAMETER = "pageNum";

    private static final String VERSION_PARAMETER = "version";

    private static final String ANY_VERSION = "";

    private static final int MAX_SKIPPED_PAGES = 10;

    private final Context context;

    private final HomeCatalog catalog;

    private final ResponseBodies bodies;

    private final Map<String, Integer> skippedPages = new ConcurrentHashMap<>();

    public HomeInterceptor(ClassLoader loader, Context context) {
        super("MovieBoxHomeInterceptor", "MovieBox home interceptor failed");
        this.context = context;
        this.catalog = new HomeCatalog(context);
        this.bodies = new ResponseBodies(loader);
    }

    @Override
    protected Object intercept(Object chain) throws ReflectiveOperationException {
        Object request = request(chain);
        String path = path(request);
        if (path.contains(Endpoints.APP_TAB)) {
            return withoutHiddenTabs(proceed(chain, request));
        }
        return Endpoints.isHomeRows(path) ? proceedWithRows(chain, request) : proceed(chain, request);
    }

    private Object withoutHiddenTabs(Object response) throws ReflectiveOperationException {
        Object body = successfulBodyOrNull(response);
        if (body == null) {
            return response;
        }
        byte[] received = (byte[]) Reflect.call(body, "bytes");
        String text = new String(received, StandardCharsets.UTF_8);
        String rewritten = HomeTabs.recordAndHide(text, this.catalog, HiddenHomeItems.categories(this.context),
                HiddenHomeItems.bottomTabs(this.context));
        return this.bodies.replace(response, body,
                rewritten.equals(text) ? received : rewritten.getBytes(StandardCharsets.UTF_8));
    }

    private Object proceedWithRows(Object chain, Object request) throws ReflectiveOperationException {
        Uri url = urlOf(request);
        String tabId = tabIdOf(url);
        int page = pageOf(url);
        HomeRowsFilter filter = new HomeRowsFilter(HiddenHomeItems.savedRows(this.context));
        Integer skippedBefore = (page == HomeRowsFilter.FIRST_PAGE) ? null : this.skippedPages.get(tabId);
        int skipped = (skippedBefore != null) ? skippedBefore : 0;
        boolean paged = url.getQueryParameter(PAGE_PARAMETER) != null;
        String version = url.getQueryParameter(VERSION_PARAMETER);
        if (version != null && (!filter.isEmpty() || HiddenHomeItems.hasVersionMark(version)
                || !this.catalog.isRecorded(tabId, page))) {
            version = ANY_VERSION;
        }
        Object response = proceed(chain, withPageAndVersion(request, url, page + skipped, version));
        for (int attempt = 0;; attempt++) {
            Object body = successfulBodyOrNull(response);
            if (body == null) {
                return response;
            }
            byte[] received = (byte[]) Reflect.call(body, "bytes");
            HomeRowsPage parsed = readPageOrNull(received, tabId, page, filter);
            if (parsed == null) {
                return this.bodies.replace(response, body, received);
            }
            boolean notModified = parsed.rows.isEmpty() && version != null && !version.isEmpty();
            if (!notModified) {
                this.catalog.recordRows(tabId, page + skipped, !parsed.hasMore, parsed.rows);
            }
            if (!parsed.everyRowHidden || !parsed.hasMore || !paged || attempt == MAX_SKIPPED_PAGES) {
                this.skippedPages.put(tabId, skipped);
                return this.bodies.replace(response, body,
                        filter.isEmpty() ? received : parsed.body.getBytes(StandardCharsets.UTF_8));
            }
            skipped++;
            response = proceed(chain, withPageAndVersion(request, url, page + skipped, ANY_VERSION));
        }
    }

    private static HomeRowsPage readPageOrNull(byte[] received, String tabId, int page, HomeRowsFilter filter) {
        try {
            return new HomeRowsPage(new String(received, StandardCharsets.UTF_8), tabId, page, filter);
        } catch (JSONException | RuntimeException ex) {
            Log.w(Logs.TAG, "home rows of category " + tabId + " not read, showing every row");
            return null;
        }
    }

    private static Object successfulBodyOrNull(Object response) throws ReflectiveOperationException {
        return isSuccessful(response) ? Reflect.call(response, "body") : null;
    }

    private static String tabIdOf(Uri url) {
        String tabId = url.getQueryParameter(TAB_PARAMETER);
        if (tabId == null) {
            return TV_CHANNEL_TAB_ID;
        }
        return TRENDING_REQUEST_TAB_ID.equals(tabId) ? HomeRowsFilter.TRENDING_TAB_ID : tabId;
    }

    private static int pageOf(Uri url) {
        String page = url.getQueryParameter(PAGE_PARAMETER);
        try {
            return (page != null) ? Integer.parseInt(page) : HomeRowsFilter.FIRST_PAGE;
        } catch (NumberFormatException ex) {
            Log.w(Logs.TAG, "home page number not read, using the first page");
            return HomeRowsFilter.FIRST_PAGE;
        }
    }

    private static Object withPageAndVersion(Object request, Uri url, int page, String version)
            throws ReflectiveOperationException {
        Uri.Builder changed = url.buildUpon().clearQuery();
        for (String name : url.getQueryParameterNames()) {
            String value = url.getQueryParameter(name);
            if (PAGE_PARAMETER.equals(name)) {
                value = String.valueOf(page);
            } else if (VERSION_PARAMETER.equals(name)) {
                value = version;
            }
            changed.appendQueryParameter(name, value);
        }
        String changedUrl = changed.build().toString();
        if (changedUrl.equals(url.toString())) {
            return request;
        }
        Object builder = Reflect.call(request, "newBuilder");
        Reflect.call(builder, "url", new Class<?>[] { String.class }, changedUrl);
        return Reflect.call(builder, "build");
    }

}
