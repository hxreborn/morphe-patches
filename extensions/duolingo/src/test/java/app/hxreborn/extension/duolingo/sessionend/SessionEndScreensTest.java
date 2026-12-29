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

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

import app.morphe.extension.shared.Utils;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.duolingo.settings.EveryPatchApplied;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { FakeHostScreens.class, EveryPatchApplied.class })
public final class SessionEndScreensTest {

    private static final Object STREAK_STORE = new Object();

    private static final String RESULT = "SESSION_COMPLETE";

    private static final String DAILY_QUEST = "DAILY_QUEST_REWARD";

    @Before
    public void switchOn() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        PatchSettings.setEnabled(PatchSettings.SKIP_STREAK_AND_LEAGUE_KEY, true);
        SessionEndScreens.onStreakStoreCreated(STREAK_STORE);
        FakeHostScreens.RECORDED_STORES.clear();
    }

    @After
    public void restoreDefaults() {
        PatchSettings.resetToDefaults();
        SessionEndScreens.onStreakStoreCreated(null);
    }

    @Test
    public void returnsTheSameScreensWithTheSwitchOff() {
        // given
        PatchSettings.setEnabled(PatchSettings.SKIP_STREAK_AND_LEAGUE_KEY, false);
        List<String> screens = Arrays.asList(RESULT, FakeHostScreens.streakExtended(5), FakeHostScreens.LEAGUE_RANK);

        // when
        Collection<?> kept = SessionEndScreens.withoutStreakAndLeague(screens);

        // then
        assertSame(screens, kept);
        assertTrue(FakeHostScreens.RECORDED_STORES.isEmpty());
    }

    @Test
    public void keepsResultAndRewardScreensInOrder() {
        assertEquals(Arrays.asList(RESULT, DAILY_QUEST), SessionEndScreens.withoutStreakAndLeague(
                Arrays.asList(RESULT, FakeHostScreens.STREAK_HABIT, DAILY_QUEST, FakeHostScreens.LEAGUE_RANK)));
    }

    @Test
    public void recordsTheStreakTimeOfASkippedStreakScreen() {
        // when
        Collection<?> kept = SessionEndScreens
            .withoutStreakAndLeague(Arrays.asList(RESULT, FakeHostScreens.streakExtended(5)));

        // then
        assertEquals(Collections.singletonList(RESULT), kept);
        assertEquals(Collections.singletonList(STREAK_STORE), FakeHostScreens.RECORDED_STORES);
    }

    @Test
    public void keepsTheStreakScreenOnTheFirstDay() {
        assertStreakScreenStays(Arrays.asList(RESULT, FakeHostScreens.streakExtended(1)));
    }

    @Test
    public void keepsTheStreakScreenThatOpensTheWeeklyChest() {
        assertStreakScreenStays(Arrays.asList(FakeHostScreens.streakExtended(7), FakeHostScreens.WEEKLY_CHEST));
    }

    @Test
    public void keepsTheStreakScreenWithoutAStoreToRecordIn() {
        // given
        SessionEndScreens.onStreakStoreCreated(null);

        // then
        assertStreakScreenStays(Arrays.asList(RESULT, FakeHostScreens.streakExtended(5)));
    }

    private static void assertStreakScreenStays(List<String> screens) {
        assertEquals(screens, SessionEndScreens.withoutStreakAndLeague(screens));
        assertTrue(FakeHostScreens.RECORDED_STORES.isEmpty());
    }

}
