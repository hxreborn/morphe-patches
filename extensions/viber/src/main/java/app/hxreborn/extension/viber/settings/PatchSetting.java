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

import java.util.Locale;

import android.content.Context;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;
import app.hxreborn.extension.shared.patchesmenu.PatchSwitch;
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;
import app.hxreborn.extension.viber.PatchSettings;

public enum PatchSetting implements PatchSwitch {

    REMOVE_CHAT_PAYMENTS(SettingSection.CHATS, "removeChatPayments", "Remove chat payment actions",
            RestartPolicy.REQUIRED),
    REMOVE_DELETED_MESSAGE_NOTICES(SettingSection.CHATS, "removeDeletedMessageNotices", RestartPolicy.LIVE),
    KEEP_DELETED_MESSAGES(SettingSection.CHATS, "keepDeletedMessages", RestartPolicy.LIVE),
    KEEP_EDIT_HISTORY(SettingSection.CHATS, "keepEditHistory", RestartPolicy.LIVE),
    CHAT_BACKUP_TO_FILE(SettingSection.CHATS, "chatBackupToFile", RestartPolicy.LIVE),
    EXPORT_CONTACT_PHOTOS(SettingSection.CHATS, "exportContactPhotos", RestartPolicy.LIVE),
    HIDE_IMAGE_REMIX(SettingSection.CHATS, "hideImageRemix", RestartPolicy.LIVE),
    REMOVE_TYPING_PRIVACY_BANNER(SettingSection.CHATS, "removeTypingPrivacyBanner", RestartPolicy.REQUIRED),
    REMOVE_LIST_GAPS(SettingSection.CHATS, "removeListGaps", RestartPolicy.REQUIRED),
    DISABLE_AI_FEATURES(SettingSection.CHATS, "disableAiFeatures", "Disable AI features", RestartPolicy.REQUIRED),
    HIDE_POLISH_MESSAGE(SettingSection.CHATS, "hidePolishMessage", RestartPolicy.REQUIRED),
    COMPACT_CHATGPT_REPLIES(SettingSection.CHATS, "compactChatGptReplies", RestartPolicy.REQUIRED),
    SAVE_DISAPPEARING_MEDIA(SettingSection.CHATS, "saveDisappearingMedia", RestartPolicy.LIVE),
    SEND_ANY_FILE_TYPE(SettingSection.CHATS, "sendAnyFileType", RestartPolicy.LIVE),
    FILTER_BUSINESS_CHATS(SettingSection.CHATS, "filterBusinessChats", RestartPolicy.REQUIRED),
    MUTE_BUSINESS_CHATS(SettingSection.CHATS, "muteBusinessChats", RestartPolicy.LIVE),
    IGNORE_ACCENTS_IN_CONTACT_SEARCH(SettingSection.CHATS, "ignoreAccentsInContactSearch", RestartPolicy.LIVE),
    SNOOZE_CHATS_FOREVER(SettingSection.CHATS, "snoozeChatsForever", RestartPolicy.LIVE),
    MUTE_REACTION_SOUND(SettingSection.CHATS, "muteReactionSound", RestartPolicy.LIVE),
    UNFILED_CHATS(SettingSection.FOLDERS, "unfiledChats", RestartPolicy.REQUIRED),
    HIDE_FOLDERED_GROUPS(SettingSection.FOLDERS, "hideFolderedGroups", RestartPolicy.REQUIRED),
    START_FOLDER(SettingSection.FOLDERS, "startFolder", RestartPolicy.REQUIRED),
    RAISE_FOLDER_LIMIT(SettingSection.FOLDERS, "raiseFolderLimit", RestartPolicy.LIVE),
    HIDE_ADS(SettingSection.ADS, "hideAds", "Hide ads", RestartPolicy.LIVE),
    HIDE_VIBER_DATING(SettingSection.ADS, "hideViberDating", RestartPolicy.REQUIRED),
    HIDE_PROMOTIONS(SettingSection.ADS, "hidePromotions", RestartPolicy.REQUIRED),
    CHANGE_HEADER(SettingSection.NAVIGATION, "changeHeader", RestartPolicy.LIVE),
    HIDE_NAVIGATION_BUTTONS(SettingSection.NAVIGATION, "hideNavigationButtons", "Hide navigation buttons",
            RestartPolicy.REQUIRED),
    FLOATING_NAVIGATION_BAR(SettingSection.NAVIGATION, "floatingNavigationBar", RestartPolicy.ON_LEAVE),
    HIDE_MORE_ITEMS(SettingSection.NAVIGATION, "hideMoreItems", "Hide More screen items", RestartPolicy.LIVE),
    REMOVE_ONLINE_STATUS_LIMIT(SettingSection.PRIVACY, "removeOnlineStatusLimit", RestartPolicy.LIVE),
    DISAPPEARING_MEDIA_PRIVACY(SettingSection.PRIVACY, "disappearingMediaPrivacy", RestartPolicy.LIVE),
    DISABLE_ANALYTICS(SettingSection.PRIVACY, "disableAnalytics", "Disable analytics", RestartPolicy.REQUIRED),
    LINK_AS_SECONDARY_DEVICE(SettingSection.APP, "linkAsSecondaryDevice", RestartPolicy.REQUIRED),
    REMOVE_LOCKED_PLUS_ITEMS(SettingSection.APP, "removeLockedPlusItems", RestartPolicy.LIVE),
    UNLOCK_VIBER_PLUS(SettingSection.APP, "unlockViberPlus", "Unlock Viber Plus", RestartPolicy.REQUIRED);

    private static final String ICON_PREFIX = "hx_viber_ic_";

    public final String id;

    final SettingSection section;

    private final String appliedKey;

    private final RestartPolicy restartPolicy;

    PatchSetting(SettingSection section, String appliedKey, RestartPolicy restartPolicy) {
        this(section, appliedKey, appliedKey, restartPolicy);
    }

    PatchSetting(SettingSection section, String appliedKey, String id, RestartPolicy restartPolicy) {
        this.section = section;
        this.appliedKey = appliedKey;
        this.id = id;
        this.restartPolicy = restartPolicy;
    }

    @Override
    public boolean isApplied() {
        return AppliedPatches.isApplied(this.appliedKey);
    }

    @Override
    public String patchName() {
        return AppliedPatches.name(this.appliedKey);
    }

    public String title(Context context) {
        return MenuStrings.patchName(context, patchName());
    }

    @Override
    @SuppressWarnings("DataFlowIssue")
    public String description(Context context) {
        return MenuStrings.patchDescription(context, patchName(), AppliedPatches.description(this.appliedKey));
    }

    @Override
    public String iconName() {
        return ICON_PREFIX + name().toLowerCase(Locale.ROOT);
    }

    @Override
    public String key() {
        return PatchSettings.DISABLED_KEY_PREFIX + this.id;
    }

    @Override
    public RestartPolicy restartPolicy() {
        return this.restartPolicy;
    }

    @Override
    public boolean isEnabled(Context context) {
        return PatchSettings.isEnabled(this.id);
    }

    @Override
    public boolean save(Context context, boolean enabled) {
        return PatchSettings.setEnabled(this.id, enabled);
    }

}
