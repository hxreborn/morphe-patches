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
package app.hxreborn.extension.oneweather;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public final class PatchSettings {

    public static final String LOG_TAG = "hxOneWeather";

    public static final String HIDE_SHORTS = "hide_shorts";

    public static final String HIDE_SPONSORED_STORIES = "hide_sponsored_stories";

    public static final String HIDE_WILDFIRE_CARDS = "hide_wildfire_cards";

    public static final String HIDE_SKYLA = "hide_skyla";

    public static final String HIDE_NEWS_TAB = "hide_news_tab";

    public static final String HIDE_RATING_AND_WIDGET_PROMPTS = "hide_rating_and_widget_prompts";

    public static final String HIDDEN_TODAY_CARDS = "hidden_today_cards";

    static final String PREFERENCES_NAME = "hx_oneweather_patches";

    private PatchSettings() {
    }

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(String key) {
        Context context = application();
        return (context != null) ? isEnabled(context, key) : isOnByDefault(key);
    }

    public static boolean isEnabled(Context context, String key) {
        return preferences(context).getBoolean(key, isOnByDefault(key));
    }

    private static boolean isOnByDefault(String key) {
        return !HIDE_WILDFIRE_CARDS.equals(key);
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setEnabled(Context context, String key, boolean enabled) {
        return preferences(context).edit().putBoolean(key, enabled).commit();
    }

    public static Set<String> hiddenTodayCards() {
        Context context = application();
        return (context != null) ? hiddenTodayCards(context) : Collections.emptySet();
    }

    public static HashSet<String> hiddenTodayCards(Context context) {
        return new HashSet<>(preferences(context).getStringSet(HIDDEN_TODAY_CARDS, Collections.emptySet()));
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setHiddenTodayCards(Context context, Set<String> cards) {
        return preferences(context).edit().putStringSet(HIDDEN_TODAY_CARDS, new HashSet<>(cards)).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static boolean resetToDefaults(Context context) {
        return preferences(context).edit().clear().commit();
    }

    @SuppressLint({ "PrivateApi", "DiscouragedPrivateApi" })
    private static Context application() {
        try {
            return (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        } catch (ReflectiveOperationException ex) {
            Log.w(LOG_TAG, "ActivityThread.currentApplication failed", ex);
            return null;
        }
    }

}
