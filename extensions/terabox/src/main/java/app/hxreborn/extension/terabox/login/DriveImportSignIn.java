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
package app.hxreborn.extension.terabox.login;

import java.util.Set;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

@SuppressWarnings("unused")
public final class DriveImportSignIn extends WebViewClient {

    private static final String GOOGLE_DRIVE_PROVIDER = "googleDrive";

    private static final String CODE_PARAMETER = "code";

    private static final String ERROR_PARAMETER = "error";

    private static final String PROMPT_PARAMETER = "prompt";

    private final Activity activity;

    private final Uri redirect;

    private final Class<? extends Activity> redirectActivity;

    private final SignInWindow window;

    private boolean redirected;

    private DriveImportSignIn(Activity activity, Uri redirect, Class<? extends Activity> redirectActivity) {
        this.activity = activity;
        this.redirect = redirect;
        this.redirectActivity = redirectActivity;
        this.window = new SignInWindow(activity, browserUserAgent(activity));
        this.window.page().setWebViewClient(this);
    }

    public static boolean open(Activity activity, Uri signInPage, String provider,
            Class<? extends Activity> redirectActivity) {
        String redirect = signInPage.getQueryParameter("redirect_uri");
        if (!GOOGLE_DRIVE_PROVIDER.equals(provider) || redirect == null) {
            return false;
        }

        activity.runOnUiThread(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                new DriveImportSignIn(activity, Uri.parse(redirect), redirectActivity).start(signInPage);
            }
        });
        return true;
    }

    private void start(Uri signInPage) {
        this.window.page().loadUrl(withAccountChoice(signInPage).toString());
        this.window.show(() -> redirectTo(cancelled(this.redirect)));
    }

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        return request.isForMainFrame() && finishOnRedirect(request.getUrl());
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean shouldOverrideUrlLoading(WebView view, String url) {
        return finishOnRedirect(Uri.parse(url));
    }

    @Override
    public void onPageStarted(WebView view, String url, Bitmap favicon) {
        finishOnRedirect(Uri.parse(url));
    }

    private boolean finishOnRedirect(Uri uri) {
        if (!isRedirect(uri, this.redirect)) {
            return false;
        }
        redirectTo(uri);
        this.window.dismiss();
        return true;
    }

    private void redirectTo(Uri uri) {
        if (this.redirected) {
            return;
        }
        this.redirected = true;
        this.activity.startActivity(new Intent(Intent.ACTION_VIEW, uri, this.activity, this.redirectActivity));
    }

    static boolean isRedirect(Uri uri, Uri redirect) {
        if (!uri.isHierarchical() || !redirect.getScheme().equals(uri.getScheme())
                || !redirect.getHost().equals(uri.getHost())) {
            return false;
        }
        Set<String> parameters = uri.getQueryParameterNames();
        return parameters.contains(CODE_PARAMETER) || parameters.contains(ERROR_PARAMETER);
    }

    static Uri withAccountChoice(Uri signInPage) {
        Uri.Builder page = signInPage.buildUpon().clearQuery();
        for (String name : signInPage.getQueryParameterNames()) {
            if (!PROMPT_PARAMETER.equals(name)) {
                page.appendQueryParameter(name, signInPage.getQueryParameter(name));
            }
        }
        return page.appendQueryParameter(PROMPT_PARAMETER, "select_account consent").build();
    }

    private static Uri cancelled(Uri redirect) {
        return redirect.buildUpon().appendQueryParameter(ERROR_PARAMETER, "access_denied").build();
    }

    private static String browserUserAgent(Activity activity) {
        return WebSettings.getDefaultUserAgent(activity).replace("; wv", "").replaceFirst("Version/\\S+ ", "");
    }

}
