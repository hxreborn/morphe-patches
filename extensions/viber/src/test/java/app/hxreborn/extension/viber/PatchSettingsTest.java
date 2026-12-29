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
package app.hxreborn.extension.viber;

import java.util.Arrays;
import java.util.List;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.viber.settings.AppliedPatches;
import app.hxreborn.extension.viber.settings.PatchSetting;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
@SuppressWarnings("deprecation")
public class PatchSettingsTest {

    private static final String ADS = "Hide ads";

    private static final long LAST_CHANGE_TIME = 1_793_917_000_000L;

    private static final long SNOOZE_END_TIME = 1_796_509_000_000L;

    private static final int SERVER_FOLDER_LIMIT = 5;

    private static final int RAISED_FOLDER_LIMIT = 10;

    private static final int HIGHER_SERVER_FOLDER_LIMIT = 12;

    @Before
    public void initializePreferences() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
    }

    @After
    public void resetPreferences() {
        PatchSettings.resetToDefaults();
    }

    @Test
    public void retainDisabledPreferenceAfterInitialization() {
        PatchSettings.setEnabled(ADS, false);
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        Assert.assertFalse(PatchSettings.isEnabled(ADS));
    }

    @Test
    public void restoreDefaultAfterDisabling() {
        PatchSettings.setEnabled(ADS, false);
        PatchSettings.resetToDefaults();
        Assert.assertTrue(PatchSettings.isEnabled(ADS));
    }

    @Test
    public void preserveTypingBannerWithoutAppliedPatch() {
        Assert.assertFalse(PatchSettings.typingPrivacyBannerDismissed(false));
        Assert.assertTrue(PatchSettings.typingPrivacyBannerDismissed(true));
    }

    @Test
    @Config(shadows = AppliedTypingBanner.class)
    public void removeTypingBannerByDefault() {
        Assert.assertTrue(PatchSettings.typingPrivacyBannerDismissed(false));
    }

    @Test
    @Config(shadows = AppliedTypingBanner.class)
    public void restoreTypingBannerWithDisabledSwitch() {
        PatchSettings.setEnabled(PatchSetting.REMOVE_TYPING_PRIVACY_BANNER.id, false);
        Assert.assertFalse(PatchSettings.typingPrivacyBannerDismissed(false));
    }

    @Test
    public void keepUnappliedPatchDisabled() {
        PatchSettings.setEnabled(ADS, true);
        Assert.assertFalse(PatchSettings.hideAds());
    }

    @Test
    public void preserveOriginalListWithoutAppliedPatch() {
        List<String> original = Arrays.asList("Settings", "Viber Plus");
        Assert.assertSame(original, PatchSettings.filterMoreItems(original));
    }

    @Test
    public void preserveVisibilityWithoutMenuItem() {
        Assert.assertTrue(PatchSettings.mainMenuItemVisible(null, true));
        Assert.assertFalse(PatchSettings.mainMenuItemVisible(null, false));
    }

    @Test
    public void preserveTypingPrivacyWithoutAppliedPatch() {
        Assert.assertFalse(PatchSettings.unlockTypingPrivacy(false));
        Assert.assertTrue(PatchSettings.unlockTypingPrivacy(true));
    }

    @Test
    @Config(shadows = AppliedPlus.class)
    public void enableTypingPrivacyWithAppliedPatch() {
        Assert.assertTrue(PatchSettings.unlockTypingPrivacy(false));
    }

    @Test
    @Config(shadows = AppliedPlus.class)
    public void preserveTypingPrivacyWithDisabledPatch() {
        PatchSettings.setEnabled(PatchSetting.UNLOCK_VIBER_PLUS.id, false);
        Assert.assertFalse(PatchSettings.unlockTypingPrivacy(false));
        Assert.assertTrue(PatchSettings.unlockTypingPrivacy(true));
    }

    @Test
    public void keepOnlineStatusChangeTimeWithoutAppliedPatch() {
        Assert.assertEquals(LAST_CHANGE_TIME, PatchSettings.lastOnlineChangeTime(LAST_CHANGE_TIME));
    }

    @Test
    @Config(shadows = AppliedOnlineStatusLimit.class)
    public void clearOnlineStatusChangeTimeWithAppliedPatch() {
        Assert.assertEquals(0L, PatchSettings.lastOnlineChangeTime(LAST_CHANGE_TIME));
    }

    @Test
    @Config(shadows = AppliedOnlineStatusLimit.class)
    public void keepOnlineStatusChangeTimeWithDisabledPatch() {
        PatchSettings.setEnabled(PatchSetting.REMOVE_ONLINE_STATUS_LIMIT.id, false);
        Assert.assertEquals(LAST_CHANGE_TIME, PatchSettings.lastOnlineChangeTime(LAST_CHANGE_TIME));
    }

    @Test
    public void keepSnoozeEndTimeWithoutAppliedPatch() {
        Assert.assertEquals(SNOOZE_END_TIME, PatchSettings.snoozeEndTime(SNOOZE_END_TIME));
    }

    @Test
    @Config(shadows = AppliedSnoozeChatsForever.class)
    public void removeSnoozeEndTimeWithAppliedPatch() {
        Assert.assertEquals(-1L, PatchSettings.snoozeEndTime(SNOOZE_END_TIME));
    }

    @Test
    @Config(shadows = AppliedSnoozeChatsForever.class)
    public void keepSnoozeEndTimeWithDisabledPatch() {
        PatchSettings.setEnabled(PatchSetting.SNOOZE_CHATS_FOREVER.id, false);
        Assert.assertEquals(SNOOZE_END_TIME, PatchSettings.snoozeEndTime(SNOOZE_END_TIME));
    }

    @Test
    public void keepBusinessChatInfoWithoutAppliedPatch() {
        Assert.assertFalse(PatchSettings.muteBusinessChats());
    }

    @Test
    @Config(shadows = AppliedMuteBusinessChats.class)
    public void showBusinessChatMuteWithAppliedPatch() {
        Assert.assertTrue(PatchSettings.muteBusinessChats());
    }

    @Test
    @Config(shadows = AppliedMuteBusinessChats.class)
    public void keepBusinessChatInfoWithDisabledPatch() {
        PatchSettings.setEnabled(PatchSetting.MUTE_BUSINESS_CHATS.id, false);
        Assert.assertFalse(PatchSettings.muteBusinessChats());
    }

    @Test
    public void playReactionSoundWithoutAppliedPatch() {
        Assert.assertFalse(PatchSettings.muteReactionSound());
    }

    @Test
    @Config(shadows = AppliedMuteReactionSound.class)
    public void muteReactionSoundWithAppliedPatch() {
        Assert.assertTrue(PatchSettings.muteReactionSound());
    }

    @Test
    @Config(shadows = AppliedMuteReactionSound.class)
    public void playReactionSoundWithDisabledPatch() {
        PatchSettings.setEnabled(PatchSetting.MUTE_REACTION_SOUND.id, false);
        Assert.assertFalse(PatchSettings.muteReactionSound());
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedTypingBanner {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "removeTypingPrivacyBanner".equals(key) ? "removeTypingPrivacyBanner" : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedSnoozeChatsForever {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "snoozeChatsForever".equals(key) ? "snoozeChatsForever" : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedMuteBusinessChats {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "muteBusinessChats".equals(key) ? "muteBusinessChats" : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedMuteReactionSound {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "muteReactionSound".equals(key) ? "muteReactionSound" : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedOnlineStatusLimit {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "removeOnlineStatusLimit".equals(key) ? "removeOnlineStatusLimit" : null;
        }

    }

    @Test
    public void showPromotionWithoutAppliedPatch() {
        Assert.assertTrue(PatchSettings.showPromotion(true));
    }

    @Test
    @Config(shadows = AppliedPromotions.class)
    public void hidePromotionWithAppliedPatch() {
        Assert.assertFalse(PatchSettings.showPromotion(true));
    }

    @Test
    @Config(shadows = AppliedPromotions.class)
    public void showPromotionWithDisabledPatch() {
        PatchSettings.setEnabled(PatchSetting.HIDE_PROMOTIONS.id, false);
        Assert.assertTrue(PatchSettings.showPromotion(true));
    }

    @Test
    public void keepHiddenPromotionHidden() {
        Assert.assertFalse(PatchSettings.showPromotion(false));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedPromotions {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "hidePromotions".equals(key) ? "hidePromotions" : null;
        }

    }

    @Test
    public void keepPhoneActivationWithoutAppliedPatch() {
        Assert.assertFalse(PatchSettings.activateAsSecondary(false));
    }

    @Test
    @Config(shadows = AppliedSecondaryDevice.class)
    public void activatePhoneAsSecondaryWithAppliedPatch() {
        Assert.assertTrue(PatchSettings.activateAsSecondary(false));
    }

    @Test
    @Config(shadows = AppliedSecondaryDevice.class)
    public void keepPhoneActivationWithDisabledPatch() {
        PatchSettings.setEnabled(PatchSetting.LINK_AS_SECONDARY_DEVICE.id, false);
        Assert.assertFalse(PatchSettings.activateAsSecondary(false));
    }

    @Test
    @Config(shadows = AppliedSecondaryDevice.class)
    public void keepTabletActivationWithDisabledPatch() {
        PatchSettings.setEnabled(PatchSetting.LINK_AS_SECONDARY_DEVICE.id, false);
        Assert.assertTrue(PatchSettings.activateAsSecondary(true));
    }

    @Test
    @Config(shadows = AppliedSecondaryDevice.class)
    public void activateNormalInstallAsMainPhone() {
        Assert.assertFalse(PatchSettings.activateCloneAsSecondary(false));
    }

    @Test
    @Config(shadows = AppliedSecondaryDevice.class)
    public void keepTabletActivationForNormalInstall() {
        Assert.assertTrue(PatchSettings.activateCloneAsSecondary(true));
    }

    @Test
    @Config(shadows = AppliedSecondaryClone.class)
    public void activateCloneAsSecondaryWithAppliedPatches() {
        Assert.assertTrue(PatchSettings.activateCloneAsSecondary(false));
    }

    @Test
    @Config(shadows = AppliedSecondaryClone.class)
    public void activateCloneAsMainPhoneWithDisabledPatch() {
        PatchSettings.setEnabled(PatchSetting.LINK_AS_SECONDARY_DEVICE.id, false);
        Assert.assertFalse(PatchSettings.activateCloneAsSecondary(false));
    }

    @Test
    @Config(shadows = AppliedClone.class)
    public void activateCloneAsMainPhoneWithoutLinkPatch() {
        Assert.assertFalse(PatchSettings.activateCloneAsSecondary(false));
    }

    @Test
    @Config(shadows = AppliedSecondaryDevice.class)
    public void keepBackupForLinkedNormalInstall() {
        Assert.assertFalse(PatchSettings.restrictBackupToPrimary(true));
    }

    @Test
    @Config(shadows = AppliedSecondaryDevice.class)
    public void keepStoragePermissionForBackupProviders() {
        String[] permissions = { "android.permission.GET_ACCOUNTS", "android.permission.READ_CONTACTS",
                "android.permission.WRITE_CONTACTS", "android.permission.READ_EXTERNAL_STORAGE" };
        Assert.assertArrayEquals(new String[] { "android.permission.READ_EXTERNAL_STORAGE" },
                PatchSettings.filterBackupPermissions(permissions));
    }

    @Test
    @Config(shadows = AppliedSecondaryDevice.class)
    public void restoreBackupPermissionsWhenDisabled() {
        String[] permissions = { "android.permission.READ_CONTACTS" };
        PatchSettings.setEnabled(PatchSetting.LINK_AS_SECONDARY_DEVICE.id, false);
        Assert.assertSame(permissions, PatchSettings.filterBackupPermissions(permissions));
        Assert.assertTrue(PatchSettings.restrictBackupToPrimary(true));
        Assert.assertFalse(PatchSettings.restrictBackupToPrimary(false));
    }

    @Test
    public void keepServerFolderLimitWithoutAppliedPatch() {
        Assert.assertEquals(SERVER_FOLDER_LIMIT, PatchSettings.folderLimit(SERVER_FOLDER_LIMIT));
    }

    @Test
    @Config(shadows = AppliedFolderLimit.class)
    public void raiseFolderLimitWithAppliedPatch() {
        Assert.assertEquals(RAISED_FOLDER_LIMIT, PatchSettings.folderLimit(SERVER_FOLDER_LIMIT));
    }

    @Test
    @Config(shadows = AppliedFolderLimit.class)
    public void keepServerFolderLimitWithDisabledPatch() {
        PatchSettings.setEnabled(PatchSetting.RAISE_FOLDER_LIMIT.id, false);
        Assert.assertEquals(SERVER_FOLDER_LIMIT, PatchSettings.folderLimit(SERVER_FOLDER_LIMIT));
    }

    @Test
    @Config(shadows = AppliedFolderLimit.class)
    public void keepHigherServerFolderLimit() {
        Assert.assertEquals(HIGHER_SERVER_FOLDER_LIMIT, PatchSettings.folderLimit(HIGHER_SERVER_FOLDER_LIMIT));
    }

    @Test
    public void blockDisappearingMediaSaveWithoutAppliedPatch() {
        Assert.assertTrue(PatchSettings.blocksMediaSave(true));
    }

    @Test
    @Config(shadows = AppliedDisappearingMediaSave.class)
    public void allowDisappearingMediaSaveWithAppliedPatch() {
        Assert.assertFalse(PatchSettings.blocksMediaSave(true));
    }

    @Test
    @Config(shadows = AppliedDisappearingMediaSave.class)
    public void blockDisappearingMediaSaveWithDisabledPatch() {
        PatchSettings.setEnabled(PatchSetting.SAVE_DISAPPEARING_MEDIA.id, false);
        Assert.assertTrue(PatchSettings.blocksMediaSave(true));
    }

    @Test
    @Config(shadows = AppliedDisappearingMediaSave.class)
    public void allowOrdinaryMediaSave() {
        Assert.assertFalse(PatchSettings.blocksMediaSave(false));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedDisappearingMediaSave {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "saveDisappearingMedia".equals(key) ? "saveDisappearingMedia" : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedFolderLimit {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "raiseFolderLimit".equals(key) ? "raiseFolderLimit" : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedSecondaryDevice {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "linkAsSecondaryDevice".equals(key) ? "linkAsSecondaryDevice" : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedSecondaryClone {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "linkAsSecondaryDevice".equals(key) || "cloneApp".equals(key) ? key : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedClone {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "cloneApp".equals(key) ? key : null;
        }

    }

    @Test
    public void keepAnalyticsCollectionWithoutAppliedPatch() {
        Assert.assertEquals(Boolean.TRUE, PatchSettings.analyticsCollectionEnabled(Boolean.TRUE));
        Assert.assertNull(PatchSettings.analyticsCollectionEnabled(null));
    }

    @Test
    @Config(shadows = AppliedAnalytics.class)
    public void disableAnalyticsCollectionWithAppliedPatch() {
        Assert.assertEquals(Boolean.FALSE, PatchSettings.analyticsCollectionEnabled(Boolean.TRUE));
        Assert.assertEquals(Boolean.FALSE, PatchSettings.analyticsCollectionEnabled(null));
    }

    @Test
    @Config(shadows = AppliedAnalytics.class)
    public void keepAnalyticsCollectionWithDisabledPatch() {
        PatchSettings.setEnabled(PatchSetting.DISABLE_ANALYTICS.id, false);
        Assert.assertEquals(Boolean.TRUE, PatchSettings.analyticsCollectionEnabled(Boolean.TRUE));
    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedAnalytics {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "disableAnalytics".equals(key) ? "disableAnalytics" : null;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static class AppliedPlus {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "unlockViberPlus".equals(key) ? (description ? "Plus controls" : "Plus controls") : null;
        }

    }

}
