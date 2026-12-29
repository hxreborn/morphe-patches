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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.Arrays;
import java.util.Collections;

import android.app.Application;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class PendingResetTest {

    private static final long HABIT_ID = 3;

    private static final long RESET_AT = 1_798_000_000_123L;

    private static final long CELEBRATED_GOAL = 604_800_000L;

    private static final String CELEBRATED_GOAL_KEY = "last_celebrated_goal_3";

    private SharedPreferences preferences;

    @Before
    public void setUp() {
        final Application application = RuntimeEnvironment.getApplication();
        this.preferences = PreferenceManager.getDefaultSharedPreferences(application);
    }

    @After
    public void clearPreferences() {
        this.preferences.edit().clear().commit();
    }

    private PendingReset reset() {
        return new PendingReset(new SavedEntry(RESET_AT), () -> HABIT_ID, this.preferences);
    }

    @Test
    public void findsTheSavedEntryAmongOlderOnes() {
        final SavedEntry saved = new SavedEntry(RESET_AT);

        assertSame(saved, reset().findSaved(Arrays.asList(new SavedEntry(RESET_AT - 1), saved)));
    }

    @Test
    public void ignoresEntriesOfAnotherMoment() {
        assertNull(reset().findSaved(Collections.singletonList(new SavedEntry(RESET_AT - 1))));
    }

    @Test
    public void restoresTheGoalCelebratedBeforeTheReset() {
        this.preferences.edit().putLong(CELEBRATED_GOAL_KEY, CELEBRATED_GOAL).commit();
        final PendingReset reset = reset();
        this.preferences.edit().putLong(CELEBRATED_GOAL_KEY, 0).commit();

        reset.restoreCelebratedGoal(this.preferences);

        assertEquals(CELEBRATED_GOAL, this.preferences.getLong(CELEBRATED_GOAL_KEY, 0));
    }

}
