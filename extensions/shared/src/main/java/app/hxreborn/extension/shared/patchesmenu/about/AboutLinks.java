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
package app.hxreborn.extension.shared.patchesmenu.about;

import java.util.regex.Pattern;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import app.hxreborn.extension.shared.patchesmenu.SettingsRows;

final class AboutLinks {

    static final String AUTHOR_URL = "https://github.com/hxreborn";

    static final String GITHUB_URL = AUTHOR_URL + "/morphe-patches";

    static final String CHANGELOG_URL = "https://github.com/hxreborn/morphe-patches/releases";

    static final String KOFI_URL = "https://ko-fi.com/hxreborn";

    static final String TRANSLATIONS_URL = GITHUB_URL + "/tree/dev/patches/src/main/resources/addresources";

    static final String MANAGER_PACKAGE = "app.morphe.manager";

    static final String ADD_SOURCE_URL = "https://morphe.software/add-source?github=hxreborn/morphe-patches";

    private static final Pattern COMMIT_SHA = Pattern.compile("^[0-9a-f]{7,40}$");

    private AboutLinks() {
    }

    static String commitUrl(String sha) {
        if (sha == null || !COMMIT_SHA.matcher(sha).matches()) {
            return null;
        }
        return GITHUB_URL + "/commit/" + sha;
    }

    static void openUrl(Context context, String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Log.w(SettingsRows.LOG_TAG, "No app can open the link", ex);
        }
    }

    static void openManager(Context context) {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(MANAGER_PACKAGE);
        if (intent == null) {
            Log.w(SettingsRows.LOG_TAG, "Morphe Manager is not installed");
            openUrl(context, ADD_SOURCE_URL);
            return;
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException ex) {
            Log.w(SettingsRows.LOG_TAG, "Morphe Manager could not be opened", ex);
            openUrl(context, ADD_SOURCE_URL);
        }
    }

}
