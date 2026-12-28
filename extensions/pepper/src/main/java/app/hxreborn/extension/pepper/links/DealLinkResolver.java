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
package app.hxreborn.extension.pepper.links;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

public final class DealLinkResolver {

    private static final String LOG_TAG = "hxPepper";

    private static final String BROWSER_CONTENT_TYPE = "text/html";

    private static final int MAX_REDIRECTS = 3;

    private static final int TIMEOUT_MS = 5000;

    private DealLinkResolver() {
    }

    public static boolean openDirectly(Context context, Uri uri, String domains) {
        final String visitUrl = uri.toString();
        if (!DealLinkUrl.isVisitLink(visitUrl, domains)) {
            return false;
        }
        final Handler mainThread = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            final String merchantUrl = resolveMerchantUrl(visitUrl, domains);
            mainThread.post(() -> open(context, (merchantUrl != null) ? merchantUrl : visitUrl, visitUrl));
        }, "hxDealLink").start();
        return true;
    }

    private static String resolveMerchantUrl(String visitUrl, String domains) {
        String current = visitUrl;
        for (int redirect = 0; redirect < MAX_REDIRECTS; redirect++) {
            final String next = redirectTarget(current);
            if (next == null) {
                return null;
            }
            final String embedded = DealLinkUrl.embeddedMerchantUrl(next);
            if (embedded != null) {
                return DealLinkUrl.withoutAffiliateParameters(embedded);
            }
            if (!DealLinkUrl.isFirstParty(next, domains)) {
                return DealLinkUrl.withoutAffiliateParameters(next);
            }
            current = next;
        }
        return null;
    }

    private static String redirectTarget(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            final int status = connection.getResponseCode();
            final String location = connection.getHeaderField("Location");
            if (status < 300 || status > 399 || location == null) {
                Log.w(LOG_TAG, "Deal link lookup returned HTTP " + status + " without a redirect target");
                return null;
            }
            final String target = new URL(new URL(url), location).toString();
            return target.startsWith("http") ? target : null;
        } catch (IOException ex) {
            Log.w(LOG_TAG, "Deal link redirect lookup failed", ex);
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static void open(Context context, String destination, String original) {
        try {
            start(context, destination);
        } catch (ActivityNotFoundException ex) {
            Log.w(LOG_TAG, "No browser opened the resolved deal link", ex);
            if (!destination.equals(original)) {
                open(context, original, original);
            }
        }
    }

    private static void start(Context context, String url) {
        context.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(Uri.parse(url), BROWSER_CONTENT_TYPE));
    }

}
