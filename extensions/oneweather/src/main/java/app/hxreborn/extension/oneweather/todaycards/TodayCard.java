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
package app.hxreborn.extension.oneweather.todaycards;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

import android.content.Context;

public enum TodayCard {

    MINUTE_CAST, WINTER_CAST, HOURLY_FORECAST, CURRENT_CONDITION, DAILY_FORECAST, AIR_QUALITY, ALLERGY_OUTLOOK,
    HURRICANE_TRACKER, RADAR, SUN_MOON, VIDEOS;

    private static final Set<TodayCard> CAPITALIZED_BY_HOST = EnumSet.of(HOURLY_FORECAST, DAILY_FORECAST, SUN_MOON);

    private static final String WORD_SEPARATOR = " ";

    static TodayCard forKey(String key) {
        for (TodayCard card : values()) {
            if (card.name().equals(key)) {
                return card;
            }
        }
        return null;
    }

    private static int titleResource(String key) {
        return 0;
    }

    public String title(Context context) {
        String title = context.getString(titleResource(name()));
        return CAPITALIZED_BY_HOST.contains(this) ? capitalizeWords(title) : title;
    }

    static String capitalizeWords(String text) {
        StringBuilder capitalized = new StringBuilder(text.length());
        for (String word : text.toLowerCase(Locale.getDefault()).split(WORD_SEPARATOR)) {
            if (word.isEmpty()) {
                continue;
            }
            if (capitalized.length() > 0) {
                capitalized.append(WORD_SEPARATOR);
            }
            capitalized.append(Character.toTitleCase(word.charAt(0))).append(word, 1, word.length());
        }
        return capitalized.toString();
    }

}
