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
package app.hxreborn.extension.protonvpn.splittunneling;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import android.Manifest;
import android.app.Activity;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.protonvpn.settings.VpnSettings;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowPackageManager;
import org.robolectric.shadows.ShadowToast;

@RunWith(RobolectricTestRunner.class)
public final class SplitTunnelingRuleEditorTest {

    private static final long PREVIEW_TIMEOUT_MS = 5000;

    private static final long PREVIEW_POLL_MS = 10;

    private static final int SAVED_MATCH_COUNT = 4;

    private static final int CHIP_AREA_WIDTH_PX = 1000;

    private static final String BANK_APP = "com.example.bank";

    public static final class UnreadableAppsActivity extends Activity {

        @Override
        public Context getApplicationContext() {
            return new ContextWrapper(super.getApplicationContext()) {

                @Override
                public PackageManager getPackageManager() {
                    throw new IllegalStateException("The package manager is down");
                }

            };
        }

    }

    private Activity activity;

    private final Object resultHandler = new Object();

    @Before
    public void openAnActivityWithoutRules() {
        SplitTunnelingReconnect.captureResultHandler(null);
        ShadowLog.clear();
        final Context context = PatchedBuild.useApplicationContext();
        context.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
        this.activity = Robolectric.buildActivity(Activity.class).setup().get();
    }

    private void installBankApp() {
        installApp(BANK_APP);
    }

    private void installApp(String packageName) {
        final ShadowPackageManager packages = shadowOf(this.activity.getPackageManager());
        final PackageInfo info = new PackageInfo();
        info.packageName = packageName;
        info.applicationInfo = new ApplicationInfo();
        info.applicationInfo.packageName = packageName;
        info.applicationInfo.nonLocalizedLabel = packageName;
        info.requestedPermissions = new String[] { Manifest.permission.INTERNET };
        info.requestedPermissionsFlags = new int[] { PackageInfo.REQUESTED_PERMISSION_GRANTED };
        packages.installPackage(info);
        final ComponentName launcher = new ComponentName(packageName, packageName + ".Main");
        packages.addActivityIfNotPresent(launcher);
        final IntentFilter filter = new IntentFilter(Intent.ACTION_MAIN);
        filter.addCategory(Intent.CATEGORY_LAUNCHER);
        packages.addIntentFilterForActivity(launcher, filter);
    }

    private static TextView findText(View root, String text) {
        if (root instanceof TextView && text.contentEquals(((TextView) root).getText())) {
            return (TextView) root;
        }
        if (root instanceof ViewGroup) {
            final ViewGroup group = (ViewGroup) root;
            for (int index = 0; index < group.getChildCount(); index++) {
                final TextView found = findText(group.getChildAt(index), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static EditText findEditText(View root) {
        if (root instanceof EditText) {
            return (EditText) root;
        }
        if (root instanceof ViewGroup) {
            final ViewGroup group = (ViewGroup) root;
            for (int index = 0; index < group.getChildCount(); index++) {
                final EditText found = findEditText(group.getChildAt(index));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static View findDescribed(View root, String description) {
        if (description.contentEquals(String.valueOf(root.getContentDescription()))) {
            return root;
        }
        if (root instanceof ViewGroup) {
            final ViewGroup group = (ViewGroup) root;
            for (int index = 0; index < group.getChildCount(); index++) {
                final View found = findDescribed(group.getChildAt(index), description);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static View awaitDescribed(View root, String description) throws InterruptedException {
        final long deadline = System.currentTimeMillis() + PREVIEW_TIMEOUT_MS;
        while (System.currentTimeMillis() < deadline) {
            ShadowLooper.idleMainLooper();
            final View found = findDescribed(root, description);
            if (found != null) {
                return found;
            }
            Thread.sleep(PREVIEW_POLL_MS);
        }
        return null;
    }

    private static TextView awaitText(View root, String text) throws InterruptedException {
        final long deadline = System.currentTimeMillis() + PREVIEW_TIMEOUT_MS;
        while (System.currentTimeMillis() < deadline) {
            ShadowLooper.idleMainLooper();
            final TextView found = findText(root, text);
            if (found != null) {
                return found;
            }
            Thread.sleep(PREVIEW_POLL_MS);
        }
        return null;
    }

    @Test
    public void dismissesTheDialogBeforeReportingTheSavedRules() {
        final List<Boolean> dialogShowingWhenReported = new ArrayList<>();
        SplitTunnelingRuleEditor.show(this.activity,
                () -> dialogShowingWhenReported.add(ShadowDialog.getLatestDialog().isShowing()));
        final Dialog dialog = ShadowDialog.getLatestDialog();
        final TextView save = findText(dialog.getWindow().getDecorView(), "Save");
        assertNotNull(save);

        save.performClick();

        assertEquals(1, dialogShowingWhenReported.size());
        assertFalse(dialogShowingWhenReported.get(0));
    }

    @Test
    public void asksForACustomCategoryWord() {
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });

        assertNotNull(findText(ShadowDialog.getLatestDialog().getWindow().getDecorView(), "Custom category"));
    }

    @Test
    public void showsOneLinePreviewWithoutRules() {
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });

        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        assertNotNull(findText(decor, "No rule set"));
        assertEquals(View.INVISIBLE, findText(decor, "View apps").getVisibility());
    }

    @Test
    public void hidesViewAppsWithoutCollapsingItWhileTheAppsLoad() {
        SplitTunnelingRuleSettings.saveKeywordText("bank");
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });

        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        assertNull(findText(decor, "Reading installed apps..."));
        assertEquals(View.INVISIBLE, findText(decor, "View apps").getVisibility());
    }

    @Test
    public void describesTheAppCountOfEachCategory() throws InterruptedException {
        installBankApp();
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });
        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();

        final View uncategorized = awaitDescribed(decor, "No category, 1 app. Opens the list.");

        assertNotNull(uncategorized);
        assertTrue(uncategorized.isClickable());
        final View games = findDescribed(decor, "Games, no apps");
        assertNotNull(games);
        assertFalse(games.isClickable());
        assertNotNull(findText(decor, "No apps"));
    }

    @Test
    public void showsTheAppsPastTheIconPreviewAsAnOverflowCount() throws InterruptedException {
        for (int index = 0; index < SplitTunnelingCategoryRow.PREVIEW_ICON_COUNT + 2; index++) {
            installApp("com.example.app" + index);
        }
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });
        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();

        assertNotNull(awaitText(decor, "+2"));
    }

    @Test
    public void listsTheAppsOfACategory() throws InterruptedException {
        installBankApp();
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });
        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();

        awaitDescribed(decor, "No category, 1 app. Opens the list.").performClick();

        final View list = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        assertNotNull(findText(list, "No category"));
        assertNotNull(findText(list, "Close"));
    }

    @Test
    public void opensNoListForACategoryWithoutApps() throws InterruptedException {
        installBankApp();
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });
        final Dialog editor = ShadowDialog.getLatestDialog();
        final View decor = editor.getWindow().getDecorView();
        assertNotNull(awaitDescribed(decor, "No category, 1 app. Opens the list."));

        findDescribed(decor, "Games, no apps").performClick();

        assertEquals(editor, ShadowDialog.getLatestDialog());
    }

    @Test
    public void savesTheCategoryTurnedOnWithItsSwitch() {
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });
        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();

        findSwitch(decor, "Games").performClick();
        findText(decor, "Save").performClick();

        assertEquals(EnumSet.of(SplitTunnelingCategory.GAME), SplitTunnelingRuleSettings.categories());
    }

    private static Switch findSwitch(View root, String description) {
        if (root instanceof Switch && description.contentEquals(root.getContentDescription())) {
            return (Switch) root;
        }
        if (root instanceof ViewGroup) {
            final ViewGroup group = (ViewGroup) root;
            for (int index = 0; index < group.getChildCount(); index++) {
                final Switch found = findSwitch(group.getChildAt(index), description);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Test
    public void savesZeroWhenTheLookupSucceedsWithoutMatches() throws InterruptedException {
        SplitTunnelingRuleSettings.saveKeywordText("zzzzz");
        SplitTunnelingRuleSettings.saveMatchCount(SAVED_MATCH_COUNT);
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });
        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();

        assertNotNull(awaitText(decor, "No installed app matches"));
        findText(decor, "Save").performClick();

        assertEquals(0, SplitTunnelingRuleSettings.matchCount());
    }

    @Test
    public void savesTheMatchesOfThePreviewWithTheChangedRules() throws InterruptedException {
        installBankApp();
        SplitTunnelingRuleSettings.saveKeywordText("zzzzz");
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });
        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        findEditText(decor).setText("bank");
        final View bankTag = awaitDescribed(decor, "Add bank");
        assertNotNull(bankTag);
        bankTag.performClick();

        assertNotNull(awaitText(decor, "1 app matches"));
        findText(decor, "Save").performClick();

        assertEquals(Collections.singletonList(BANK_APP), SplitTunnelingRuleSettings.matchedApps());
    }

    @Test
    public void addsATypedPrefixThatIsNoWholeWordOfAnInstalledApp() throws InterruptedException {
        installApp("com.example.banking");
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });
        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        assertNotNull(awaitDescribed(decor, "No category, 1 app. Opens the list."));

        findEditText(decor).setText("bank");
        assertNotNull(findText(decor, "bank" + SplitTunnelingRuleEditor.SUMMARY_SEPARATOR + "1"));
        findDescribed(decor, "Add bank").performClick();
        findText(decor, "Save").performClick();

        assertEquals(Collections.singletonList("bank"), SplitTunnelingRuleSettings.keywords());
        assertEquals(Collections.singletonList("com.example.banking"), SplitTunnelingRuleSettings.matchedApps());
    }

    @Test
    public void showsAnErrorAndSavesAnUnknownCountWhenTheLookupFails() throws InterruptedException {
        final Activity unreadable = Robolectric.buildActivity(UnreadableAppsActivity.class).setup().get();
        SplitTunnelingRuleSettings.saveKeywordText("zzzzz");
        SplitTunnelingRuleSettings.saveMatchCount(SAVED_MATCH_COUNT);
        SplitTunnelingRuleEditor.show(unreadable, () -> {
        });
        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();

        assertNotNull(awaitText(decor, "Could not read installed apps"));
        assertNull(findText(decor, "No installed app matches"));
        findText(decor, "Save").performClick();

        assertEquals(SplitTunnelingRuleSettings.UNKNOWN_MATCH_COUNT, SplitTunnelingRuleSettings.matchCount());
    }

    @Test
    public void asksTheAppToReconnectWhenSavedRulesMatchOtherApps() throws InterruptedException {
        installBankApp();
        SplitTunnelingReconnect.captureResultHandler(this.resultHandler);

        saveKeywordRule("bank");

        assertTrue(reconnectRequested());
        assertEquals("Saved", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void tellsToReconnectWhenNoSplitTunnelingScreenIsReady() throws InterruptedException {
        installBankApp();

        saveKeywordRule("bank");

        assertFalse(reconnectRequested());
        assertEquals("Saved. Reconnect to apply", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void asksNoReconnectWhenSavedRulesMatchTheSameApps() throws InterruptedException {
        installBankApp();
        SplitTunnelingRuleSettings.saveKeywordText("bank");
        SplitTunnelingRuleSettings.saveMatches(Collections.emptySet(), Collections.singletonList("bank"),
                Collections.singletonList(new SplitTunnelingApp(BANK_APP, BANK_APP, ApplicationInfo.CATEGORY_UNDEFINED,
                        EnumSet.noneOf(SplitTunnelingCategory.class))));
        SplitTunnelingReconnect.captureResultHandler(this.resultHandler);

        saveKeywordRule("bank");

        assertFalse(reconnectRequested());
        assertEquals("Saved", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void keepsTheReconnectInstructionWhenTheAppsCouldNotBeRead() throws InterruptedException {
        final Activity unreadable = Robolectric.buildActivity(UnreadableAppsActivity.class).setup().get();
        SplitTunnelingReconnect.captureResultHandler(this.resultHandler);
        SplitTunnelingRuleSettings.saveKeywordText("zzzzz");
        SplitTunnelingRuleEditor.show(unreadable, () -> {
        });
        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();

        assertNotNull(awaitText(decor, "Could not read installed apps"));
        findText(decor, "Save").performClick();

        assertFalse(reconnectRequested());
        assertEquals("Saved. Reconnect to apply", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void keepsTheReconnectInstructionWhenSavedBeforeTheAppsLoad() {
        installBankApp();
        SplitTunnelingRuleSettings.saveKeywordText("bank");
        SplitTunnelingReconnect.captureResultHandler(this.resultHandler);
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });
        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();

        findText(decor, "Save").performClick();

        assertFalse(reconnectRequested());
        assertEquals("Saved. Reconnect to apply", ShadowToast.getTextOfLatestToast());
    }

    private void saveKeywordRule(String keyword) throws InterruptedException {
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });
        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        if (!SplitTunnelingRuleSettings.keywords().contains(keyword)) {
            findEditText(decor).setText(keyword);
            final View tag = awaitDescribed(decor, "Add " + keyword);
            assertNotNull(tag);
            tag.performClick();
        }
        assertNotNull(awaitText(decor, "1 app matches"));
        findText(decor, "Save").performClick();
    }

    private static boolean reconnectRequested() {
        for (ShadowLog.LogItem item : ShadowLog.getLogsForTag(VpnSettings.LOG_TAG)) {
            if (SplitTunnelingReconnect.RECONNECT_REQUESTED.equals(item.msg)) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void mirrorsTheWordChipsInRightToLeftLayouts() {
        this.activity.getApplicationInfo().flags |= ApplicationInfo.FLAG_SUPPORTS_RTL;
        SplitTunnelingRuleSettings.saveKeywordText("alpha, beta");
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });
        ShadowLooper.idleMainLooper();
        final View decor = ShadowDialog.getLatestDialog().getWindow().getDecorView();
        final View chip = (View) findDescribed(decor, "Remove alpha").getParent();
        final View chips = (View) chip.getParent();

        chips.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        chips.measure(View.MeasureSpec.makeMeasureSpec(CHIP_AREA_WIDTH_PX, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        chips.layout(0, 0, CHIP_AREA_WIDTH_PX, chips.getMeasuredHeight());

        assertEquals(CHIP_AREA_WIDTH_PX, chip.getRight());
    }

    @Test
    public void boundsTheVisibleHeightOfTheKeywordField() {
        SplitTunnelingRuleSettings.saveKeywordText("a, b, c, d, e, f, g, h");
        SplitTunnelingRuleEditor.show(this.activity, () -> {
        });

        final EditText keywords = findEditText(ShadowDialog.getLatestDialog().getWindow().getDecorView());

        assertNotNull(keywords);
        assertTrue(keywords.getMaxLines() < Integer.MAX_VALUE);
    }

}
