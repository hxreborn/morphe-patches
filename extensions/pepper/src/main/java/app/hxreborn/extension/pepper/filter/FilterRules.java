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
package app.hxreborn.extension.pepper.filter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import android.content.SharedPreferences;
import android.text.TextUtils;

final class FilterRules {

    static final String KEY_PREFIX = "filter_";

    static final String KEYWORDS = "filter_keywords";

    static final String STORES = "filter_stores";

    static final String MEMBERS = "filter_members";

    static final String CATEGORIES = "filter_categories";

    static final String MAX_PRICE = "filter_max_price";

    static final String MIN_TEMPERATURE = "filter_min_temperature";

    static final String HIDE_EXPIRED = "filter_hide_expired";

    static final String ONLINE_ONLY = "filter_online_only";

    static final FilterRules NONE = new FilterRules(Collections.emptyList(), Collections.emptyList(),
            Collections.emptyList(), Collections.emptyList(), null, null, false, false);

    private static final String ENTRY_SEPARATOR = "\n";

    private final List<String> keywords;

    private final List<String> stores;

    private final List<String> members;

    private final List<String> categories;

    private final Double maxPrice;

    private final Integer minTemperature;

    private final boolean hideExpired;

    private final boolean onlineOnly;

    private FilterRules(List<String> keywords, List<String> stores, List<String> members, List<String> categories,
            Double maxPrice, Integer minTemperature, boolean hideExpired, boolean onlineOnly) {
        this.keywords = keywords;
        this.stores = stores;
        this.members = members;
        this.categories = categories;
        this.maxPrice = maxPrice;
        this.minTemperature = minTemperature;
        this.hideExpired = hideExpired;
        this.onlineOnly = onlineOnly;
    }

    static FilterRules read(SharedPreferences preferences) {
        return new FilterRules(normalized(entries(preferences, KEYWORDS)), normalized(entries(preferences, STORES)),
                normalized(entries(preferences, MEMBERS)), normalized(entries(preferences, CATEGORIES)),
                maxPrice(preferences), minTemperature(preferences), preferences.getBoolean(HIDE_EXPIRED, false),
                preferences.getBoolean(ONLINE_ONLY, false));
    }

    static List<String> entries(SharedPreferences preferences, String key) {
        String stored = preferences.getString(key, "");
        List<String> entries = new ArrayList<>();
        for (String entry : stored.split(ENTRY_SEPARATOR)) {
            if (!entry.isEmpty()) {
                entries.add(entry);
            }
        }
        return entries;
    }

    static boolean saveEntries(SharedPreferences preferences, String key, List<String> entries) {
        SharedPreferences.Editor editor = preferences.edit();
        if (entries.isEmpty()) {
            editor.remove(key);
        } else {
            editor.putString(key, TextUtils.join(ENTRY_SEPARATOR, entries));
        }
        return editor.commit();
    }

    static Double maxPrice(SharedPreferences preferences) {
        String stored = preferences.getString(MAX_PRICE, null);
        return (stored != null) ? Double.valueOf(stored) : null;
    }

    static Integer minTemperature(SharedPreferences preferences) {
        return preferences.contains(MIN_TEMPERATURE) ? preferences.getInt(MIN_TEMPERATURE, 0) : null;
    }

    int count() {
        return this.keywords.size() + this.stores.size() + this.members.size() + this.categories.size()
                + countIf(this.maxPrice != null) + countIf(this.minTemperature != null) + countIf(this.hideExpired)
                + countIf(this.onlineOnly);
    }

    boolean isEmpty() {
        return count() == 0;
    }

    boolean hides(ListedThread thread) {
        if (containsAny(lowerCase(thread.title), this.keywords) || this.members.contains(lowerCase(thread.poster))) {
            return true;
        }
        if (thread.discussion) {
            return false;
        }
        return this.stores.contains(lowerCase(thread.store)) || this.categories.contains(lowerCase(thread.category))
                || (this.maxPrice != null && thread.price != null && thread.price > this.maxPrice)
                || (this.minTemperature != null && thread.temperature != null
                        && thread.temperature < this.minTemperature)
                || (this.hideExpired && thread.expired) || (this.onlineOnly && thread.local);
    }

    private static int countIf(boolean condition) {
        return condition ? 1 : 0;
    }

    private static boolean containsAny(String text, List<String> keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private static List<String> normalized(List<String> entries) {
        List<String> normalized = new ArrayList<>(entries.size());
        for (String entry : entries) {
            String trimmed = entry.trim();
            if (!trimmed.isEmpty()) {
                normalized.add(lowerCase(trimmed));
            }
        }
        return normalized;
    }

    private static String lowerCase(String text) {
        return (text != null) ? text.toLowerCase(Locale.ROOT) : "";
    }

}
