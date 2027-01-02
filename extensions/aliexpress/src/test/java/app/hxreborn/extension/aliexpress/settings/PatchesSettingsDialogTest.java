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
package app.hxreborn.extension.aliexpress.settings;

import java.util.List;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowDialog;

import app.hxreborn.extension.aliexpress.PatchSettings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE, shadows = FakeHostStyle.class)
@SuppressWarnings({ "deprecation", "resource" })
public class PatchesSettingsDialogTest {

    private static final String REWARD_CHECKS_TITLE = "Check for rewards";

    private static final String REWARD_CHECKS_MARK = "Risk of " + REWARD_CHECKS_TITLE;

    private static final String ON_OPEN_VALUE = "On open";

    private static final List<String> REWARD_CHECK_LABELS = List.of("When the app opens or comes back",
            "Every 15 minutes", "Every 5 minutes", "Every minute");

    @Before
    public void initializePreferences() {
        Context application = RuntimeEnvironment.getApplication();
        application.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
        PatchSettings.initialize(application);
    }

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication()
            .getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    @SuppressWarnings("DataFlowIssue")
    public void restoreDefaultsFromResetDialogWithoutRestartPrompt() {
        PatchSettings.setEnabled(AppliedPatches.REMOVE_PROMOTIONAL_POPUPS, false);
        PatchSettings.setEnabled(AppliedPatches.SKIP_SPLASH_PROMOTIONS, false);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        TextView nativeTitle = new TextView(activity);
        new PatchesSettingsDialog(activity, nativeTitle).show();
        View menu = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        TextView resetAction = findText(menu, "Reset to defaults");
        Assert.assertNotNull(resetAction);
        View resetRow = (View) resetAction.getParent();
        Assert.assertTrue(resetRow.isClickable());
        resetRow.performClick();
        AlertDialog reset = ShadowAlertDialog.getLatestAlertDialog();
        Assert.assertEquals("Cancel", reset.getButton(AlertDialog.BUTTON_NEGATIVE).getText().toString());
        Assert.assertEquals("Reset", reset.getButton(AlertDialog.BUTTON_POSITIVE).getText().toString());
        reset.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Assert.assertTrue(PatchSettings.isEnabled(AppliedPatches.REMOVE_PROMOTIONAL_POPUPS));
        Assert.assertTrue(PatchSettings.isEnabled(AppliedPatches.SKIP_SPLASH_PROMOTIONS));
        Assert.assertSame(reset, ShadowAlertDialog.getLatestAlertDialog());
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, NavigationPatches.class })
    @SuppressWarnings("DataFlowIssue")
    public void togglingFloatingBarKeepsHideNavigationButtonsRow() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        new PatchesSettingsDialog(activity, new TextView(activity)).show();
        View menu = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        View floatingRow = (View) findText(menu, NavigationPatches.FLOATING_BAR).getParent().getParent();

        floatingRow.performClick();
        floatingRow.performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Assert.assertNotNull(findText(menu, NavigationPatches.HIDE_BUTTONS));
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, AllPatches.class })
    public void everyPatchSplitsTheMenuIntoSections() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        new PatchesSettingsDialog(activity, new TextView(activity)).show();
        View menu = ShadowDialog.getLatestDialog().getWindow().getDecorView();

        for (String title : List.of("Browsing", "Navigation", "Rewards", "Launch", "Privacy",
                "chooseCheckoutCurrency")) {
            Assert.assertNotNull(title, findText(menu, title));
        }
        Assert.assertNull(findText(menu, "removeSponsoredItems"));
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, RewardPatches.class })
    public void rewardRowsShowTheirLastResults() {
        PatchSettings.saveLastResult(AppliedPatches.COLLECT_DAILY_COINS, "Collected 10 coins", true);
        PatchSettings.saveLastResult(AppliedPatches.BROWSE_TASKS, "Browse tasks failed: not signed in", false);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        new PatchesSettingsDialog(activity, new TextView(activity)).show();
        View menu = ShadowDialog.getLatestDialog().getWindow().getDecorView();

        Assert.assertNotNull(
                findText(menu, "Collects coins\n" + PatchSettings.lastResult(AppliedPatches.COLLECT_DAILY_COINS) + "\n"
                        + PatchSettings.lastResult(AppliedPatches.BROWSE_TASKS)));
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, RewardPatches.class })
    public void rewardChecksRowDefaultsToOnOpenWithoutRiskMark() {
        View menu = showMenu();

        Assert.assertNotNull(findText(menu, REWARD_CHECKS_TITLE));
        Assert.assertNotNull(findText(menu, ON_OPEN_VALUE));
        Assert.assertNull(findDescribed(menu, REWARD_CHECKS_MARK));
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, NavigationPatches.class })
    public void rewardChecksRowIsAbsentWithoutARewardPatch() {
        View menu = showMenu();

        Assert.assertNull(findText(menu, REWARD_CHECKS_TITLE));
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, RewardPatches.class })
    public void timerChoiceIsSavedShownAndMarkedWithoutRestartPrompt() {
        View menu = showMenu();

        for (int index = 1; index < REWARD_CHECK_LABELS.size(); index++) {
            AlertDialog selection = pickRewardChecks(menu, index);

            Assert.assertEquals((int) PatchSettings.REWARD_CHECK_MINUTES.get(index),
                    PatchSettings.rewardCheckMinutes());
            Assert.assertNotNull(findText(menu, REWARD_CHECK_LABELS.get(index)));
            Assert.assertNotNull(findDescribed(menu, REWARD_CHECKS_MARK));
            Assert.assertFalse(selection.isShowing());
            Assert.assertSame(selection, ShadowAlertDialog.getLatestAlertDialog());
        }
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, RewardPatches.class })
    @SuppressWarnings("DataFlowIssue")
    public void onlyTimerChoicesAreMarkedAndTheMarkPicksNothing() {
        AlertDialog selection = openRewardChecks(showMenu());
        View choices = selection.getListView();

        Assert.assertNull(findDescribed(choices, "Risk of " + REWARD_CHECK_LABELS.get(0)));
        for (String label : REWARD_CHECK_LABELS.subList(1, REWARD_CHECK_LABELS.size())) {
            findDescribed(choices, "Risk of " + label).performClick();
        }

        Assert.assertEquals(0, selection.getListView().getCheckedItemPosition());
        Assert.assertEquals(PatchSettings.CHECK_ON_RETURN, PatchSettings.rewardCheckMinutes());
        Assert.assertTrue(selection.isShowing());
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, RewardPatches.class })
    public void returningToTheDefaultRemovesTheRiskMark() {
        View menu = showMenu();
        pickRewardChecks(menu, 3);

        pickRewardChecks(menu, 0);

        Assert.assertEquals(PatchSettings.CHECK_ON_RETURN, PatchSettings.rewardCheckMinutes());
        Assert.assertNotNull(findText(menu, ON_OPEN_VALUE));
        Assert.assertNull(findDescribed(menu, REWARD_CHECKS_MARK));
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, RewardPatches.class })
    public void timerChoiceSurvivesRebuildingTheMenu() {
        pickRewardChecks(showMenu(), 2);

        View menu = showMenu();

        Assert.assertNotNull(findText(menu, REWARD_CHECK_LABELS.get(2)));
        Assert.assertNotNull(findDescribed(menu, REWARD_CHECKS_MARK));
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, RewardPatches.class })
    @SuppressWarnings("DataFlowIssue")
    public void resetReturnsRewardChecksToTheDefault() {
        View menu = showMenu();
        pickRewardChecks(menu, 3);

        ((View) findText(menu, "Reset to defaults").getParent()).performClick();
        ShadowAlertDialog.getLatestAlertDialog().getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        Assert.assertEquals(PatchSettings.CHECK_ON_RETURN, PatchSettings.rewardCheckMinutes());
        Assert.assertNotNull(findText(menu, ON_OPEN_VALUE));
        Assert.assertNull(findDescribed(menu, REWARD_CHECKS_MARK));
    }

    @Test
    @Config(shadows = { FakeHostStyle.class, RewardPatches.class })
    @SuppressWarnings("DataFlowIssue")
    public void rewardMessagesSwitchIsOnByDefaultAndTurnsOff() {
        View menu = showMenu();
        Assert.assertTrue(PatchSettings.isEnabled(AppliedPatches.SHOW_REWARD_MESSAGES));

        ((View) findText(menu, AppliedPatches.SHOW_REWARD_MESSAGES).getParent().getParent()).performClick();

        Assert.assertFalse(PatchSettings.isEnabled(AppliedPatches.SHOW_REWARD_MESSAGES));
        Assert.assertNull(findDescribed(menu, "Risk of " + AppliedPatches.SHOW_REWARD_MESSAGES));
    }

    private static View showMenu() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        new PatchesSettingsDialog(activity, new TextView(activity)).show();
        return ShadowDialog.getLatestDialog().getWindow().getDecorView();
    }

    @SuppressWarnings("DataFlowIssue")
    private static AlertDialog openRewardChecks(View menu) {
        ((View) findText(menu, REWARD_CHECKS_TITLE).getParent().getParent()).performClick();
        AlertDialog selection = ShadowAlertDialog.getLatestAlertDialog();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        return selection;
    }

    private static AlertDialog pickRewardChecks(View menu, int index) {
        AlertDialog selection = openRewardChecks(menu);
        selection.getListView().performItemClick(null, index, index);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        return selection;
    }

    private static View findDescribed(View view, String description) {
        if (view.getContentDescription() != null && description.contentEquals(view.getContentDescription())) {
            return view;
        }
        if (!(view instanceof ViewGroup group)) {
            return null;
        }
        for (int index = 0; index < group.getChildCount(); index++) {
            View found = findDescribed(group.getChildAt(index), description);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static TextView findText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return (TextView) view;
        }
        if (!(view instanceof ViewGroup group)) {
            return null;
        }
        for (int index = 0; index < group.getChildCount(); index++) {
            TextView found = findText(group.getChildAt(index), text);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class AllPatches {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return description ? key + " description" : key;
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class NavigationPatches {

        static final String FLOATING_BAR = "Floating navigation bar";

        static final String HIDE_BUTTONS = "Hide navigation buttons";

        @Implementation
        protected static String metadata(String key, boolean description) {
            return switch (key) {
                case "floatingNavigationBar" -> description ? "Floats the bottom bar" : FLOATING_BAR;
                case "hideNavigationButtons" -> description ? "Removes chosen buttons" : HIDE_BUTTONS;
                default -> null;
            };
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class RewardPatches {

        @Implementation
        protected static String metadata(String key, boolean description) {
            if (!"collectDailyCoins".equals(key)) {
                return null;
            }
            return description ? "Collects coins. Starts after you turn it on." : "Collect daily coins";
        }

    }

}
