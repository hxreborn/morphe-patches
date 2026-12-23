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
package app.hxreborn.extension.protonvpn.splittunneling;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import android.text.TextUtils;
import android.util.Log;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;

final class SplitTunnelingRuleSettings {

    static final int UNKNOWN_MATCH_COUNT = -1;

    static final String CATEGORIES = "split_tunneling_rule_categories";

    private static final String VALUE_SEPARATOR = ",";

    private static final String KEYWORDS = "split_tunneling_rule_keywords";

    private static final String MATCH_COUNT = "split_tunneling_rule_match_count";

    private static final String MATCHES = "split_tunneling_rule_matches";

    private static final String CONFIGURATION_SEPARATOR = "\n";

    private SplitTunnelingRuleSettings() {

    }

    static Set<SplitTunnelingCategory> categories() {
        final Set<SplitTunnelingCategory> categories = EnumSet.noneOf(SplitTunnelingCategory.class);
        final List<String> ids = split(PatchSettings.getString(CATEGORIES, ""));
        for (SplitTunnelingCategory category : SplitTunnelingCategory.values()) {
            if (ids.contains(category.id)) {
                categories.add(category);
            }
        }
        return categories;
    }

    static void saveCategories(Set<SplitTunnelingCategory> categories) {
        final StringBuilder ids = new StringBuilder();
        for (SplitTunnelingCategory category : categories) {
            if (ids.length() > 0) {
                ids.append(VALUE_SEPARATOR);
            }
            ids.append(category.id);
        }
        PatchSettings.setString(CATEGORIES, ids.toString());
    }

    static String keywordText() {
        return PatchSettings.getString(KEYWORDS, "");
    }

    static List<String> keywords() {
        return split(keywordText());
    }

    static void saveKeywordText(String text) {
        PatchSettings.setString(KEYWORDS, TextUtils.join(VALUE_SEPARATOR + " ", split(text)));
    }

    static int matchCount() {
        final String saved = PatchSettings.getString(MATCH_COUNT, "");
        if (saved.isEmpty()) {
            return UNKNOWN_MATCH_COUNT;
        }

        try {
            return Integer.parseInt(saved);
        } catch (NumberFormatException ex) {
            Log.w(VpnSettings.LOG_TAG, "Saved rule match count is not a number", ex);
            return UNKNOWN_MATCH_COUNT;
        }
    }

    static void saveMatchCount(int count) {
        PatchSettings.setString(MATCH_COUNT, (count == UNKNOWN_MATCH_COUNT) ? "" : String.valueOf(count));
    }

    static synchronized boolean matchesKnown() {
        return !isActive() || hasCurrentMatches();
    }

    static synchronized boolean hasCurrentMatches() {
        return PatchSettings.getString(MATCHES, "").startsWith(currentMatchesPrefix());
    }

    static synchronized List<String> matchedApps() {
        final String saved = PatchSettings.getString(MATCHES, "");
        final String prefix = currentMatchesPrefix();
        if (!saved.startsWith(prefix) || saved.length() == prefix.length()) {
            return Collections.emptyList();
        }
        return Arrays.asList(saved.substring(prefix.length()).split(VALUE_SEPARATOR));
    }

    static synchronized void saveMatches(Set<SplitTunnelingCategory> categories, List<String> keywords,
            List<SplitTunnelingApp> matches) {
        PatchSettings.setString(MATCHES, matchesPrefix(categories, keywords)
                + TextUtils.join(VALUE_SEPARATOR, SplitTunnelingApp.packageNames(matches)));
        saveMatchCount(matches.size());
    }

    static synchronized List<SplitTunnelingApp> saveMatchesIfCurrent(Set<SplitTunnelingCategory> categories,
            List<String> keywords, List<SplitTunnelingApp> apps) {
        final SplitTunnelingRuleMatcher matcher = new SplitTunnelingRuleMatcher(categories, keywords);
        if (!currentMatchesPrefix().equals(matchesPrefix(categories, keywords))) {
            return matcher.select(apps);
        }
        if (!SplitTunnelingApp.allFullyRead(apps) && !hasCurrentMatches()) {
            saveMatchCount(UNKNOWN_MATCH_COUNT);
            return matcher.select(apps);
        }
        final List<String> previousMatches = matchedApps();
        final List<SplitTunnelingApp> matches = new ArrayList<>();
        for (SplitTunnelingApp app : apps) {
            if (matcher.matches(app) || (!app.fullyRead && previousMatches.contains(app.packageName))) {
                matches.add(app);
            }
        }
        saveMatches(categories, keywords, matches);
        return matches;
    }

    private static String currentMatchesPrefix() {
        return matchesPrefix(categories(), keywords());
    }

    private static String matchesPrefix(Set<SplitTunnelingCategory> categories, List<String> keywords) {
        return SplitTunnelingRules.KEYWORD_CACHE_SCHEMA + CONFIGURATION_SEPARATOR
                + ruleConfiguration(categories, keywords) + CONFIGURATION_SEPARATOR;
    }

    private static String ruleConfiguration(Set<SplitTunnelingCategory> categories, List<String> keywords) {
        final List<String> categoryIds = new ArrayList<>();
        for (SplitTunnelingCategory category : SplitTunnelingCategory.values()) {
            if (categories.contains(category)) {
                categoryIds.add(category.id);
            }
        }
        return TextUtils.join(VALUE_SEPARATOR, categoryIds) + CONFIGURATION_SEPARATOR
                + TextUtils.join(VALUE_SEPARATOR, keywords);
    }

    static boolean isActive() {
        return !categories().isEmpty() || !keywords().isEmpty();
    }

    static List<String> split(String text) {
        if (text == null) {
            return Collections.emptyList();
        }

        final List<String> values = new ArrayList<>();
        for (String value : text.split("[,\\n]")) {
            final String trimmed = value.trim().toLowerCase(Locale.ROOT);
            if (!trimmed.isEmpty() && !values.contains(trimmed)) {
                values.add(trimmed);
            }
        }
        return values;
    }

}
