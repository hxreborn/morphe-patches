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
package app.hxreborn.extension.viber.settings;

import android.app.AlertDialog;
import android.app.Dialog;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.shared.glass.NavigationBarPage;
import app.hxreborn.extension.viber.PatchSettings;
import app.hxreborn.extension.viber.chatbackup.BackupInterval;
import app.hxreborn.extension.viber.chatbackup.BackupKeep;
import app.hxreborn.extension.viber.folders.StartFolder;
import app.hxreborn.extension.viber.folders.StartFolderTest;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = PatchesSettingsActivityTest.HostIcons.class)
@SuppressWarnings("deprecation")
public final class PatchesSettingsActivityTest {

    private static final String ADS_TITLE = "Hide ads";

    private static final String ADS_DESCRIPTION = "Removes ads from the feed.";

    private static final String PLUS_TITLE = "Alternative icons";

    private static final String PLUS_DESCRIPTION = "Uses selected icons.";

    private static final String PICKER_TITLE = "Filter read business chats";

    private static final String RESTART_TITLE = "Restart required";

    private static final long PICKER_TIMEOUT_MS = 5000;

    private static final String BACKUP_NOTE = "Each backup is an unencrypted zip in Viber's local backup format";

    private static final String BACKUP_TREE = "content://com.android.externalstorage.documents/tree/primary%3ABackups%2FViber";

    @After
    public void deleteMessagesDatabase() {
        RuntimeEnvironment.getApplication().deleteDatabase("viber_messages");
    }

    @Test
    public void answerNotAppliedForEverySettingBeforePatchesAreApplied() {
        for (PatchSetting setting : PatchSetting.values()) {
            Assert.assertFalse(setting.name(), setting.applied());
        }
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void answerAppliedAndInjectedTitleForEverySetting() {
        List<String> titles = new ArrayList<>();
        for (PatchSetting setting : PatchSetting.values()) {
            Assert.assertTrue(setting.name(), setting.applied());
            titles.add(setting.title());
        }

        Assert.assertEquals(Arrays.asList("Remove chat payment actions", "Remove deleted message notices",
                "Keep deleted messages", "Keep edit history", "Chat backup to file", "Hide image remix",
                "Remove typing privacy banner", "Remove list gaps", "Disable AI features", "Compact ChatGPT replies",
                "Injected disappearing media title", "Injected business name", "Ignore accents in contact search",
                "Snooze chats forever", "Mute reaction sound", "Injected folder title",
                "Injected foldered groups title", "Injected start folder title", "Injected folder limit title",
                "Hide ads", "Injected promotions title", "Hide navigation buttons",
                "Floating navigation bar", "Hide More screen items", "Injected online status title",
                "Injected media privacy title", "Disable analytics", "Injected secondary device title",
                PLUS_TITLE), titles);
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showNavigationBarPageWhileFloatingBarIsOn() {
        List<String> texts = shownTexts();

        Assert.assertTrue(texts.contains(NavigationBarPage.TITLE));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showOneChatBackupsRowInsteadOfBackupRows() {
        List<String> texts = shownTexts();

        Assert.assertTrue(texts.contains("Chat backups"));
        Assert.assertFalse(texts.contains("Back up chats"));
        Assert.assertFalse(texts.contains("Restore chats"));
        Assert.assertFalse(texts.contains("Interval"));
        Assert.assertFalse(texts.contains("Folder"));
    }

    @Test
    public void hideChatBackupsRowWhenChatBackupIsNotApplied() {
        List<String> texts = shownTexts();

        Assert.assertFalse(texts.contains("Chat backups"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showManualAndScheduledSectionsOnChatBackupsScreen() {
        List<String> texts = textsOf(openChatBackupsScreen());

        Assert.assertTrue(texts.contains("Manual"));
        Assert.assertTrue(texts.contains("Back up chats"));
        Assert.assertTrue(texts.contains("Restore chats"));
        Assert.assertTrue(texts.contains("Scheduled"));
        Assert.assertTrue(texts.contains("Interval"));
        Assert.assertTrue(texts.contains("Off"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void hideFolderMaximumAndLastBackupWhileIntervalIsOff() {
        List<String> texts = textsOf(openChatBackupsScreen());

        Assert.assertFalse(texts.contains("Folder"));
        Assert.assertFalse(texts.contains("Maximum backups"));
        Assert.assertFalse(texts.contains("Last backup"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showScheduleRowsOnceIntervalIsSet() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setAutoBackupHours(BackupInterval.HOUR.hours());
        PatchSettings.chooseAutoBackupTree(BACKUP_TREE);

        List<String> texts = textsOf(openChatBackupsScreen());

        Assert.assertTrue(texts.contains("1 hour"));
        Assert.assertTrue(texts.contains("Folder"));
        Assert.assertTrue(texts.contains("Viber"));
        Assert.assertTrue(texts.contains("Maximum backups"));
        Assert.assertTrue(texts.contains("5"));
        Assert.assertTrue(texts.contains("Last backup"));
        Assert.assertTrue(texts.contains("Never"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showBackupNoteUnderScheduleOnceIntervalIsSet() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setAutoBackupHours(BackupInterval.HOUR.hours());
        PatchSettings.chooseAutoBackupTree(BACKUP_TREE);

        PatchesSettingsActivity activity = openChatBackupsScreen();
        View note = findText(activity.getWindow().getDecorView(), BACKUP_NOTE);

        Assert.assertEquals(View.VISIBLE, note.getVisibility());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void hideBackupNoteWhileIntervalIsOff() {
        PatchesSettingsActivity activity = openChatBackupsScreen();
        View note = findText(activity.getWindow().getDecorView(), BACKUP_NOTE);

        Assert.assertEquals(View.GONE, note.getVisibility());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showNotSetFolderWhenIntervalHasNoFolder() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setAutoBackupHours(BackupInterval.SIX_HOURS.hours());

        List<String> texts = textsOf(openChatBackupsScreen());

        Assert.assertTrue(texts.contains("Folder"));
        Assert.assertTrue(texts.contains("Not set"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showLastBackupResultAndTime() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setAutoBackupHours(BackupInterval.HOUR.hours());
        PatchSettings.chooseAutoBackupTree(BACKUP_TREE);
        PatchSettings.recordAutoBackup(System.currentTimeMillis(), "folder_access_lost");

        List<String> texts = textsOf(openChatBackupsScreen());

        Assert.assertTrue(texts.stream().anyMatch((text) -> text.startsWith("Folder access lost, ")));
        Assert.assertFalse(texts.contains("Never"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void saveChosenIntervalWithoutRestartPrompt() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.chooseAutoBackupTree(BACKUP_TREE);
        PatchesSettingsActivity activity = openChatBackupsScreen();
        clickableParent(findText(activity.getWindow().getDecorView(), "Interval")).performClick();
        AlertDialog picker = (AlertDialog) ShadowDialog.getLatestDialog();

        picker.getListView().performItemClick(null, BackupInterval.SIX_HOURS.ordinal(), 0);
        ShadowLooper.idleMainLooper();

        Assert.assertEquals(BackupInterval.SIX_HOURS.hours(), PatchSettings.autoBackupHours());
        Assert.assertNotNull(findText(activity.getWindow().getDecorView(), "6 hours"));
        Assert.assertNotNull(findText(activity.getWindow().getDecorView(), "Maximum backups"));
        Assert.assertNotEquals(RESTART_TITLE, latestDialogTitle());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void hideScheduleRowsAgainWhenIntervalIsTurnedOff() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setAutoBackupHours(BackupInterval.HOUR.hours());
        PatchSettings.chooseAutoBackupTree(BACKUP_TREE);
        PatchesSettingsActivity activity = openChatBackupsScreen();
        clickableParent(findText(activity.getWindow().getDecorView(), "Interval")).performClick();
        AlertDialog picker = (AlertDialog) ShadowDialog.getLatestDialog();

        picker.getListView().performItemClick(null, BackupInterval.OFF.ordinal(), 0);
        ShadowLooper.idleMainLooper();

        Assert.assertEquals(0, PatchSettings.autoBackupHours());
        Assert.assertNull(findText(activity.getWindow().getDecorView(), "Maximum backups"));
        Assert.assertNull(findText(activity.getWindow().getDecorView(), "Last backup"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void saveChosenMaximumAndShowItInTheRow() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setAutoBackupHours(BackupInterval.HOUR.hours());
        PatchSettings.chooseAutoBackupTree(BACKUP_TREE);
        PatchesSettingsActivity activity = openChatBackupsScreen();
        clickableParent(findText(activity.getWindow().getDecorView(), "Maximum backups")).performClick();
        AlertDialog picker = (AlertDialog) ShadowDialog.getLatestDialog();

        picker.getListView().performItemClick(null, 0, 0);
        ShadowLooper.idleMainLooper();

        Assert.assertEquals(BackupKeep.UNLIMITED, PatchSettings.autoBackupKeep());
        Assert.assertNotNull(findText(activity.getWindow().getDecorView(), "Unlimited"));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void dropNavigationBarPageWhenFloatingBarTurnsOff() {
        PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        View root = activity.getWindow().getDecorView();

        clickableParent(findText(root, "Floating navigation bar")).performClick();

        Assert.assertNull(findText(activity.getWindow().getDecorView(), NavigationBarPage.TITLE));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void keepOtherSectionsWhenFloatingBarTurnsOff() {
        PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        View root = activity.getWindow().getDecorView();
        View adsRow = findText(root, ADS_TITLE);

        clickableParent(findText(root, "Floating navigation bar")).performClick();

        Assert.assertSame(adsRow, findText(activity.getWindow().getDecorView(), ADS_TITLE));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void listOfferedTabsAndHideAllButCallsByDefault() {
        AlertDialog picker = openHiddenTabPicker();

        Assert.assertEquals(PatchSettings.offeredTabs().size(), picker.getListView().getCount());
        Assert.assertEquals(EnumSet.complementOf(EnumSet.of(HomeTab.CALLS)), PatchSettings.hiddenTabs());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void listOnlyTabsViberOffers() {
        PatchSettings.showTab(HomeTab.CALLS, true);
        PatchSettings.showTab(HomeTab.CHATGPT, true);
        PatchSettings.showTab(HomeTab.PAY, false);

        AlertDialog picker = openHiddenTabPicker();

        Assert.assertEquals(List.of("Calls", "ChatGPT"),
                List.of(picker.getListView().getItemAtPosition(0), picker.getListView().getItemAtPosition(1)));
        Assert.assertEquals(2, picker.getListView().getCount());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showOnlyOfferedTabsThatAreNotHidden() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertTrue(PatchSettings.showTab(HomeTab.CALLS, true));
        Assert.assertFalse(PatchSettings.showTab(HomeTab.CHATGPT, true));
        Assert.assertFalse(PatchSettings.showTab(HomeTab.PAY, false));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void hideCheckedTabAndAskForRestart() {
        AlertDialog picker = openHiddenTabPicker();

        picker.getListView().performItemClick(null, HomeTab.CALLS.ordinal(), HomeTab.CALLS.ordinal());
        picker.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        Assert.assertTrue(PatchSettings.isHidden(HomeTab.CALLS));
        Assert.assertEquals(RESTART_TITLE, latestDialogTitle());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void saveUnchangedHiddenTabsWithoutRestartPrompt() {
        AlertDialog picker = openHiddenTabPicker();

        picker.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        Assert.assertNotEquals(RESTART_TITLE, latestDialogTitle());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showDefaultMaximumOfFiveBackups() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());

        Assert.assertEquals(5, PatchSettings.autoBackupKeep());
        Assert.assertEquals(0, PatchSettings.autoBackupHours());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showOneHeaderForSwitchesSharingSection() {
        List<String> texts = shownTexts();

        Assert.assertEquals(1, Collections.frequency(texts, "Chats"));
    }

    @Test
    public void showNoSwitchSectionBeforePatchesAreApplied() {
        List<String> texts = shownTexts();

        Assert.assertFalse(texts.contains("Ads"));
        Assert.assertFalse(texts.contains("Privacy"));
        Assert.assertFalse(texts.contains("Applied patches"));
    }

    @Test
    @Config(shadows = OnlyAdsApplied.class)
    public void showSwitchOnlyForAppliedPatch() {
        List<String> texts = shownTexts();

        int sectionIndex = texts.indexOf("Ads");
        Assert.assertEquals(Arrays.asList("Ads", ADS_TITLE, ADS_DESCRIPTION),
                texts.subList(sectionIndex, sectionIndex + 3));
        Assert.assertFalse(texts.contains("Privacy"));
        Assert.assertFalse(texts.contains("Navigation"));
    }

    @Test
    @Config(shadows = OnlyPlusApplied.class)
    public void showInjectedPlusMetadataInMenu() {
        List<String> texts = shownTexts();

        int sectionIndex = texts.indexOf("App");
        Assert.assertEquals(Arrays.asList("App", PLUS_TITLE, PLUS_DESCRIPTION),
                texts.subList(sectionIndex, sectionIndex + 3));
    }

    @Test
    @Config(shadows = OnlyBusinessChatsApplied.class)
    public void showInjectedBusinessMetadataAndChatPicker() {
        List<String> texts = shownTexts();

        Assert.assertTrue(texts.contains("Chats"));
        Assert.assertTrue(texts.contains("Business chats"));
        Assert.assertFalse(texts.contains("Ads"));
        int titleIndex = texts.indexOf("Injected business name");
        Assert.assertEquals("Injected business description.", texts.get(titleIndex + 1));
        Assert.assertEquals(1, Collections.frequency(texts, "Injected business name"));
    }

    @Test
    @Config(shadows = OnlyBusinessChatsApplied.class)
    public void saveUnchangedBusinessChatsWithoutRestartPrompt() {
        AlertDialog picker = openBusinessChatPicker();

        picker.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        Assert.assertNotEquals(RESTART_TITLE, latestDialogTitle());
    }

    @Test
    @Config(shadows = OnlyBusinessChatsApplied.class)
    public void saveChangedBusinessChatsAsksForRestart() {
        AlertDialog picker = openBusinessChatPicker();

        picker.getListView().performItemClick(null, 0, 0);
        picker.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
        ShadowLooper.idleMainLooper();

        Assert.assertEquals(RESTART_TITLE, latestDialogTitle());
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showStartFolderDescriptionInSettingsRow() {
        List<String> texts = shownTexts();

        int titleIndex = texts.indexOf("Injected start folder title");
        Assert.assertEquals("Opens Chats in the selected folder.", texts.get(titleIndex + 1));
    }

    @Test
    @Config(shadows = EveryPatchApplied.class)
    public void showFirstSentenceOfMediaPrivacyDescriptionInSettingsRow() {
        List<String> texts = shownTexts();

        int titleIndex = texts.indexOf("Injected media privacy title");
        Assert.assertEquals("Injected media privacy description.", texts.get(titleIndex + 1));
    }

    @Test
    @Config(shadows = { EveryPatchApplied.class, StartFolderTest.HostFolderAccess.class },
            instrumentedPackages = "app.hxreborn.extension.viber")
    public void askForRestartAfterChangingStartFolder() {
        AlertDialog picker = openStartFolderPicker();

        picker.getListView().performItemClick(null, 1, 1);

        Assert.assertEquals("Unread", PatchSettings.startFolder());
        Assert.assertEquals(RESTART_TITLE, latestDialogTitle());
    }

    @Test
    @Config(shadows = { EveryPatchApplied.class, StartFolderTest.HostFolderAccess.class },
            instrumentedPackages = "app.hxreborn.extension.viber")
    public void dismissUnchangedStartFolderWithoutRestartPrompt() {
        AlertDialog picker = openStartFolderPicker();

        picker.getListView().performItemClick(null, 0, 0);

        Assert.assertFalse(picker.isShowing());
        Assert.assertNotEquals(RESTART_TITLE, latestDialogTitle());
    }

    @SuppressWarnings("resource")
    private static AlertDialog openStartFolderPicker() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.setStartFolder("All");
        StartFolder.initialIndex(Arrays.asList("All", "Unread"), -1, new Object());
        PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        clickableParent(findText(activity.getWindow().getDecorView(), "Injected start folder title")).performClick();
        return (AlertDialog) ShadowDialog.getLatestDialog();
    }

    @SuppressWarnings("resource")
    private static AlertDialog openHiddenTabPicker() {
        PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        clickableParent(findText(activity.getWindow().getDecorView(), "Hide navigation buttons")).performClick();
        return (AlertDialog) ShadowDialog.getLatestDialog();
    }

    @SuppressWarnings("resource")
    private static AlertDialog openBusinessChatPicker() {
        createBusinessChat();
        PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        clickableParent(findText(activity.getWindow().getDecorView(), "Business chats")).performClick();
        long deadline = System.currentTimeMillis() + PICKER_TIMEOUT_MS;
        while (!PICKER_TITLE.equals(latestDialogTitle()) && System.currentTimeMillis() < deadline) {
            ShadowLooper.idleMainLooper();
            Thread.yield();
        }
        Assert.assertEquals(PICKER_TITLE, latestDialogTitle());
        return (AlertDialog) ShadowDialog.getLatestDialog();
    }

    @SuppressWarnings({ "ResultOfMethodCallIgnored", "DataFlowIssue" })
    private static void createBusinessChat() {
        File path = RuntimeEnvironment.getApplication().getDatabasePath("viber_messages");
        path.getParentFile().mkdirs();
        try (SQLiteDatabase database = SQLiteDatabase.openOrCreateDatabase(path, null)) {
            database
                .execSQL("CREATE TABLE conversations (_id INTEGER PRIMARY KEY, name TEXT, deleted INTEGER DEFAULT 0, "
                        + "conversation_type INTEGER DEFAULT 0, business_inbox_flags INTEGER DEFAULT 1, "
                        + "participant_id_1 INTEGER)");
            database.execSQL("CREATE TABLE participants_info (_id INTEGER PRIMARY KEY, contact_name TEXT, "
                    + "viber_name TEXT)");
            database.execSQL("INSERT INTO conversations (_id, name) VALUES (1, 'Shop')");
        }
    }

    private static String latestDialogTitle() {
        Dialog dialog = ShadowDialog.getLatestDialog();
        if (dialog == null) {
            return null;
        }
        CharSequence title = Shadows.shadowOf(dialog).getTitle();
        return (title != null) ? title.toString() : null;
    }

    private static View findText(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                View found = findText(group.getChildAt(index), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static View clickableParent(View view) {
        View current = view;
        while (!current.hasOnClickListeners()) {
            current = (View) current.getParent();
        }
        return current;
    }

    @SuppressWarnings("resource")
    private static PatchesSettingsActivity openChatBackupsScreen() {
        Settings.Global.putFloat(RuntimeEnvironment.getApplication().getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 0f);
        PatchesSettingsActivity activity = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get();
        clickableParent(findText(activity.getWindow().getDecorView(), "Chat backups")).performClick();
        ShadowLooper.idleMainLooper();
        return activity;
    }

    private static List<String> textsOf(PatchesSettingsActivity activity) {
        List<String> texts = new ArrayList<>();
        collectTexts(activity.getWindow().getDecorView(), texts);
        return texts;
    }

    private static List<String> shownTexts() {
        View root = Robolectric.buildActivity(PatchesSettingsActivity.class).setup().get().getWindow().getDecorView();
        List<String> texts = new ArrayList<>();
        collectTexts(root, texts);
        return texts;
    }

    private static void collectTexts(View view, List<String> texts) {
        if (view instanceof TextView textView && !textView.getText().isEmpty()) {
            texts.add(textView.getText().toString());
        }
        if (view instanceof ViewGroup group) {
            for (int index = 0; index < group.getChildCount(); index++) {
                collectTexts(group.getChildAt(index), texts);
            }
        }
    }

    @Implements(value = SettingsStyle.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class HostIcons {

        @Implementation
        protected Drawable hostIcon(String name, int tint) {
            return new ColorDrawable(tint);
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class OnlyAdsApplied {

        @Implementation
        protected static boolean hideAds() {
            return true;
        }

        @Implementation
        protected static String hideAdsName() {
            return ADS_TITLE;
        }

        @Implementation
        protected static String hideAdsDescription() {
            return ADS_DESCRIPTION;
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class OnlyPlusApplied {

        @Implementation
        protected static boolean unlockViberPlus() {
            return true;
        }

        @Implementation
        protected static String unlockViberPlusName() {
            return PLUS_TITLE;
        }

        @Implementation
        protected static String unlockViberPlusDescription() {
            return PLUS_DESCRIPTION;
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class OnlyBusinessChatsApplied {

        @Implementation
        protected static boolean filterBusinessChats() {
            return true;
        }

        @Implementation
        protected static String filterBusinessChatsName() {
            return "Injected business name";
        }

        @Implementation
        protected static String filterBusinessChatsDescription() {
            return "Injected business description.";
        }

    }

    @Implements(value = AppliedPatches.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class EveryPatchApplied {

        @Implementation
        protected static boolean removeListGaps() {
            return true;
        }

        @Implementation
        protected static String removeListGapsName() {
            return "Remove list gaps";
        }

        @Implementation
        protected static String removeListGapsDescription() {
            return "Removes list gaps and extra scrolling.";
        }

        @Implementation
        protected static boolean removeTypingPrivacyBanner() {
            return true;
        }

        @Implementation
        protected static String removeTypingPrivacyBannerName() {
            return "Remove typing privacy banner";
        }

        @Implementation
        protected static String removeTypingPrivacyBannerDescription() {
            return "Removes typing privacy promotions.";
        }

        @Implementation
        protected static boolean startFolder() {
            return true;
        }

        @Implementation
        protected static String startFolderName() {
            return "Injected start folder title";
        }

        @Implementation
        protected static String startFolderDescription() {
            return "Opens Chats in the selected folder.";
        }

        @Implementation
        protected static boolean hideFolderedGroups() {
            return true;
        }

        @Implementation
        protected static String hideFolderedGroupsName() {
            return "Injected foldered groups title";
        }

        @Implementation
        protected static String hideFolderedGroupsDescription() {
            return "Injected hideFolderedGroups description.";
        }

        @Implementation
        protected static boolean unfiledChats() {
            return true;
        }

        @Implementation
        protected static String unfiledChatsName() {
            return "Injected folder title";
        }

        @Implementation
        protected static String unfiledChatsDescription() {
            return "Injected unfiledChats description.";
        }

        @Implementation
        protected static boolean disableAiFeatures() {
            return true;
        }

        @Implementation
        protected static String disableAiFeaturesName() {
            return "Disable AI features";
        }

        @Implementation
        protected static String disableAiFeaturesDescription() {
            return "Injected disableAiFeatures description.";
        }

        @Implementation
        protected static boolean compactChatGptReplies() {
            return true;
        }

        @Implementation
        protected static String compactChatGptRepliesName() {
            return "Compact ChatGPT replies";
        }

        @Implementation
        protected static String compactChatGptRepliesDescription() {
            return "Injected compactChatGptReplies description.";
        }

        @Implementation
        protected static boolean removeChatPayments() {
            return true;
        }

        @Implementation
        protected static String removeChatPaymentsName() {
            return "Remove chat payment actions";
        }

        @Implementation
        protected static String removeChatPaymentsDescription() {
            return "Removes payment actions from chat menus.";
        }

        @Implementation
        protected static boolean removeDeletedMessageNotices() {
            return true;
        }

        @Implementation
        protected static String removeDeletedMessageNoticesName() {
            return "Remove deleted message notices";
        }

        @Implementation
        protected static String removeDeletedMessageNoticesDescription() {
            return "Removes deleted message notices from chats.";
        }

        @Implementation
        protected static boolean keepDeletedMessages() {
            return true;
        }

        @Implementation
        protected static String keepDeletedMessagesName() {
            return "Keep deleted messages";
        }

        @Implementation
        protected static String keepDeletedMessagesDescription() {
            return "Keeps messages the sender deleted.";
        }

        @Implementation
        protected static boolean keepEditHistory() {
            return true;
        }

        @Implementation
        protected static String keepEditHistoryName() {
            return "Keep edit history";
        }

        @Implementation
        protected static String keepEditHistoryDescription() {
            return "Keeps earlier versions of edited messages.";
        }

        @Implementation
        protected static boolean chatBackupToFile() {
            return true;
        }

        @Implementation
        protected static String chatBackupToFileName() {
            return "Chat backup to file";
        }

        @Implementation
        protected static String chatBackupToFileDescription() {
            return "Saves messages to a file you choose.";
        }

        @Implementation
        protected static boolean hideImageRemix() {
            return true;
        }

        @Implementation
        protected static String hideImageRemixName() {
            return "Hide image remix";
        }

        @Implementation
        protected static String hideImageRemixDescription() {
            return "Hides Remix actions on images.";
        }

        @Implementation
        protected static boolean hideAds() {
            return true;
        }

        @Implementation
        protected static String hideAdsName() {
            return "Hide ads";
        }

        @Implementation
        protected static String hideAdsDescription() {
            return "Injected hideAds description.";
        }

        @Implementation
        protected static boolean hideMoreItems() {
            return true;
        }

        @Implementation
        protected static String hideMoreItemsName() {
            return "Hide More screen items";
        }

        @Implementation
        protected static String hideMoreItemsDescription() {
            return "Injected hideMoreItems description.";
        }

        @Implementation
        protected static boolean hideNavigationButtons() {
            return true;
        }

        @Implementation
        protected static String hideNavigationButtonsName() {
            return "Hide navigation buttons";
        }

        @Implementation
        protected static String hideNavigationButtonsDescription() {
            return "Injected hideNavigationButtons description.";
        }

        @Implementation
        protected static boolean floatingNavigationBar() {
            return true;
        }

        @Implementation
        protected static String floatingNavigationBarName() {
            return "Floating navigation bar";
        }

        @Implementation
        protected static String floatingNavigationBarDescription() {
            return "Injected floatingNavigationBar description.";
        }

        @Implementation
        protected static boolean filterBusinessChats() {
            return true;
        }

        @Implementation
        protected static String filterBusinessChatsName() {
            return "Injected business name";
        }

        @Implementation
        protected static String filterBusinessChatsDescription() {
            return "Injected filterBusinessChats description.";
        }

        @Implementation
        protected static boolean ignoreAccentsInContactSearch() {
            return true;
        }

        @Implementation
        protected static String ignoreAccentsInContactSearchName() {
            return "Ignore accents in contact search";
        }

        @Implementation
        protected static String ignoreAccentsInContactSearchDescription() {
            return "Injected ignoreAccentsInContactSearch description.";
        }

        @Implementation
        protected static boolean snoozeChatsForever() {
            return true;
        }

        @Implementation
        protected static String snoozeChatsForeverName() {
            return "Snooze chats forever";
        }

        @Implementation
        protected static String snoozeChatsForeverDescription() {
            return "Injected snoozeChatsForever description.";
        }

        @Implementation
        protected static boolean muteReactionSound() {
            return true;
        }

        @Implementation
        protected static String muteReactionSoundName() {
            return "Mute reaction sound";
        }

        @Implementation
        protected static String muteReactionSoundDescription() {
            return "Injected muteReactionSound description.";
        }

        @Implementation
        protected static boolean removeOnlineStatusLimit() {
            return true;
        }

        @Implementation
        protected static String removeOnlineStatusLimitName() {
            return "Injected online status title";
        }

        @Implementation
        protected static String removeOnlineStatusLimitDescription() {
            return "Injected removeOnlineStatusLimit description.";
        }

        @Implementation
        protected static boolean hidePromotions() {
            return true;
        }

        @Implementation
        protected static String hidePromotionsName() {
            return "Injected promotions title";
        }

        @Implementation
        protected static String hidePromotionsDescription() {
            return "Injected hidePromotions description.";
        }

        @Implementation
        protected static boolean disableAnalytics() {
            return true;
        }

        @Implementation
        protected static String disableAnalyticsName() {
            return "Disable analytics";
        }

        @Implementation
        protected static String disableAnalyticsDescription() {
            return "Injected disableAnalytics description.";
        }

        @Implementation
        protected static boolean raiseFolderLimit() {
            return true;
        }

        @Implementation
        protected static String raiseFolderLimitName() {
            return "Injected folder limit title";
        }

        @Implementation
        protected static String raiseFolderLimitDescription() {
            return "Allows up to 10 chat folders.";
        }

        @Implementation
        protected static boolean disappearingMediaPrivacy() {
            return true;
        }

        @Implementation
        protected static String disappearingMediaPrivacyName() {
            return "Injected media privacy title";
        }

        @Implementation
        protected static String disappearingMediaPrivacyDescription() {
            return "Injected media privacy description. Reports resume after a newer message is read.";
        }

        @Implementation
        protected static boolean saveDisappearingMedia() {
            return true;
        }

        @Implementation
        protected static String saveDisappearingMediaName() {
            return "Injected disappearing media title";
        }

        @Implementation
        protected static String saveDisappearingMediaDescription() {
            return "Injected saveDisappearingMedia description.";
        }

        @Implementation
        protected static boolean linkAsSecondaryDevice() {
            return true;
        }

        @Implementation
        protected static String linkAsSecondaryDeviceName() {
            return "Injected secondary device title";
        }

        @Implementation
        protected static String linkAsSecondaryDeviceDescription() {
            return "Injected secondary device description.";
        }

        @Implementation
        protected static boolean unlockViberPlus() {
            return true;
        }

        @Implementation
        protected static String unlockViberPlusName() {
            return PLUS_TITLE;
        }

        @Implementation
        protected static String unlockViberPlusDescription() {
            return "Injected unlockViberPlus description.";
        }

    }

}
