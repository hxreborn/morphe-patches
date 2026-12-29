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
import java.util.Collection;
import java.util.List;

import app.hxreborn.extension.duolingo.PatchSettings;

@SuppressWarnings("unused")
public final class SessionEndScreens {

    private static final int FIRST_STREAK_DAY = 1;

    private static volatile Object streakStore;

    private SessionEndScreens() {
    }

    public static void onStreakStoreCreated(Object store) {
        streakStore = store;
    }

    public static Collection<?> withoutStreakAndLeague(Collection<?> screens) {
        if (!PatchSettings.areStreakAndLeagueScreensSkipped()) {
            return screens;
        }
        Object store = streakStore;
        boolean streakScreenRequired = store == null || containsWeeklyChest(screens);
        List<Object> kept = new ArrayList<>(screens.size());
        for (Object screen : screens) {
            if (HostScreens.isStreakExtended(screen)) {
                if (streakScreenRequired || HostScreens.streakLength(screen) == FIRST_STREAK_DAY) {
                    kept.add(screen);
                } else {
                    HostScreens.recordStreakTime(store);
                }
            } else if (!HostScreens.isStreakOrLeague(screen)) {
                kept.add(screen);
            }
        }
        return kept;
    }

    private static boolean containsWeeklyChest(Collection<?> screens) {
        for (Object screen : screens) {
            if (HostScreens.isWeeklyChest(screen)) {
                return true;
            }
        }
        return false;
    }

}
