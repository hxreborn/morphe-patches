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
package app.hxreborn.extension.duolingo.sessionend;

import java.util.ArrayList;
import java.util.List;

import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@SuppressWarnings("unused")
@Implements(HostScreens.class)
public final class FakeHostScreens {

    static final String LEAGUE_RANK = "LEADERBOARD_RANK_INCREASE_SMALL";

    static final String STREAK_HABIT = "STREAK_HABIT";

    static final String WEEKLY_CHEST = "PERFECT_WEEK_CHALLENGE_COMPLETE";

    private static final String STREAK_EXTENDED = "STREAK_EXTENDED:";

    static final List<Object> RECORDED_STORES = new ArrayList<>();

    static String streakExtended(int length) {
        return STREAK_EXTENDED + length;
    }

    @Implementation
    public static boolean isStreakOrLeague(Object screen) {
        return LEAGUE_RANK.equals(screen) || STREAK_HABIT.equals(screen);
    }

    @Implementation
    public static boolean isWeeklyChest(Object screen) {
        return WEEKLY_CHEST.equals(screen);
    }

    @Implementation
    public static boolean isStreakExtended(Object screen) {
        return ((String) screen).startsWith(STREAK_EXTENDED);
    }

    @Implementation
    public static int streakLength(Object streakExtended) {
        return Integer.parseInt(((String) streakExtended).substring(STREAK_EXTENDED.length()));
    }

    @Implementation
    public static void recordStreakTime(Object streakStore) {
        RECORDED_STORES.add(streakStore);
    }

}
