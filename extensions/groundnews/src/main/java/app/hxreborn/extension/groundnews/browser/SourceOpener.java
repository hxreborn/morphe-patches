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
package app.hxreborn.extension.groundnews.browser;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.TextUtils;

@SuppressWarnings("unused")
public final class SourceOpener {

    static final String LOG_TAG = "hxGroundNews";

    private static final long DOUBLE_TAP_MS = 1000;

    private static long ignoreTapsUntil;

    private SourceOpener() {
    }

    public static boolean navigate(Object navController, int action, Bundle arguments, Activity activity) {
        open(activity, navController, SourceArticle.fromNavigation(arguments, HostSources.opensOutsideStory(activity)),
                () -> HostSources.navigateInApp(navController, action, arguments));
        return true;
    }

    public static void openArticlePage(Context context, Intent page, String coverage) {
        open(findActivity(context), null, SourceArticle.fromIntent(page, coverage), () -> context.startActivity(page));
    }

    public static boolean openUnlistedArticle(Context context, String sourceId, String url) {
        return (sourceId == null || TextUtils.getTrimmedLength(sourceId) == 0) && openUrl(context, url);
    }

    public static boolean openUrl(Context context, String url) {
        return ignoresTaps() || openInBrowser(context, url);
    }

    static boolean openInBrowser(Context context, String url) {
        final boolean opened = DefaultBrowser.open(context, url);
        if (opened) {
            ignoreTapsFor(DOUBLE_TAP_MS);
        }
        return opened;
    }

    static void acceptTaps() {
        ignoreTapsUntil = 0;
    }

    private static void open(Activity activity, Object navController, SourceArticle article, Runnable showInApp) {
        if (ignoresTaps()) {
            return;
        }
        if (activity == null || !DefaultBrowser.isInstalled(activity)) {
            showInApp.run();
            return;
        }
        ignoreTapsFor(SourceLookup.TIMEOUT_MS);
        new SourceLookup(activity, navController, article, showInApp).start();
    }

    private static boolean ignoresTaps() {
        return SystemClock.elapsedRealtime() < ignoreTapsUntil;
    }

    private static void ignoreTapsFor(long durationMs) {
        ignoreTapsUntil = SystemClock.elapsedRealtime() + durationMs;
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper && !(current instanceof Activity)) {
            current = ((ContextWrapper) current).getBaseContext();
        }
        return (current instanceof Activity) ? (Activity) current : null;
    }

}
