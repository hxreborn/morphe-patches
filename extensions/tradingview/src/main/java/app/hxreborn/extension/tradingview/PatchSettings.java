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
package app.hxreborn.extension.tradingview;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

final class PatchSettings {

    static final String LOG_TAG = "hxTradingView";

    static final String PREFERENCES_NAME = "hx_tradingview_patches";

    static final String HIDE_COMMUNITY_TAB = "hide_community_tab";

    static final String HIDE_BROKER_UI = "hide_broker_ui";

    static final String HIDE_REFER_FRIEND = "hide_refer_friend";

    static final String HIDE_RATE_US = "hide_rate_us";

    static final String HIDE_MINDS_IDEAS_TABS = "hide_minds_ideas_tabs";

    private PatchSettings() {
    }

    static boolean isCommunityTabHidden(Context context) {
        return isEnabled(context, HIDE_COMMUNITY_TAB);
    }

    static boolean isEnabled(Context context, String key) {
        return preferences(context).getBoolean(key, true);
    }

    @SuppressLint("ApplySharedPref")
    static void setEnabled(Context context, String key, boolean enabled) {
        preferences(context).edit().putBoolean(key, enabled).commit();
    }

    @SuppressLint("ApplySharedPref")
    static void resetToDefaults(Context context) {
        preferences(context).edit().clear().commit();
    }

    @SuppressLint({ "PrivateApi", "DiscouragedPrivateApi" })
    static Context application() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        } catch (ReflectiveOperationException ex) {
            Log.w(LOG_TAG, "ActivityThread.currentApplication failed", ex);
            return null;
        }
    }

    static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

}
