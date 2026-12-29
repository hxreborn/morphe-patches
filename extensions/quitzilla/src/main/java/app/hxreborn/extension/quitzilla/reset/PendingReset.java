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
package app.hxreborn.extension.quitzilla.reset;

import java.util.List;

import android.content.SharedPreferences;

final class PendingReset {

    private static final String CELEBRATED_GOAL_KEY = "last_celebrated_goal_";

    private final long timestamp;

    private final String celebratedGoalKey;

    private final long celebratedGoal;

    PendingReset(DiaryEntry entry, Habit habit, SharedPreferences preferences) {
        this.timestamp = entry.patch_getTimestamp();
        this.celebratedGoalKey = CELEBRATED_GOAL_KEY + habit.patch_getId();
        this.celebratedGoal = preferences.getLong(this.celebratedGoalKey, 0);
    }

    DiaryEntry findSaved(List<?> entries) {
        for (Object candidate : entries) {
            final DiaryEntry entry = (DiaryEntry) candidate;
            if (entry.patch_getTimestamp() == this.timestamp) {
                return entry;
            }
        }
        return null;
    }

    void restoreCelebratedGoal(SharedPreferences preferences) {
        preferences.edit().putLong(this.celebratedGoalKey, this.celebratedGoal).apply();
    }

}
