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

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import app.morphe.extension.shared.Utils;
import hx.testing.ViewTexts;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

import app.hxreborn.extension.duolingo.PatchSettings;
import app.hxreborn.extension.duolingo.navigation.NavigationTab;

@SuppressWarnings({ "resource", "DataFlowIssue" })
@RunWith(RobolectricTestRunner.class)
@Config(shadows = FakeHostResources.class)
public final class PatchesSettingsDialogTest {

    private static final String PREMIUM_SUMMARY = "Unlocks Super, removes ads and keeps energy full";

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

    private static void clickText(String text) {
        View view = null;
        for (TextView candidate : latestDialogTextViews()) {
            if (text.equals(candidate.getText().toString())) {
                view = candidate;
                break;
            }
        }
        assertNotNull("No view shows " + text, view);
        while (!view.isClickable() && view.getParent() instanceof View) {
            view = (View) view.getParent();
        }
        assertTrue("No clickable view holds " + text, view.isClickable());
        view.performClick();
    }

    private static List<TextView> latestDialogTextViews() {
        List<TextView> views = new ArrayList<>();
        collectTextViews(ShadowDialog.getLatestDialog().getWindow().getDecorView(), views);
        return views;
    }

    private static void collectTextViews(View view, List<TextView> views) {
        if (view instanceof TextView) {
            views.add((TextView) view);
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                collectTextViews(group.getChildAt(index), views);
            }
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
    public void showsSwitchRowForEveryAppliedPatch() {
        List<String> texts = shownTexts();

        assertTrue(texts.contains(AppliedPatches.UNLOCK_PREMIUM));
        assertTrue(texts.contains(AppliedPatches.SKIP_AFTER_LESSON_PROMPTS));
        assertTrue(texts.contains(AppliedPatches.UNLIMITED_RAMPUP_TIME));
        assertTrue(texts.contains(AppliedPatches.DISABLE_DYNAMIC_APP_ICON));
        assertTrue(texts.contains(AppliedPatches.DISABLE_FORCED_UPDATE));
        assertTrue(texts.contains(AppliedPatches.ENABLE_DEBUG_MODE));
        for (NavigationTab tab : NavigationTab.values()) {
            assertTrue(tab.name(), texts.contains(tab.patchName()));
        }
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void listsRowsInOrderUnderTheirSections() {
        String shown = String.join("\n", shownTexts());

        int previous = -1;
        for (String text : new String[] { "Learning", AppliedPatches.UNLOCK_PREMIUM,
                AppliedPatches.SKIP_AFTER_LESSON_PROMPTS, AppliedPatches.UNLIMITED_RAMPUP_TIME, "Navigation",
                "Hide Quests", "Hide Leagues", "Hide Feed", "Hide Shop", "Hide Super", "App",
                AppliedPatches.DISABLE_DYNAMIC_APP_ICON, AppliedPatches.DISABLE_FORCED_UPDATE,
                AppliedPatches.ENABLE_DEBUG_MODE }) {
            int index = shown.indexOf(text + "\n", previous + 1);
            assertTrue(text + " is missing or out of order", index > previous);
            previous = index;
        }
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void savesAfterLessonPromptsSwitchWithoutAskingToRestart() {
        // given
        showDialog();

        // when
        clickText(AppliedPatches.SKIP_AFTER_LESSON_PROMPTS);

        // then
        assertFalse(PatchSettings.areAfterLessonPromptsSkipped());
        assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void asksToRestartWhenForcedUpdateSwitchChanges() {
        // given
        showDialog();

        // when
        clickText(AppliedPatches.DISABLE_FORCED_UPDATE);

        // then
        assertFalse(PatchSettings.isForcedUpdateDisabled());
        assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void asksToRestartWhenPremiumSwitchChanges() {
        // given
        showDialog();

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
        showDialog();

        // when
        clickText("Hide Leagues");

        // then
        assertTrue(NavigationTab.LEAGUES.isEnabled(this.activity));
        assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsPremiumDescriptionWithoutSubscriptionChoice() {
        List<String> texts = shownTexts();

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
