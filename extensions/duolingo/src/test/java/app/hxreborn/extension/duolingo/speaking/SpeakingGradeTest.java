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
package app.hxreborn.extension.duolingo.speaking;

import static org.junit.Assert.assertEquals;

import app.morphe.extension.shared.Utils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.duolingo.settings.AppliedPatches;
import app.hxreborn.extension.duolingo.settings.EveryPatchApplied;

@RunWith(RobolectricTestRunner.class)
public final class SpeakingGradeTest {

    private static final int BELOW_LIMIT = -1;

    private static final int AT_LIMIT = 0;

    private static final int ABOVE_LIMIT = 1;

    private static final int MAX_ATTEMPTS = 3;

    private static final Integer CORRECT_OPTION = 1;

    private static final Integer WRONG_OPTION = 0;

    @Before
    public void useApplicationContext() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    private static int spokenSentence(int score, int attempt) {
        return SpeakingGrade.acceptLastTry(score, attempt, MAX_ATTEMPTS, null, null);
    }

    private static int spokenOption(Integer pickedOption) {
        return SpeakingGrade.acceptLastTry(BELOW_LIMIT, MAX_ATTEMPTS, MAX_ATTEMPTS, CORRECT_OPTION, pickedOption);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void rejectsFirstAndSecondTry() {
        assertEquals(BELOW_LIMIT, spokenSentence(BELOW_LIMIT, 1));
        assertEquals(BELOW_LIMIT, spokenSentence(BELOW_LIMIT, 2));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void acceptsLastTryByDefault() {
        assertEquals(AT_LIMIT, spokenSentence(BELOW_LIMIT, MAX_ATTEMPTS));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsRecognizedAnswer() {
        assertEquals(AT_LIMIT, spokenSentence(AT_LIMIT, 1));
        assertEquals(ABOVE_LIMIT, spokenSentence(ABOVE_LIMIT, MAX_ATTEMPTS));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void acceptsLastTryOfCorrectOption() {
        assertEquals(AT_LIMIT, spokenOption(CORRECT_OPTION));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void rejectsLastTryOfWrongOption() {
        assertEquals(BELOW_LIMIT, spokenOption(WRONG_OPTION));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void rejectsLastTryWhenSwitchIsOff() {
        PatchSettings.setEnabled(AppliedPatches.ACCEPT_LAST_SPEAKING_TRY, false);

        assertEquals(BELOW_LIMIT, spokenSentence(BELOW_LIMIT, MAX_ATTEMPTS));
    }

    @Test
    public void rejectsLastTryWhenPatchIsNotApplied() {
        PatchSettings.setEnabled(AppliedPatches.ACCEPT_LAST_SPEAKING_TRY, true);

        assertEquals(BELOW_LIMIT, spokenSentence(BELOW_LIMIT, MAX_ATTEMPTS));
    }

}
