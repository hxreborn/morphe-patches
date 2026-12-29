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
package app.hxreborn.extension.duolingo.settings;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.List;

import android.app.Activity;
import android.os.Looper;
import android.view.View;
import app.morphe.extension.shared.Utils;
import hx.testing.ViewTexts;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.duolingo.navigation.NavigationTab;

@SuppressWarnings({ "resource", "DataFlowIssue" })
@RunWith(RobolectricTestRunner.class)
@Config(shadows = FakeHostResources.class)
public final class PatchesSettingsDialogTest {

    private static final String PREMIUM_SUMMARY = "Unlocks Super, removes ads and keeps energy full";

    private static final String AMOLED_PATCH = "AMOLED dark theme";

    private static final String TRACKING_SUMMARY = "Stops analytics, crash reports and ad attribution\n"
            + "Ad permissions and ad IDs come back only when you patch again without it";

    private static final String AMOLED_SUMMARY = "Replaces the dark theme background with pure black\n"
            + "The widget placeholder and parts of notifications only change when you patch again without it";

    private Activity activity;

    @Before
    public void startActivity() {
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
        Utils.setContext(this.activity.getApplication());
    }

    private List<String> shownTexts() {
        showDialog();
        return ViewTexts.latestDialogTexts();
    }

    private void showDialog() {
        new PatchesSettingsDialog(this.activity).show();
    }

    private void openSection(SettingSection section) {
        showDialog();
        clickText(section.info().title(this.activity));
    }

    private List<String> sectionTexts(SettingSection section) {
        openSection(section);
        return ViewTexts.latestDialogTexts();
    }

    private static void clickText(String text) {
        View view = ViewTexts.find(ShadowDialog.getLatestDialog().getWindow().getDecorView(), text);
        assertNotNull("No view shows " + text, view);
        while (!view.isClickable() && view.getParent() instanceof View) {
            view = (View) view.getParent();
        }
        assertTrue("No clickable view holds " + text, view.isClickable());
        view.performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private static void assertInOrder(List<String> texts, String... expected) {
        int previous = -1;
        for (String text : expected) {
            int index = texts.indexOf(text);
            assertTrue(text + " is missing or out of order in " + texts, index > previous);
            previous = index;
        }
    }

    @Test
    public void showsNoPatchSectionWhenNoPatchApplied() {
        List<String> texts = shownTexts();

        assertFalse(texts.contains("Learning"));
        assertFalse(texts.contains("Navigation"));
        assertFalse(texts.contains(AppliedPatches.UNLOCK_PREMIUM));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void firstScreenListsSectionsInsteadOfRows() {
        List<String> texts = shownTexts();

        assertInOrder(texts, "Search settings", "Learning", "Navigation", "App", "Reset to defaults");
        assertFalse(texts.contains(AppliedPatches.UNLOCK_PREMIUM));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsSwitchRowForEveryAppliedPatch() {
        for (PatchSetting setting : PatchSetting.values()) {
            assertTrue(setting.name(), sectionTexts(setting.section).contains(setting.patchName()));
        }
        List<String> navigationTexts = sectionTexts(SettingSection.NAVIGATION);
        for (NavigationTab tab : NavigationTab.values()) {
            assertTrue(tab.name(), navigationTexts.contains(tab.patchName()));
        }
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void listsRowsInOrderInTheirSections() {
        assertInOrder(sectionTexts(SettingSection.LEARNING), AppliedPatches.UNLOCK_PREMIUM,
                AppliedPatches.SKIP_AFTER_LESSON_PROMPTS, "Skip streak and league screens",
                AppliedPatches.ACCEPT_LAST_SPEAKING_TRY, AppliedPatches.LINEAR_LESSON_PROGRESS,
                AppliedPatches.SKIP_COLLECTED_PUZZLE_PIECES, AppliedPatches.PREVENT_SCREENSHOT_DETECTION,
                AppliedPatches.SHOW_KEYBOARD_BUTTON, AppliedPatches.MUTE_CHARACTER_VOICES,
                AppliedPatches.UNLIMITED_RAMPUP_TIME);
        assertInOrder(sectionTexts(SettingSection.NAVIGATION), "Hide Quests", "Hide Leagues", "Hide Feed", "Hide Shop",
                "Hide Super");
        assertInOrder(sectionTexts(SettingSection.APP), AppliedPatches.HIDE_SUGGESTED_FEED_POSTS,
                AppliedPatches.DISABLE_DYNAMIC_APP_ICON, AppliedPatches.DISABLE_FORCED_UPDATE,
                AppliedPatches.ENABLE_DEBUG_MODE, AppliedPatches.DISABLE_TRACKING, AMOLED_PATCH);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void savesAfterLessonPromptsSwitchWithoutAskingToRestart() {
        // given
        openSection(SettingSection.LEARNING);

        // when
        clickText(AppliedPatches.SKIP_AFTER_LESSON_PROMPTS);

        // then
        assertFalse(PatchSettings.areAfterLessonPromptsSkipped());
        assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void savesStreakAndLeagueSwitchWithoutAskingToRestart() {
        // given
        openSection(SettingSection.LEARNING);

        // when
        clickText("Skip streak and league screens");

        // then
        assertTrue(PatchSettings.areStreakAndLeagueScreensSkipped());
        assertTrue(PatchSettings.areAfterLessonPromptsSkipped());
        assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void savesScreenshotSwitchWithoutAskingToRestart() {
        // given
        openSection(SettingSection.LEARNING);

        // when
        clickText(AppliedPatches.PREVENT_SCREENSHOT_DETECTION);

        // then
        assertFalse(PatchSettings.isScreenshotDetectionPrevented());
        assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void savesPuzzlePiecesSwitchWithoutAskingToRestart() {
        // given
        openSection(SettingSection.LEARNING);

        // when
        clickText(AppliedPatches.SKIP_COLLECTED_PUZZLE_PIECES);

        // then
        assertFalse(PatchSettings.areCollectedPuzzlePiecesSkipped());
        assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void savesSpeakingTrySwitchWithoutAskingToRestart() {
        // given
        openSection(SettingSection.LEARNING);

        // when
        clickText(AppliedPatches.ACCEPT_LAST_SPEAKING_TRY);

        // then
        assertFalse(PatchSettings.isLastSpeakingTryAccepted());
        assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void savesLessonProgressSwitchWithoutAskingToRestart() {
        // given
        openSection(SettingSection.LEARNING);

        // when
        clickText(AppliedPatches.LINEAR_LESSON_PROGRESS);

        // then
        assertFalse(PatchSettings.isLessonProgressLinear());
        assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void hidesKeyboardButtonWithoutRestartWhenSwitchChanges() {
        // given
        openSection(SettingSection.LEARNING);

        // when
        clickText(AppliedPatches.SHOW_KEYBOARD_BUTTON);

        // then
        assertFalse(PatchSettings.isKeyboardButtonShown());
        assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void savesCharacterVoicesSwitchWithoutAskingToRestart() {
        // given
        openSection(SettingSection.LEARNING);

        // when
        clickText(AppliedPatches.MUTE_CHARACTER_VOICES);

        // then
        assertTrue(PatchSettings.areCharacterVoicesMuted());
        assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void asksToRestartWhenSuggestedFeedPostsSwitchChanges() {
        // given
        openSection(SettingSection.APP);

        // when
        clickText(AppliedPatches.HIDE_SUGGESTED_FEED_POSTS);

        // then
        assertTrue(PatchSettings.areSuggestedFeedPostsHidden());
        assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void asksToRestartWhenForcedUpdateSwitchChanges() {
        // given
        openSection(SettingSection.APP);

        // when
        clickText(AppliedPatches.DISABLE_FORCED_UPDATE);

        // then
        assertFalse(PatchSettings.isForcedUpdateDisabled());
        assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void asksToRestartWhenTrackingSwitchChanges() {
        // given
        openSection(SettingSection.APP);

        // when
        clickText(AppliedPatches.DISABLE_TRACKING);

        // then
        assertFalse(PatchSettings.isTrackingDisabled());
        assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void trackingRowNamesPartsThatNeedRepatching() {
        assertTrue(sectionTexts(SettingSection.APP).contains(TRACKING_SUMMARY));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void asksToRestartWhenAmoledSwitchChanges() {
        // given
        openSection(SettingSection.APP);

        // when
        clickText(AMOLED_PATCH);

        // then
        assertFalse(PatchSettings.isAmoledThemeEnabled());
        assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void amoledRowNamesPartsThatNeedRepatching() {
        assertTrue(sectionTexts(SettingSection.APP).contains(AMOLED_SUMMARY));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void asksToRestartWhenPremiumSwitchChanges() {
        // given
        openSection(SettingSection.LEARNING);

        // when
        clickText(AppliedPatches.UNLOCK_PREMIUM);

        // then
        assertFalse(PatchSettings.isPremiumUnlocked());
        assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void savesNavigationSwitchWithoutAskingToRestart() {
        // given
        openSection(SettingSection.NAVIGATION);

        // when
        clickText("Hide Leagues");

        // then
        assertTrue(NavigationTab.LEAGUES.isEnabled(this.activity));
        assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsPremiumDescriptionWithoutSubscriptionChoice() {
        List<String> texts = sectionTexts(SettingSection.LEARNING);

        assertTrue(texts.contains(PREMIUM_SUMMARY));
        assertFalse(texts.contains("Subscription"));
    }

    @Test
    public void showsResetAndCancelLabelsInMixedCase() {
        // given
        showDialog();

        // when
        clickText("Reset to defaults");

        // then
        List<String> texts = ViewTexts.latestDialogTexts();
        assertTrue(texts.contains("Reset"));
        assertTrue(texts.contains("Cancel"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsRestartAndLaterLabelsInMixedCaseAfterReset() {
        // given
        PatchSettings.setEnabled(AppliedPatches.UNLOCK_PREMIUM, false);
        showDialog();
        clickText("Reset to defaults");

        // when
        clickText("Reset");

        // then
        List<String> texts = ViewTexts.latestDialogTexts();
        assertTrue(texts.contains("Restart"));
        assertTrue(texts.contains("Later"));
    }

}
