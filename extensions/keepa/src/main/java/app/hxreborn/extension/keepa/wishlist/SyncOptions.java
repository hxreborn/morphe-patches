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

import android.content.Context;
import android.content.SharedPreferences;

import app.hxreborn.extension.keepa.PatchSettings;

final class SyncOptions {

    static final int DEFAULT_DROP_PERCENT = 10;

    private static final String DROP_PERCENT = "wishlist_drop_percent";

    private static final String REMOVE_DELETED = "wishlist_remove_deleted";

    private static final String SYNC_WEEKLY = "wishlist_sync_weekly";

    final int dropPercent;

    final boolean removeDeleted;

    SyncOptions(int dropPercent, boolean removeDeleted) {
        this.dropPercent = dropPercent;
        this.removeDeleted = removeDeleted;
    }

    static SyncOptions read(Context context) {
        SharedPreferences preferences = PatchSettings.preferences(context);
        return new SyncOptions(preferences.getInt(DROP_PERCENT, DEFAULT_DROP_PERCENT),
                preferences.getBoolean(REMOVE_DELETED, false));
    }

    static boolean syncsWeekly(Context context) {
        return PatchSettings.preferences(context).getBoolean(SYNC_WEEKLY, false);
    }

    static void saveSyncWeekly(Context context, boolean enabled) {
        PatchSettings.setEnabled(context, SYNC_WEEKLY, enabled);
    }

    static void saveDropPercent(Context context, int percent) {
        PatchSettings.preferences(context).edit().putInt(DROP_PERCENT, percent).apply();
    }

    static void saveRemoveDeleted(Context context, boolean enabled) {
        PatchSettings.preferences(context).edit().putBoolean(REMOVE_DELETED, enabled).apply();
    }

}
