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

package app.hxreborn.extension.shared.patchesmenu.update;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import android.content.Context;
import android.content.pm.PackageManager;

final class RepositoryFiles {

    static final long BYTES_PER_KIBIBYTE = 1024L;

    static final String WORKER_NAME = "hxPatchesUpdate";

    static final String BUNDLE_PATH = "/patches-bundle.json";

    static final String CHANGELOG_PATH = "/CHANGELOG.md";

    static final long REQUEST_DEADLINE_MS = 30_000L;

    static final long BUNDLE_LIMIT_BYTES = 64L * BYTES_PER_KIBIBYTE;

    static final long CHANGELOG_LIMIT_BYTES = 2L * BYTES_PER_KIBIBYTE * BYTES_PER_KIBIBYTE;

    static final List<String> BUNDLE_CONTENT_TYPES = List.of("text/plain", "application/json");

    static final List<String> CHANGELOG_CONTENT_TYPES = List.of("text/plain", "text/markdown");

    static final Transport TRANSPORT = new HttpsTransport();

    static final CheckClock CLOCK = new DeviceClock();

    static final Executor BACKGROUND = Executors.newSingleThreadExecutor((task) -> {
        Thread thread = new Thread(task, WORKER_NAME);
        thread.setDaemon(true);
        return thread;
    });

    private static final String BASE_URL = "https://raw.githubusercontent.com/hxreborn/morphe-patches/";

    private static final String INTERNET_PERMISSION = "android.permission.INTERNET";

    private static final int HTTP_FORBIDDEN = 403;

    private static final int HTTP_TOO_MANY_REQUESTS = 429;

    private RepositoryFiles() {
    }

    static String url(String channel, String path) {
        return BASE_URL + channel + path;
    }

    static boolean hasInternetPermission(Context context) {
        return context.checkSelfPermission(INTERNET_PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    static boolean hasContentType(TransportResponse response, List<String> accepted) {
        if (response.contentType == null) {
            return false;
        }
        String type = response.contentType.toLowerCase(Locale.ROOT);
        for (String prefix : accepted) {
            if (type.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    static long retryAfter(TransportResponse response) {
        if (response.status == HTTP_FORBIDDEN || response.status == HTTP_TOO_MANY_REQUESTS) {
            return response.retryAfterSeconds;
        }
        return TransportResponse.NO_RETRY_AFTER;
    }

}
