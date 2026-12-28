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

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.util.Log;
import android.webkit.URLUtil;

final class DefaultBrowser {

    private static final String BROWSER_CHOOSER_PACKAGE = "android";

    private DefaultBrowser() {
    }

    static boolean isInstalled(Context context) {
        return browserPackage(context) != null;
    }

    static boolean open(Context context, String url) {
        final String browser = browserPackage(context);
        if (browser == null || !URLUtil.isNetworkUrl(url)) {
            return false;
        }
        final Intent page = new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE);
        if (!BROWSER_CHOOSER_PACKAGE.equals(browser)) {
            page.setPackage(browser);
        }
        try {
            context.startActivity(page);
            return true;
        } catch (ActivityNotFoundException ex) {
            Log.w(SourceOpener.LOG_TAG, "The default browser did not accept the article link", ex);
            return false;
        }
    }

    private static String browserPackage(Context context) {
        final Intent anyPage = new Intent(Intent.ACTION_VIEW, Uri.fromParts("http", "", null))
            .addCategory(Intent.CATEGORY_BROWSABLE);
        final ResolveInfo browser = context.getPackageManager()
            .resolveActivity(anyPage, PackageManager.MATCH_DEFAULT_ONLY);
        return (browser != null) ? browser.activityInfo.packageName : null;
    }

}
