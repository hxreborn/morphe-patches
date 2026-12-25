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
package app.hxreborn.extension.keepa.wishlist;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.keepa.PatchSettings;
import app.hxreborn.extension.shared.streams.Streams;

final class WishlistReader extends WebViewClient implements ListReader {

    private static final String SCRIPT_ASSET = "hx_keepa/wishlist-read.js";

    private static final String PROGRESS_SCRIPT = "(()=>{const r=window.hxWishlistRead;"
            + "return r?{status:r.status,id:r.id,name:r.name,count:r.items.length,"
            + "items:r.status===\"running\"?[]:r.items}:{status:\"running\",count:0}})()";

    private static final String SIGN_IN_PATH = "/ap/";

    private static final long POLL_INTERVAL_MS = 300;

    private static final long IDLE_TIMEOUT_MS = 60_000;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable timeout = () -> finishUnreadable("no progress");

    private final Context context;

    private WebView page;

    private Wishlist list;

    private int products;

    private ReadListener listener;

    private boolean scriptStarted;

    WishlistReader(Context context) {
        this.context = context;
    }

    @Override
    @SuppressLint("SetJavaScriptEnabled")
    public void read(Wishlist wishlist, ReadListener readListener) {
        this.list = wishlist;
        this.listener = readListener;
        this.products = 0;
        this.scriptStarted = false;
        this.page = new WebView(this.context);
        this.page.getSettings().setJavaScriptEnabled(true);
        this.page.getSettings().setDomStorageEnabled(true);
        this.page.getSettings().setBlockNetworkImage(true);
        this.page.setWebViewClient(this);
        restartTimeout();
        this.page.loadUrl(this.list.readAddress());
    }

    @Override
    public void stop() {
        this.handler.removeCallbacksAndMessages(null);
        if (this.page != null) {
            this.page.destroy();
            this.page = null;
        }
    }

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        return AmazonSite.domainOf(request.getUrl().getHost()) == 0;
    }

    @Override
    public void onPageFinished(WebView view, String url) {
        if (this.page == null || this.scriptStarted) {
            return;
        }
        String path = Uri.parse(url).getPath();
        if (path != null && path.startsWith(SIGN_IN_PATH)) {
            finish(WishlistRead.refused(SyncStatus.AMAZON_SIGN_IN));
            return;
        }
        this.scriptStarted = true;
        try {
            this.page.evaluateJavascript(script(), (ignored) -> poll());
        } catch (IOException ex) {
            Log.e(PatchSettings.LOG_TAG, "Wishlist script is missing from the app", ex);
            finish(WishlistRead.refused(SyncStatus.LIST_UNREADABLE));
        }
    }

    @Override
    public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
        if (request.isForMainFrame()) {
            finishUnreadable("network error " + error.getErrorCode());
        }
    }

    @Override
    @TargetApi(Build.VERSION_CODES.O)
    public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
        finishUnreadable("the web page process ended");
        return true;
    }

    private void restartTimeout() {
        this.handler.removeCallbacks(this.timeout);
        this.handler.postDelayed(this.timeout, IDLE_TIMEOUT_MS);
    }

    private void poll() {
        if (this.page != null) {
            this.page.evaluateJavascript(PROGRESS_SCRIPT, this::onPolled);
        }
    }

    private void onPolled(String json) {
        if (this.page == null) {
            return;
        }
        try {
            JSONObject read = new JSONObject(json);
            if (WishlistRead.isRunning(read)) {
                int count = read.getInt("count");
                if (count != this.products) {
                    this.products = count;
                    restartTimeout();
                    this.listener.onProgress(count);
                }
                this.handler.postDelayed(this::poll, POLL_INTERVAL_MS);
            } else {
                finish(WishlistRead.fromJson(read, this.list.id));
            }
        } catch (JSONException ex) {
            finishUnreadable("malformed result");
        }
    }

    private void finishUnreadable(String reason) {
        Log.w(PatchSettings.LOG_TAG, "Wishlist page could not be read: " + reason);
        finish(WishlistRead.refused(SyncStatus.LIST_UNREADABLE));
    }

    private void finish(WishlistRead read) {
        if (this.page != null) {
            stop();
            this.listener.onRead(read);
        }
    }

    private String script() throws IOException {
        try (InputStream script = this.context.getAssets().open(SCRIPT_ASSET)) {
            return new String(Streams.readAll(script), StandardCharsets.UTF_8);
        }
    }

}
