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

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.MenuItem;

import app.hxreborn.extension.viber.chatbackup.BackupKeep;
import app.hxreborn.extension.viber.header.HeaderLogo;
import app.hxreborn.extension.viber.settings.AppliedPatches;
import app.hxreborn.extension.viber.settings.HomeTab;
import app.hxreborn.extension.viber.settings.PatchSetting;

@SuppressWarnings("unused")
public final class PatchSettings {

    public static final String LOG_TAG = "hxViber";

    public static final String PREFERENCES_NAME = "hx_viber_patches";

    public static final String DISABLED_KEY_PREFIX = "hx_disabled_";

    public static final String START_FOLDER = "start_folder";

    public static final String HEADER_LOGO = "header_logo";

    public static final String SELECTED_BUSINESS_CHATS = "selected_business_chats";

    public static final String AUTO_BACKUP_HOURS = "auto_backup_hours";

    public static final String AUTO_BACKUP_KEEP = "auto_backup_keep";

    private static final String AUTO_BACKUP_TREE = "auto_backup_tree";

    private static final String AUTO_BACKUP_LAST_TIME = "auto_backup_last_time";

    private static final String AUTO_BACKUP_LAST_RESULT = "auto_backup_last_result";

    private static final long NO_SNOOZE_END_TIME = -1L;

    private static final int SILENT_DELETED_MESSAGE_MIME = 1007;

    private static final int RAISED_FOLDER_LIMIT = 10;

    private static final Set<HomeTab> OFFERED_TABS = Collections.synchronizedSet(EnumSet.noneOf(HomeTab.class));

    private static SharedPreferences preferences;

    private static Context applicationContext;

    private PatchSettings() {
    }

    public static void initialize(Context context) {
        preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        Context application = context.getApplicationContext();
        applicationContext = (application != null) ? application : context;
    }

    public static Context applicationContext() {
        return applicationContext;
    }

    public static boolean isEnabled(String key) {
        boolean defaultValue = !PatchSetting.DISAPPEARING_MEDIA_PRIVACY.id.equals(key)
                && !PatchSetting.HIDE_FOLDERED_GROUPS.id.equals(key);
        return (preferences != null) ? preferences.getBoolean(key, defaultValue) : defaultValue;
    }

    @SuppressLint("ApplySharedPref")
    public static boolean setEnabled(String key, boolean enabled) {
        return (preferences != null) && preferences.edit().putBoolean(key, enabled).commit();
    }

    @SuppressLint("ApplySharedPref")
    public static boolean resetToDefaults() {
        return (preferences != null) && preferences.edit().clear().commit();
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean removeChatPayments() {
        return isActive(PatchSetting.REMOVE_CHAT_PAYMENTS);
    }

    public static boolean removeDeletedMessageNotices() {
        return isActive(PatchSetting.REMOVE_DELETED_MESSAGE_NOTICES);
    }

    public static boolean hasStatusUnlessRemovingNotices(boolean hasStatus) {
        return hasStatus && !removeDeletedMessageNotices();
    }

    public static boolean showDeleteWithoutTraceOption(boolean shown) {
        return shown && !removeDeletedMessageNotices();
    }

    public static int deletedMessageMime(int notice) {
        return removeDeletedMessageNotices() ? SILENT_DELETED_MESSAGE_MIME : notice;
    }

    public static String deletedMessageBody(String notice) {
        return removeDeletedMessageNotices() ? "" : notice;
    }

    public static boolean keepDeletedMessages() {
        return isActive(PatchSetting.KEEP_DELETED_MESSAGES);
    }

    public static boolean hideImageRemix() {
        return isActive(PatchSetting.HIDE_IMAGE_REMIX);
    }

    public static boolean disableAiFeatures() {
        return isActive(PatchSetting.DISABLE_AI_FEATURES);
    }

    public static boolean hidePolishMessage() {
        return isActive(PatchSetting.HIDE_POLISH_MESSAGE);
    }

    public static Object polishMessageEnabled(Object enabled) {
        return hidePolishMessage() ? Boolean.FALSE : enabled;
    }

    public static boolean compactChatGptReplies() {
        return isActive(PatchSetting.COMPACT_CHATGPT_REPLIES);
    }

    public static boolean removeListGaps() {
        return isActive(PatchSetting.REMOVE_LIST_GAPS);
    }

    public static boolean typingPrivacyBannerDismissed(boolean dismissed) {
        return dismissed || isActive(PatchSetting.REMOVE_TYPING_PRIVACY_BANNER);
    }

    public static boolean hideAds() {
        return isActive(PatchSetting.HIDE_ADS);
    }

    public static boolean hidePromotions() {
        return isActive(PatchSetting.HIDE_PROMOTIONS);
    }

    public static boolean hideViberDating() {
        return isActive(PatchSetting.HIDE_VIBER_DATING);
    }

    public static boolean showViberDating(boolean shown) {
        return shown && !hideViberDating();
    }

    public static boolean showPromotion(boolean shown) {
        return shown && !hidePromotions();
    }

    public static boolean removeLockedPlusItems() {
        return isActive(PatchSetting.REMOVE_LOCKED_PLUS_ITEMS);
    }

    public static boolean unlockViberPlus() {
        return isActive(PatchSetting.UNLOCK_VIBER_PLUS);
    }

    public static boolean unlockTypingPrivacy(boolean original) {
        return original || unlockViberPlus();
    }

    public static boolean ignoreAccentsInContactSearch() {
        return isActive(PatchSetting.IGNORE_ACCENTS_IN_CONTACT_SEARCH);
    }

    public static boolean removeOnlineStatusLimit() {
        return isActive(PatchSetting.REMOVE_ONLINE_STATUS_LIMIT);
    }

    public static long lastOnlineChangeTime(long lastChanged) {
        return removeOnlineStatusLimit() ? 0L : lastChanged;
    }

    public static boolean snoozeChatsForever() {
        return isActive(PatchSetting.SNOOZE_CHATS_FOREVER);
    }

    public static long snoozeEndTime(long endTime) {
        return snoozeChatsForever() ? NO_SNOOZE_END_TIME : endTime;
    }

    public static boolean muteReactionSound() {
        return isActive(PatchSetting.MUTE_REACTION_SOUND);
    }

    public static boolean muteBusinessChats() {
        return isActive(PatchSetting.MUTE_BUSINESS_CHATS);
    }

    public static boolean disappearingMediaPrivacy() {
        return isActive(PatchSetting.DISAPPEARING_MEDIA_PRIVACY);
    }

    public static boolean saveDisappearingMedia() {
        return isActive(PatchSetting.SAVE_DISAPPEARING_MEDIA);
    }

    public static boolean blocksMediaSave(boolean disappearing) {
        return disappearing && !saveDisappearingMedia();
    }

    public static boolean sendAnyFileType() {
        return isActive(PatchSetting.SEND_ANY_FILE_TYPE);
    }

    public static String[] blockedFileExtensions(String[] extensions) {
        return sendAnyFileType() ? new String[0] : extensions;
    }

    public static boolean linkAsSecondaryDevice() {
        return isActive(PatchSetting.LINK_AS_SECONDARY_DEVICE);
    }

    public static boolean activateAsSecondary(boolean tablet) {
        return tablet || linkAsSecondaryDevice();
    }

    public static boolean activateCloneAsSecondary(boolean tablet) {
        return AppliedPatches.cloneApp() ? activateAsSecondary(tablet) : tablet;
    }

    public static String[] filterBackupPermissions(String[] permissions) {
        if (!linkAsSecondaryDevice()) {
            return permissions;
        }
        List<String> required = new ArrayList<>();
        for (String permission : permissions) {
            if (!Manifest.permission.GET_ACCOUNTS.equals(permission)
                    && !Manifest.permission.READ_CONTACTS.equals(permission)
                    && !Manifest.permission.WRITE_CONTACTS.equals(permission)) {
                required.add(permission);
            }
        }
        return required.toArray(new String[0]);
    }

    public static boolean restrictBackupToPrimary(boolean secondary) {
        return secondary && !linkAsSecondaryDevice();
    }

    public static boolean floatingNavigationBar() {
        return isActive(PatchSetting.FLOATING_NAVIGATION_BAR);
    }

    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean hideMoreItems() {
        return isActive(PatchSetting.HIDE_MORE_ITEMS);
    }

    public static boolean showTab(int tabId, boolean offered) {
        HomeTab tab = homeTab(tabId);
        return (tab != null) ? showTab(tab, offered) : offered;
    }

    public static boolean showTab(HomeTab tab, boolean offered) {
        if (!offered) {
            return false;
        }
        OFFERED_TABS.add(tab);
        return !(PatchSetting.HIDE_NAVIGATION_BUTTONS.isApplied() && isHidden(tab));
    }

    public static List<HomeTab> offeredTabs() {
        synchronized (OFFERED_TABS) {
            return OFFERED_TABS.isEmpty() ? List.of(HomeTab.values()) : new ArrayList<>(OFFERED_TABS);
        }
    }

    public static boolean isHidden(HomeTab tab) {
        return (preferences != null) ? preferences.getBoolean(tab.key(), tab.isHiddenByDefault())
                : tab.isHiddenByDefault();
    }

    public static EnumSet<HomeTab> hiddenTabs() {
        EnumSet<HomeTab> hidden = EnumSet.noneOf(HomeTab.class);
        for (HomeTab tab : HomeTab.values()) {
            if (isHidden(tab)) {
                hidden.add(tab);
            }
        }
        return hidden;
    }

    @SuppressLint("ApplySharedPref")
    public static void setHiddenTabs(Set<HomeTab> hidden) {
        if (preferences == null) {
            return;
        }
        SharedPreferences.Editor editor = preferences.edit();
        for (HomeTab tab : HomeTab.values()) {
            editor.putBoolean(tab.key(), hidden.contains(tab));
        }
        editor.commit();
    }

    private static boolean isActive(PatchSetting setting) {
        return setting.isApplied() && isEnabled(setting.id);
    }

    private static HomeTab homeTab(int tabId) {
        return null;
    }

    public static boolean unfiledChats() {
        return isActive(PatchSetting.UNFILED_CHATS);
    }

    public static boolean hideFolderedGroups() {
        return isActive(PatchSetting.HIDE_FOLDERED_GROUPS);
    }

    public static boolean raiseFolderLimit() {
        return isActive(PatchSetting.RAISE_FOLDER_LIMIT);
    }

    public static int folderLimit(int limit) {
        return raiseFolderLimit() ? Math.max(limit, RAISED_FOLDER_LIMIT) : limit;
    }

    public static String startFolder() {
        return (preferences != null) ? preferences.getString(START_FOLDER, "") : "";
    }

    @SuppressLint("ApplySharedPref")
    public static void setStartFolder(String folderId) {
        if (preferences != null) {
            preferences.edit().putString(START_FOLDER, folderId).commit();
        }
    }

    public static HeaderLogo headerLogo() {
        return HeaderLogo.of((preferences != null) ? preferences.getString(HEADER_LOGO, "") : "");
    }

    @SuppressLint("ApplySharedPref")
    public static void setHeaderLogo(HeaderLogo logo) {
        if (preferences != null) {
            preferences.edit().putString(HEADER_LOGO, logo.key()).commit();
        }
    }

    public static HashSet<String> selectedBusinessChats() {
        return (preferences != null)
                ? new HashSet<>(preferences.getStringSet(SELECTED_BUSINESS_CHATS, Collections.emptySet()))
                : new HashSet<>();
    }

    @SuppressLint("ApplySharedPref")
    public static void setSelectedBusinessChats(Set<String> selected) {
        if (preferences != null) {
            preferences.edit().putStringSet(SELECTED_BUSINESS_CHATS, selected).commit();
        }
    }

    public static String autoBackupTree() {
        return (preferences != null) ? preferences.getString(AUTO_BACKUP_TREE, "") : "";
    }

    @SuppressLint("ApplySharedPref")
    public static void chooseAutoBackupTree(String tree) {
        if (preferences != null) {
            preferences.edit()
                .putString(AUTO_BACKUP_TREE, tree)
                .remove(AUTO_BACKUP_LAST_TIME)
                .remove(AUTO_BACKUP_LAST_RESULT)
                .commit();
        }
    }

    public static int autoBackupHours() {
        return (preferences != null) ? preferences.getInt(AUTO_BACKUP_HOURS, 0) : 0;
    }

    @SuppressLint("ApplySharedPref")
    public static void setAutoBackupHours(int hours) {
        if (preferences != null) {
            preferences.edit().putInt(AUTO_BACKUP_HOURS, hours).commit();
        }
    }

    public static int autoBackupKeep() {
        return (preferences != null) ? preferences.getInt(AUTO_BACKUP_KEEP, BackupKeep.DEFAULT) : BackupKeep.DEFAULT;
    }

    @SuppressLint("ApplySharedPref")
    public static void setAutoBackupKeep(int keep) {
        if (preferences != null) {
            preferences.edit().putInt(AUTO_BACKUP_KEEP, keep).commit();
        }
    }

    public static long autoBackupLastTime() {
        return (preferences != null) ? preferences.getLong(AUTO_BACKUP_LAST_TIME, 0L) : 0L;
    }

    public static String autoBackupLastResult() {
        return (preferences != null) ? preferences.getString(AUTO_BACKUP_LAST_RESULT, "") : "";
    }

    @SuppressLint("ApplySharedPref")
    public static void recordAutoBackup(long time, String result) {
        if (preferences != null) {
            preferences.edit().putLong(AUTO_BACKUP_LAST_TIME, time).putString(AUTO_BACKUP_LAST_RESULT, result).commit();
        }
    }

    public static boolean filterBusinessChats() {
        return isActive(PatchSetting.FILTER_BUSINESS_CHATS);
    }

    public static boolean disableAnalytics() {
        return isActive(PatchSetting.DISABLE_ANALYTICS);
    }

    public static List<?> filterMoreItems(List<?> original) {
        if (!hideMoreItems()) {
            return original;
        }
        List<Object> filtered = new ArrayList<>(original.size());
        for (Object item : original) {
            if (!isHiddenMoreItem(itemId(item))) {
                filtered.add(item);
            }
        }
        return filtered;
    }

    public static int itemId(Object item) {
        return 0;
    }

    public static boolean isHiddenMoreItem(int id) {
        return false;
    }

    public static boolean isHiddenMainMenuItem(int id) {
        return false;
    }

    public static boolean mainMenuItemVisible(MenuItem item, boolean visible) {
        if (!visible || item == null || !hideMoreItems()) {
            return visible;
        }
        return !isHiddenMainMenuItem(item.getItemId());
    }

    public static Boolean analyticsCollectionEnabled(Boolean enabled) {
        return disableAnalytics() ? Boolean.FALSE : enabled;
    }

}
