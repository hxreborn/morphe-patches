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
package app.hxreborn.extension.duolingo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import app.morphe.extension.shared.Utils;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.duolingo.settings.AppliedPatches;
import app.hxreborn.extension.duolingo.settings.EveryPatchApplied;

@RunWith(RobolectricTestRunner.class)
public final class PatchSettingsTest {

    private static final String OLD_AMOLED_KEY = "AMOLED dark theme";

    private static final int ENERGY = 3;

    private static final int MAX_ENERGY = 25;

    private static final int UNLIMITED_RAMPUP_SECONDS = 3600;

    private static final int RAMPUP_SECONDS = 90;

    private static final int INSTALLED_VERSION = 2520;

    private static final Integer NEWER_VERSION = 2600;

    private static final Integer OLDER_VERSION = 2400;

    private static final int NO_REQUIRED_VERSION = 0;

    private static final int REMINDER_TEXT = 1;

    private static final int UNSUPPORTED_TEXT = 2;

    private static final float SILENT = 0f;

    private static final float FULL_VOLUME = 1f;

    @Before
    public void useApplicationContext() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @Before
    public void forgetMutedVoices() {
        ReflectionHelpers.setStaticField(PatchSettings.class, "voiceVolumeChanged", false);
        PatchSettings.onExerciseOpened(false);
    }

    private static void storeEnabled(String key, boolean enabled) {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(key, enabled)
            .commit();
    }

    @Test
    public void returnsFalseForUnpatchedFeatureWhenSwitchIsOn() {
        storeEnabled(AppliedPatches.UNLOCK_PREMIUM, true);

        assertFalse(PatchSettings.isPremiumUnlocked());
        assertEquals(ENERGY, PatchSettings.energyOrMax(ENERGY, MAX_ENERGY));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void enablesPatchedFeaturesByDefault() {
        assertTrue(PatchSettings.isPremiumUnlocked());
        assertTrue(PatchSettings.isDynamicAppIconDisabled());
        assertEquals(MAX_ENERGY, PatchSettings.energyOrMax(ENERGY, MAX_ENERGY));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsRampUpTimeUntilSwitchIsTurnedOn() {
        assertEquals(RAMPUP_SECONDS, PatchSettings.rampUpSecondsOrUnlimited(RAMPUP_SECONDS));

        storeEnabled(AppliedPatches.UNLIMITED_RAMPUP_TIME, true);

        assertEquals(UNLIMITED_RAMPUP_SECONDS, PatchSettings.rampUpSecondsOrUnlimited(RAMPUP_SECONDS));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsAppValuesWhenSwitchesAreOff() {
        storeEnabled(AppliedPatches.UNLOCK_PREMIUM, false);
        storeEnabled(AppliedPatches.UNLIMITED_RAMPUP_TIME, false);

        assertFalse(PatchSettings.isPremiumUnlocked());
        assertEquals(ENERGY, PatchSettings.energyOrMax(ENERGY, MAX_ENERGY));
        assertEquals(RAMPUP_SECONDS, PatchSettings.rampUpSecondsOrUnlimited(RAMPUP_SECONDS));
        assertTrue(PatchSettings.isDynamicAppIconDisabled());
    }

    @Test
    public void hidesKeyboardButtonWhenPatchIsNotApplied() {
        storeEnabled(AppliedPatches.SHOW_KEYBOARD_BUTTON, true);

        assertFalse(PatchSettings.isKeyboardButtonShown());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsKeyboardButtonByDefault() {
        assertTrue(PatchSettings.isKeyboardButtonShown());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void hidesKeyboardButtonWhenSwitchIsOff() {
        storeEnabled(AppliedPatches.SHOW_KEYBOARD_BUTTON, false);

        assertFalse(PatchSettings.isKeyboardButtonShown());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsKeyboardButtonWithoutPreferences() {
        Utils.setContext(null);

        assertTrue(PatchSettings.isKeyboardButtonShown());
    }

    @Test
    public void showsSuggestedFeedPostsWhenPatchIsNotApplied() {
        storeEnabled(AppliedPatches.HIDE_SUGGESTED_FEED_POSTS, true);

        assertFalse(PatchSettings.areSuggestedFeedPostsHidden());
    }

    private static void assertReminderReplacesWall() {
        assertNull(PatchSettings.minimumVersionOrNull(NEWER_VERSION));
        assertEquals(NEWER_VERSION.intValue(), PatchSettings.requiredVersion(NEWER_VERSION, INSTALLED_VERSION));
        assertEquals(UNSUPPORTED_TEXT, PatchSettings.updateReminderMessage(REMINDER_TEXT, UNSUPPORTED_TEXT));
    }

    private static void assertWallStays() {
        assertEquals(NEWER_VERSION, PatchSettings.minimumVersionOrNull(NEWER_VERSION));
        assertOwnReminderStays(NEWER_VERSION);
    }

    private static void assertOwnReminderStays(Integer minimumVersion) {
        assertEquals(NO_REQUIRED_VERSION, PatchSettings.requiredVersion(minimumVersion, INSTALLED_VERSION));
        assertEquals(REMINDER_TEXT, PatchSettings.updateReminderMessage(REMINDER_TEXT, UNSUPPORTED_TEXT));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void replacesUpdateWallWithReminderByDefault() {
        assertReminderReplacesWall();
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void replacesUpdateWallWithReminderWithoutPreferences() {
        Utils.setContext(null);

        assertReminderReplacesWall();
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsUpdateWallWhenSwitchIsOff() {
        storeEnabled(AppliedPatches.DISABLE_FORCED_UPDATE, false);

        assertWallStays();
    }

    @Test
    public void keepsUpdateWallWhenPatchIsNotApplied() {
        storeEnabled(AppliedPatches.DISABLE_FORCED_UPDATE, true);

        assertWallStays();
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsOwnReminderWithoutMinimumVersion() {
        assertOwnReminderStays(null);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsOwnReminderWhenInstalledVersionIsTheMinimum() {
        assertOwnReminderStays(INSTALLED_VERSION);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void restoresOwnReminderTextOnceVersionIsSupportedAgain() {
        // given
        PatchSettings.requiredVersion(NEWER_VERSION, INSTALLED_VERSION);

        // when
        PatchSettings.requiredVersion(OLDER_VERSION, INSTALLED_VERSION);

        // then
        assertEquals(REMINDER_TEXT, PatchSettings.updateReminderMessage(REMINDER_TEXT, UNSUPPORTED_TEXT));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void skipsAfterLessonPromptsByDefault() {
        assertTrue(PatchSettings.areAfterLessonPromptsSkipped());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsAfterLessonPromptsWhenSwitchIsOff() {
        storeEnabled(AppliedPatches.SKIP_AFTER_LESSON_PROMPTS, false);

        assertFalse(PatchSettings.areAfterLessonPromptsSkipped());
    }

    @Test
    public void keepsAfterLessonPromptsWhenPatchIsNotApplied() {
        storeEnabled(AppliedPatches.SKIP_AFTER_LESSON_PROMPTS, true);

        assertFalse(PatchSettings.areAfterLessonPromptsSkipped());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void skipsAfterLessonPromptsWithoutPreferences() {
        Utils.setContext(null);

        assertTrue(PatchSettings.areAfterLessonPromptsSkipped());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsStreakAndLeagueScreensByDefault() {
        assertFalse(PatchSettings.areStreakAndLeagueScreensSkipped());
    }

    @Test
    public void keepsStreakAndLeagueScreensWhenPatchIsNotApplied() {
        storeEnabled(PatchSettings.SKIP_STREAK_AND_LEAGUE_KEY, true);

        assertFalse(PatchSettings.areStreakAndLeagueScreensSkipped());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void preventsScreenshotDetectionByDefault() {
        assertTrue(PatchSettings.isScreenshotDetectionPrevented());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void allowsScreenshotDetectionWhenSwitchIsOff() {
        storeEnabled(AppliedPatches.PREVENT_SCREENSHOT_DETECTION, false);

        assertFalse(PatchSettings.isScreenshotDetectionPrevented());
    }

    @Test
    public void allowsScreenshotDetectionWhenPatchIsNotApplied() {
        storeEnabled(AppliedPatches.PREVENT_SCREENSHOT_DETECTION, true);

        assertFalse(PatchSettings.isScreenshotDetectionPrevented());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void skipsCollectedPuzzlePiecesByDefault() {
        assertTrue(PatchSettings.areCollectedPuzzlePiecesSkipped());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsCollectedPuzzlePiecesWhenSwitchIsOff() {
        storeEnabled(AppliedPatches.SKIP_COLLECTED_PUZZLE_PIECES, false);

        assertFalse(PatchSettings.areCollectedPuzzlePiecesSkipped());
    }

    @Test
    public void keepsCollectedPuzzlePiecesWhenPatchIsNotApplied() {
        storeEnabled(AppliedPatches.SKIP_COLLECTED_PUZZLE_PIECES, true);

        assertFalse(PatchSettings.areCollectedPuzzlePiecesSkipped());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void makesLessonProgressLinearByDefault() {
        assertTrue(PatchSettings.isLessonProgressLinear());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsLessonProgressEasedWhenSwitchIsOff() {
        storeEnabled(AppliedPatches.LINEAR_LESSON_PROGRESS, false);

        assertFalse(PatchSettings.isLessonProgressLinear());
    }

    @Test
    public void keepsLessonProgressEasedWhenPatchIsNotApplied() {
        storeEnabled(AppliedPatches.LINEAR_LESSON_PROGRESS, true);

        assertFalse(PatchSettings.isLessonProgressLinear());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void disablesTrackingByDefault() {
        assertTrue(PatchSettings.isTrackingDisabled());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void allowsTrackingWhenSwitchIsOff() {
        storeEnabled(AppliedPatches.DISABLE_TRACKING, false);

        assertFalse(PatchSettings.isTrackingDisabled());
    }

    @Test
    public void allowsTrackingWhenPatchIsNotApplied() {
        storeEnabled(AppliedPatches.DISABLE_TRACKING, true);

        assertFalse(PatchSettings.isTrackingDisabled());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void disablesTrackingWithoutPreferences() {
        Utils.setContext(null);

        assertTrue(PatchSettings.isTrackingDisabled());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void enablesAmoledThemeByDefault() {
        assertTrue(PatchSettings.isAmoledThemeEnabled());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void disablesAmoledThemeWhenSwitchIsOff() {
        storeEnabled(PatchSettings.AMOLED_DARK_THEME_KEY, false);

        assertFalse(PatchSettings.isAmoledThemeEnabled());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void ignoresAmoledChoiceStoredByOlderVersion() {
        storeEnabled(OLD_AMOLED_KEY, false);

        assertTrue(PatchSettings.isAmoledThemeEnabled());
    }

    private static void playCharacterVoice() {
        PatchSettings.onMathVoice();
        PatchSettings.onVoiceStart();
    }

    private static void assertVoiceVolume(float expected) {
        assertTrue(PatchSettings.isVoiceVolumeChanged());
        assertEquals(expected, PatchSettings.voiceVolume(), 0f);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsCharacterVoiceUntilSwitchIsTurnedOn() {
        playCharacterVoice();

        assertFalse(PatchSettings.isVoiceVolumeChanged());

        storeEnabled(AppliedPatches.MUTE_CHARACTER_VOICES, true);
        playCharacterVoice();

        assertVoiceVolume(SILENT);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void restoresVolumeForLanguageVoiceAfterMutedOne() {
        // given
        storeEnabled(AppliedPatches.MUTE_CHARACTER_VOICES, true);
        playCharacterVoice();

        // when
        PatchSettings.onVoiceStart();

        // then
        assertVoiceVolume(FULL_VOLUME);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsMathVoiceInStepByStepLevel() {
        // given
        storeEnabled(AppliedPatches.MUTE_CHARACTER_VOICES, true);
        PatchSettings.onExerciseOpened(true);

        // when
        playCharacterVoice();

        // then
        assertFalse(PatchSettings.isVoiceVolumeChanged());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void mutesMathVoiceInLessonAfterStepByStepLevel() {
        // given
        storeEnabled(AppliedPatches.MUTE_CHARACTER_VOICES, true);
        PatchSettings.onExerciseOpened(true);
        playCharacterVoice();

        // when
        PatchSettings.onExerciseOpened(false);
        playCharacterVoice();

        // then
        assertVoiceVolume(SILENT);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void mutesChessVoiceAfterStepByStepLevel() {
        // given
        storeEnabled(AppliedPatches.MUTE_CHARACTER_VOICES, true);
        PatchSettings.onExerciseOpened(true);

        // when
        PatchSettings.onChessVoice();
        PatchSettings.onVoiceStart();

        // then
        assertVoiceVolume(SILENT);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void restoresVolumeForCharacterVoiceOnceSwitchIsOff() {
        // given
        storeEnabled(AppliedPatches.MUTE_CHARACTER_VOICES, true);
        playCharacterVoice();
        storeEnabled(AppliedPatches.MUTE_CHARACTER_VOICES, false);

        // when
        playCharacterVoice();

        // then
        assertVoiceVolume(FULL_VOLUME);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void leavesVolumeAloneBeforeFirstMutedVoice() {
        storeEnabled(AppliedPatches.MUTE_CHARACTER_VOICES, true);

        PatchSettings.onVoiceStart();

        assertFalse(PatchSettings.isVoiceVolumeChanged());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void leavesVolumeAloneWhenVoiceSwitchIsOff() {
        storeEnabled(AppliedPatches.MUTE_CHARACTER_VOICES, false);

        playCharacterVoice();

        assertFalse(PatchSettings.isVoiceVolumeChanged());
    }

    @Test
    public void leavesVolumeAloneWhenVoicePatchIsNotApplied() {
        storeEnabled(AppliedPatches.MUTE_CHARACTER_VOICES, true);

        playCharacterVoice();

        assertFalse(PatchSettings.isVoiceVolumeChanged());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void persistsSwitchState() {
        PatchSettings.setEnabled(AppliedPatches.ENABLE_DEBUG_MODE, true);

        assertTrue(PatchSettings.isDebugModeEnabled());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepsDebugModeOffByDefault() {
        assertFalse(PatchSettings.isDebugModeEnabled());
    }

    @Test
    public void returnsFallbackAndStoresNothingWithoutContext() {
        // given
        Utils.setContext(null);

        // when
        PatchSettings.setEnabled(AppliedPatches.UNLOCK_PREMIUM, false);

        // then
        assertFalse(PatchSettings.isEnabled(AppliedPatches.UNLOCK_PREMIUM, false));
        assertTrue(PatchSettings.isEnabled(AppliedPatches.UNLOCK_PREMIUM, true));
    }

    @Test
    public void resetWritesEverySwitchBackToItsDefault() {
        // given
        storeEnabled(AppliedPatches.UNLOCK_PREMIUM, false);
        storeEnabled(AppliedPatches.SKIP_AFTER_LESSON_PROMPTS, false);
        storeEnabled(AppliedPatches.PREVENT_SCREENSHOT_DETECTION, false);
        storeEnabled(AppliedPatches.SKIP_COLLECTED_PUZZLE_PIECES, false);
        storeEnabled(AppliedPatches.ACCEPT_LAST_SPEAKING_TRY, false);
        storeEnabled(AppliedPatches.LINEAR_LESSON_PROGRESS, false);
        storeEnabled(AppliedPatches.MUTE_CHARACTER_VOICES, true);
        storeEnabled(AppliedPatches.ENABLE_DEBUG_MODE, true);
        storeEnabled(AppliedPatches.UNLIMITED_RAMPUP_TIME, true);
        storeEnabled(AppliedPatches.HIDE_SUGGESTED_FEED_POSTS, true);
        storeEnabled(AppliedPatches.DISABLE_TRACKING, false);
        storeEnabled(AppliedPatches.SHOW_KEYBOARD_BUTTON, false);
        storeEnabled(PatchSettings.AMOLED_DARK_THEME_KEY, false);

        // when
        PatchSettings.resetToDefaults();

        // then
        for (String key : new String[] { AppliedPatches.UNLOCK_PREMIUM, AppliedPatches.DISABLE_DYNAMIC_APP_ICON,
                AppliedPatches.DISABLE_FORCED_UPDATE, AppliedPatches.DISABLE_TRACKING,
                AppliedPatches.ACCEPT_LAST_SPEAKING_TRY, AppliedPatches.LINEAR_LESSON_PROGRESS,
                AppliedPatches.PREVENT_SCREENSHOT_DETECTION, AppliedPatches.SHOW_KEYBOARD_BUTTON,
                AppliedPatches.SKIP_AFTER_LESSON_PROMPTS, AppliedPatches.SKIP_COLLECTED_PUZZLE_PIECES,
                PatchSettings.AMOLED_DARK_THEME_KEY }) {
            assertTrue(key, PatchSettings.isEnabled(key, false));
        }
        assertFalse(PatchSettings.isEnabled(AppliedPatches.ENABLE_DEBUG_MODE, true));
        assertFalse(PatchSettings.isEnabled(AppliedPatches.MUTE_CHARACTER_VOICES, true));
        assertFalse(PatchSettings.isEnabled(AppliedPatches.UNLIMITED_RAMPUP_TIME, true));
        assertFalse(PatchSettings.isEnabled(AppliedPatches.HIDE_SUGGESTED_FEED_POSTS, true));
    }

}
