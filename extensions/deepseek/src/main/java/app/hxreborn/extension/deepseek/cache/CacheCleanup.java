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
package app.hxreborn.extension.deepseek.cache;

import java.io.File;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class CacheCleanup {

    private static final String THREAD_NAME = "hx-cache-cleanup";

    private CacheCleanup() {
    }

    public static void run(Context context) {
        if (PatchSettings.paused()) {
            return;
        }
        File cacheDir = context.getCacheDir();
        if (cacheDir == null) {
            return;
        }
        SharedPreferences preferences = context.getSharedPreferences(PatchSettings.PREFERENCES_NAME,
                Context.MODE_PRIVATE);
        Thread thread = new Thread(() -> cleanQuietly(preferences, cacheDir), THREAD_NAME);
        thread.setDaemon(true);
        thread.start();
    }

    private static void cleanQuietly(SharedPreferences preferences, File cacheDir) {
        try {
            cleanIfDue(preferences, cacheDir, System.currentTimeMillis());
        } catch (RuntimeException ex) {
            Log.w(PatchSettings.LOG_TAG, "Cache cleanup failed", ex);
        }
    }

    static boolean cleanIfDue(SharedPreferences preferences, File cacheDir, long now) {
        int days = CacheAge.normalize(preferences.getInt(PatchSettings.CACHE_CLEANUP_DAYS, CacheAge.DEFAULT_DAYS));
        if (days == CacheAge.OFF || !CacheAge.due(now, preferences.getLong(PatchSettings.CACHE_LAST_CLEANUP, 0))) {
            return false;
        }
        int deleted = StaleFiles.delete(cacheDir, CacheAge.cutoff(now, days));
        preferences.edit().putLong(PatchSettings.CACHE_LAST_CLEANUP, now).apply();
        Log.i(PatchSettings.LOG_TAG, "Cache cleanup removed " + deleted + " files");
        return true;
    }

}
