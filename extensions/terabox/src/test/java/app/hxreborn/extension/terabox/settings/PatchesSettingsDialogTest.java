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
package app.hxreborn.extension.terabox.settings;

import java.util.ArrayList;
import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import app.morphe.extension.shared.Utils;
import hx.testing.ViewTexts;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowDialog;

import app.hxreborn.extension.terabox.PatchSettings;
import app.hxreborn.extension.terabox.navigation.NavigationTab;
import app.hxreborn.extension.terabox.navigation.StartPage;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = { 23, 36 }, shadows = FakeHostResources.class)
public final class PatchesSettingsDialogTest {

    private Activity activity;

    @Before
    @SuppressWarnings("resource")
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

    private void showSection(String title) {
        showDialog();
        clickText(title);
    }

    private List<String> sectionTexts(String title) {
        showSection(title);
        return ViewTexts.latestDialogTexts();
    }

    private static void clickText(String text) {
        View view = null;
        for (TextView candidate : latestDialogTextViews()) {
            if (text.equals(candidate.getText().toString())) {
                view = candidate;
                break;
            }
        }
        Assert.assertNotNull("No view shows " + text, view);
        while (!view.isClickable() && view.getParent() instanceof View) {
            view = (View) view.getParent();
        }
        Assert.assertTrue("No clickable view holds " + text, view.isClickable());
        view.performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    @SuppressWarnings("DataFlowIssue")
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

    @After
    public void clearPreferences() {
        this.activity.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void excludesUnappliedSwitches() {
        List<String> texts = shownTexts();
        Assert.assertFalse(texts.contains(AppliedPatches.UNLOCK_PREMIUM));
        Assert.assertFalse(texts.contains("Home"));
        Assert.assertFalse(texts.contains("Videos"));
        Assert.assertFalse(texts.contains("Backup"));
        Assert.assertFalse(texts.contains("Files"));
        Assert.assertFalse(texts.contains(AppliedPatches.HIDE_REMINDERS));
        Assert.assertFalse(texts.contains("Ads"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void groupsSwitchesUnderSectionsNamedAfterWhereTheyShow() {
        List<String> texts = shownTexts();
        Assert.assertFalse(texts.contains("Patches"));
        assertInOrder(texts, "Navigation", "Home", "Backup", "Files", "Videos", AppliedPatches.HIDE_REMINDERS, "Ads");
        assertInOrder(sectionTexts("Home"), AppliedPatches.HIDE_HOME_SHORTCUTS, AppliedPatches.HIDE_HOME_FEED,
                AppliedPatches.REMOVE_RECENT_PANEL);
        assertInOrder(sectionTexts("Backup"), AppliedPatches.SHOW_BACKUP_COUNT,
                AppliedPatches.HIDE_PENDING_BACKUP_CARD);
        assertInOrder(sectionTexts("Files"), AppliedPatches.MULTI_LINE_FILE_NAMES,
                AppliedPatches.SORT_BY_ORIGINAL_DATE);
        assertInOrder(sectionTexts("Videos"), AppliedPatches.HIDE_VIDEO_RECOMMENDATIONS, AppliedPatches.UNLOCK_PREMIUM);
        assertInOrder(sectionTexts("Ads"), AppliedPatches.HIDE_ADS, AppliedPatches.HIDE_PROMOTIONS);
    }

    private static void assertInOrder(List<String> texts, String... expected) {
        int previous = -1;
        for (String text : expected) {
            int index = texts.indexOf(text);
            Assert.assertTrue(text + " is missing", index >= 0);
            Assert.assertTrue(text + " is out of order", index > previous);
            previous = index;
        }
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void searchesOnceEveryPatchIsApplied() {
        Assert.assertTrue(shownTexts().contains("Search settings"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void persistsRestartSwitchAndRequestsRestart() {
        showSection("Home");
        clickText(AppliedPatches.HIDE_HOME_SHORTCUTS);
        Assert.assertFalse(PatchSettings.isHomeShortcutsHidden());
        Assert.assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
        Assert.assertTrue(ViewTexts.latestDialogTexts().contains("TeraBox must restart to apply the change"));
        Assert.assertTrue(ViewTexts.latestDialogTexts().contains("Later"));
        Assert.assertTrue(ViewTexts.latestDialogTexts().contains("Restart"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void requestsRestartAfterShowingHomeFeed() {
        showSection("Home");
        clickText(AppliedPatches.HIDE_HOME_FEED);
        Assert.assertFalse(PatchSettings.isHomeFeedHidden());
        Assert.assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void listsNavigationSettingsFirst() {
        assertInOrder(shownTexts(), "Navigation", "Home");
        assertInOrder(sectionTexts("Navigation"), "Start page", StartPage.HOME.label, NavigationTab.HOME.title(),
                NavigationTab.TERA_AI.title(), NavigationTab.DISCOVER.title());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void savesChosenStartPageAndRequestsRestart() {
        showSection("Navigation");
        clickText("Start page");
        Shadows.shadowOf(ShadowAlertDialog.getLatestAlertDialog()).clickOnItem(StartPage.FILES.ordinal());
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        Assert.assertEquals(StartPage.FILES, StartPage.saved());
        Assert.assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void hidesHomeTabAndRequestsRestart() {
        showSection("Navigation");
        clickText(NavigationTab.HOME.title());
        Assert.assertTrue(NavigationTab.HOME.isHidden());
        Assert.assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsFilesAsStartPageOnceHomeIsHidden() {
        showSection("Navigation");
        TextView value = startPageValue();
        Assert.assertEquals(StartPage.HOME.label, value.getText().toString());
        clickText(NavigationTab.HOME.title());
        Assert.assertEquals(StartPage.FILES.label, value.getText().toString());
        showSection("Navigation");
        Assert.assertEquals(StartPage.FILES.label, startPageValue().getText().toString());
        clickText("Start page");
        Assert.assertEquals(1, ShadowAlertDialog.getLatestAlertDialog().getListView().getCount());
    }

    private static TextView startPageValue() {
        for (TextView candidate : latestDialogTextViews()) {
            if ("Start page".contentEquals(candidate.getText())) {
                ViewGroup row = (ViewGroup) candidate.getParent().getParent();
                return (TextView) row.getChildAt(row.getChildCount() - 1);
            }
        }
        throw new AssertionError("No Start page row");
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void requestsRestartAfterDisablingBackupCount() {
        showSection("Backup");
        clickText(AppliedPatches.SHOW_BACKUP_COUNT);
        Assert.assertFalse(PatchSettings.isBackupCountShown());
        Assert.assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void requestsRestartAfterDisablingMultiLineFileNames() {
        showSection("Files");
        clickText(AppliedPatches.MULTI_LINE_FILE_NAMES);
        Assert.assertFalse(PatchSettings.isFileNamesMultiLine());
        Assert.assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsPendingBackupCardWithoutRestartDialog() {
        showSection("Backup");
        clickText(AppliedPatches.HIDE_PENDING_BACKUP_CARD);
        Assert.assertFalse(PatchSettings.isPendingBackupCardHidden());
        Assert.assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showsRemindersWithoutRestartDialog() {
        showDialog();
        clickText(AppliedPatches.HIDE_REMINDERS);
        Assert.assertFalse(PatchSettings.areRemindersHidden());
        Assert.assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void persistsLiveSwitchWithoutRestartDialog() {
        showSection("Home");
        clickText(AppliedPatches.REMOVE_RECENT_PANEL);
        Assert.assertFalse(PatchSettings.isRecentPanelRemoved());
        Assert.assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void resetsSwitchesAndRequestsRestart() {
        PatchSettings.setEnabled(AppliedPatches.HIDE_HOME_SHORTCUTS, false);
        showDialog();
        clickText("Reset to defaults");
        Assert.assertTrue(ViewTexts.latestDialogTexts().contains("Reset to defaults?"));
        Assert.assertTrue(ViewTexts.latestDialogTexts().contains("Restores every setting to its default"));
        clickText("Reset");
        Assert.assertTrue(PatchSettings.isHomeShortcutsHidden());
        Assert.assertTrue(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void skipsRestartPromptWhenResetChangesOnlyLiveSwitches() {
        PatchSettings.setEnabled(AppliedPatches.REMOVE_RECENT_PANEL, false);
        showDialog();
        clickText("Reset to defaults");
        clickText("Reset");
        Assert.assertTrue(PatchSettings.isRecentPanelRemoved());
        Assert.assertFalse(ViewTexts.latestDialogTexts().contains("Restart required"));
    }

    @Test
    public void omitsAppliedPatchesSectionWhenNothingIsApplied() {
        Assert.assertFalse(shownTexts().contains("Applied patches"));
    }

}
