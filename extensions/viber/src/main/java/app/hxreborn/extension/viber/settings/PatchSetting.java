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
import app.hxreborn.extension.shared.patchesmenu.RestartPolicy;

public enum PatchSetting {

    REMOVE_CHAT_PAYMENTS("Chats", "Remove chat payment actions", RestartPolicy.REQUIRED),
    REMOVE_DELETED_MESSAGE_NOTICES("Chats", "removeDeletedMessageNotices", RestartPolicy.LIVE),
    KEEP_DELETED_MESSAGES("Chats", "keepDeletedMessages", RestartPolicy.LIVE),
    KEEP_EDIT_HISTORY("Chats", "keepEditHistory", RestartPolicy.LIVE),
    CHAT_BACKUP_TO_FILE("Chats", "chatBackupToFile", RestartPolicy.LIVE),
    HIDE_IMAGE_REMIX("Chats", "hideImageRemix", RestartPolicy.LIVE),
    REMOVE_TYPING_PRIVACY_BANNER("Chats", "removeTypingPrivacyBanner", RestartPolicy.REQUIRED),
    REMOVE_LIST_GAPS("Chats", "removeListGaps", RestartPolicy.REQUIRED),
    DISABLE_AI_FEATURES("Chats", "Disable AI features", RestartPolicy.REQUIRED),
    COMPACT_CHATGPT_REPLIES("Chats", "compactChatGptReplies", RestartPolicy.REQUIRED),
    SAVE_DISAPPEARING_MEDIA("Chats", "saveDisappearingMedia", RestartPolicy.LIVE),
    FILTER_BUSINESS_CHATS("Chats", "filterBusinessChats", RestartPolicy.REQUIRED),
    IGNORE_ACCENTS_IN_CONTACT_SEARCH("Chats", "ignoreAccentsInContactSearch", RestartPolicy.LIVE),
    SNOOZE_CHATS_FOREVER("Chats", "snoozeChatsForever", RestartPolicy.LIVE),
    MUTE_REACTION_SOUND("Chats", "muteReactionSound", RestartPolicy.LIVE),
    UNFILED_CHATS("Folders", "unfiledChats", RestartPolicy.REQUIRED),
    HIDE_FOLDERED_GROUPS("Folders", "hideFolderedGroups", RestartPolicy.REQUIRED),
    START_FOLDER("Folders", "startFolder", RestartPolicy.REQUIRED, true),
    RAISE_FOLDER_LIMIT("Folders", "raiseFolderLimit", RestartPolicy.LIVE),
    HIDE_ADS("Ads", "Hide ads", RestartPolicy.LIVE), HIDE_PROMOTIONS("Ads", "hidePromotions", RestartPolicy.REQUIRED),
    HIDE_NAVIGATION_BUTTONS("Navigation", "Hide navigation buttons", RestartPolicy.REQUIRED),
    FLOATING_NAVIGATION_BAR("Navigation", "floatingNavigationBar", RestartPolicy.ON_LEAVE),
    HIDE_MORE_ITEMS("Navigation", "Hide More screen items", RestartPolicy.LIVE),
    REMOVE_ONLINE_STATUS_LIMIT("Privacy", "removeOnlineStatusLimit", RestartPolicy.LIVE),
    DISAPPEARING_MEDIA_PRIVACY("Privacy", "disappearingMediaPrivacy", RestartPolicy.LIVE),
    DISABLE_ANALYTICS("Privacy", "Disable analytics", RestartPolicy.REQUIRED),
    LINK_AS_SECONDARY_DEVICE("App", "linkAsSecondaryDevice", RestartPolicy.REQUIRED),
    UNLOCK_VIBER_PLUS("App", "Unlock Viber Plus", RestartPolicy.REQUIRED);

    public final String section;

    public final String key;

    public final RestartPolicy restartPolicy;

    public final boolean choice;

    PatchSetting(String section, String key, RestartPolicy restartPolicy) {
        this(section, key, restartPolicy, false);
    }

    PatchSetting(String section, String key, RestartPolicy restartPolicy, boolean choice) {
        this.choice = choice;
        this.section = section;
        this.key = key;
        this.restartPolicy = restartPolicy;
    }

    public String title() {
        return switch (this) {
            case REMOVE_LIST_GAPS -> AppliedPatches.removeListGapsName();
            case REMOVE_TYPING_PRIVACY_BANNER -> AppliedPatches.removeTypingPrivacyBannerName();
            case REMOVE_CHAT_PAYMENTS -> AppliedPatches.removeChatPaymentsName();
            case REMOVE_DELETED_MESSAGE_NOTICES -> AppliedPatches.removeDeletedMessageNoticesName();
            case KEEP_DELETED_MESSAGES -> AppliedPatches.keepDeletedMessagesName();
            case KEEP_EDIT_HISTORY -> AppliedPatches.keepEditHistoryName();
            case CHAT_BACKUP_TO_FILE -> AppliedPatches.chatBackupToFileName();
            case HIDE_IMAGE_REMIX -> AppliedPatches.hideImageRemixName();
            case DISABLE_AI_FEATURES -> AppliedPatches.disableAiFeaturesName();
            case COMPACT_CHATGPT_REPLIES -> AppliedPatches.compactChatGptRepliesName();
            case START_FOLDER -> AppliedPatches.startFolderName();
            case UNFILED_CHATS -> AppliedPatches.unfiledChatsName();
            case HIDE_FOLDERED_GROUPS -> AppliedPatches.hideFolderedGroupsName();
            case RAISE_FOLDER_LIMIT -> AppliedPatches.raiseFolderLimitName();
            case DISAPPEARING_MEDIA_PRIVACY -> AppliedPatches.disappearingMediaPrivacyName();
            case SAVE_DISAPPEARING_MEDIA -> AppliedPatches.saveDisappearingMediaName();
            case HIDE_ADS -> AppliedPatches.hideAdsName();
            case HIDE_PROMOTIONS -> AppliedPatches.hidePromotionsName();
            case HIDE_MORE_ITEMS -> AppliedPatches.hideMoreItemsName();
            case HIDE_NAVIGATION_BUTTONS -> AppliedPatches.hideNavigationButtonsName();
            case FLOATING_NAVIGATION_BAR -> AppliedPatches.floatingNavigationBarName();
            case FILTER_BUSINESS_CHATS -> AppliedPatches.filterBusinessChatsName();
            case IGNORE_ACCENTS_IN_CONTACT_SEARCH -> AppliedPatches.ignoreAccentsInContactSearchName();
            case SNOOZE_CHATS_FOREVER -> AppliedPatches.snoozeChatsForeverName();
            case MUTE_REACTION_SOUND -> AppliedPatches.muteReactionSoundName();
            case REMOVE_ONLINE_STATUS_LIMIT -> AppliedPatches.removeOnlineStatusLimitName();
            case DISABLE_ANALYTICS -> AppliedPatches.disableAnalyticsName();
            case LINK_AS_SECONDARY_DEVICE -> AppliedPatches.linkAsSecondaryDeviceName();
            case UNLOCK_VIBER_PLUS -> AppliedPatches.unlockViberPlusName();
        };
    }

    public String title(Context context) {
        return MenuStrings.patchName(context, title());
    }

    @SuppressWarnings("DataFlowIssue")
    public String description(Context context) {
        String description = MenuStrings.patchDescription(context, title(), englishDescription());
        if (this != DISAPPEARING_MEDIA_PRIVACY) {
            return description;
        }
        int sentenceEnd = description.indexOf('.');
        return (sentenceEnd < 0) ? description : description.substring(0, sentenceEnd + 1);
    }

    private String englishDescription() {
        return switch (this) {
            case REMOVE_LIST_GAPS -> AppliedPatches.removeListGapsDescription();
            case REMOVE_TYPING_PRIVACY_BANNER -> AppliedPatches.removeTypingPrivacyBannerDescription();
            case REMOVE_CHAT_PAYMENTS -> AppliedPatches.removeChatPaymentsDescription();
            case REMOVE_DELETED_MESSAGE_NOTICES -> AppliedPatches.removeDeletedMessageNoticesDescription();
            case KEEP_DELETED_MESSAGES -> AppliedPatches.keepDeletedMessagesDescription();
            case KEEP_EDIT_HISTORY -> AppliedPatches.keepEditHistoryDescription();
            case CHAT_BACKUP_TO_FILE -> AppliedPatches.chatBackupToFileDescription();
            case HIDE_IMAGE_REMIX -> AppliedPatches.hideImageRemixDescription();
            case DISABLE_AI_FEATURES -> AppliedPatches.disableAiFeaturesDescription();
            case COMPACT_CHATGPT_REPLIES -> AppliedPatches.compactChatGptRepliesDescription();
            case DISAPPEARING_MEDIA_PRIVACY -> AppliedPatches.disappearingMediaPrivacyDescription();
            case SAVE_DISAPPEARING_MEDIA -> AppliedPatches.saveDisappearingMediaDescription();
            case FILTER_BUSINESS_CHATS -> AppliedPatches.filterBusinessChatsDescription();
            case IGNORE_ACCENTS_IN_CONTACT_SEARCH -> AppliedPatches.ignoreAccentsInContactSearchDescription();
            case SNOOZE_CHATS_FOREVER -> AppliedPatches.snoozeChatsForeverDescription();
            case MUTE_REACTION_SOUND -> AppliedPatches.muteReactionSoundDescription();
            case START_FOLDER -> AppliedPatches.startFolderDescription();
            case UNFILED_CHATS -> AppliedPatches.unfiledChatsDescription();
            case HIDE_FOLDERED_GROUPS -> AppliedPatches.hideFolderedGroupsDescription();
            case RAISE_FOLDER_LIMIT -> AppliedPatches.raiseFolderLimitDescription();
            case HIDE_ADS -> AppliedPatches.hideAdsDescription();
            case HIDE_PROMOTIONS -> AppliedPatches.hidePromotionsDescription();
            case HIDE_NAVIGATION_BUTTONS -> AppliedPatches.hideNavigationButtonsDescription();
            case FLOATING_NAVIGATION_BAR -> AppliedPatches.floatingNavigationBarDescription();
            case HIDE_MORE_ITEMS -> AppliedPatches.hideMoreItemsDescription();
            case REMOVE_ONLINE_STATUS_LIMIT -> AppliedPatches.removeOnlineStatusLimitDescription();
            case DISABLE_ANALYTICS -> AppliedPatches.disableAnalyticsDescription();
            case LINK_AS_SECONDARY_DEVICE -> AppliedPatches.linkAsSecondaryDeviceDescription();
            case UNLOCK_VIBER_PLUS -> AppliedPatches.unlockViberPlusDescription();
        };
    }

    public boolean applied() {
        return switch (this) {
            case REMOVE_LIST_GAPS -> AppliedPatches.removeListGaps();
            case REMOVE_TYPING_PRIVACY_BANNER -> AppliedPatches.removeTypingPrivacyBanner();
            case REMOVE_CHAT_PAYMENTS -> AppliedPatches.removeChatPayments();
            case REMOVE_DELETED_MESSAGE_NOTICES -> AppliedPatches.removeDeletedMessageNotices();
            case KEEP_DELETED_MESSAGES -> AppliedPatches.keepDeletedMessages();
            case KEEP_EDIT_HISTORY -> AppliedPatches.keepEditHistory();
            case CHAT_BACKUP_TO_FILE -> AppliedPatches.chatBackupToFile();
            case HIDE_IMAGE_REMIX -> AppliedPatches.hideImageRemix();
            case DISABLE_AI_FEATURES -> AppliedPatches.disableAiFeatures();
            case COMPACT_CHATGPT_REPLIES -> AppliedPatches.compactChatGptReplies();
            case START_FOLDER -> AppliedPatches.startFolder();
            case UNFILED_CHATS -> AppliedPatches.unfiledChats();
            case HIDE_FOLDERED_GROUPS -> AppliedPatches.hideFolderedGroups();
            case RAISE_FOLDER_LIMIT -> AppliedPatches.raiseFolderLimit();
            case DISAPPEARING_MEDIA_PRIVACY -> AppliedPatches.disappearingMediaPrivacy();
            case SAVE_DISAPPEARING_MEDIA -> AppliedPatches.saveDisappearingMedia();
            case HIDE_ADS -> AppliedPatches.hideAds();
            case HIDE_PROMOTIONS -> AppliedPatches.hidePromotions();
            case HIDE_MORE_ITEMS -> AppliedPatches.hideMoreItems();
            case HIDE_NAVIGATION_BUTTONS -> AppliedPatches.hideNavigationButtons();
            case FLOATING_NAVIGATION_BAR -> AppliedPatches.floatingNavigationBar();
            case FILTER_BUSINESS_CHATS -> AppliedPatches.filterBusinessChats();
            case IGNORE_ACCENTS_IN_CONTACT_SEARCH -> AppliedPatches.ignoreAccentsInContactSearch();
            case SNOOZE_CHATS_FOREVER -> AppliedPatches.snoozeChatsForever();
            case MUTE_REACTION_SOUND -> AppliedPatches.muteReactionSound();
            case REMOVE_ONLINE_STATUS_LIMIT -> AppliedPatches.removeOnlineStatusLimit();
            case DISABLE_ANALYTICS -> AppliedPatches.disableAnalytics();
            case LINK_AS_SECONDARY_DEVICE -> AppliedPatches.linkAsSecondaryDevice();
            case UNLOCK_VIBER_PLUS -> AppliedPatches.unlockViberPlus();
        };
    }

    public String icon() {
        return "hx_viber_ic_" + name().toLowerCase(Locale.ROOT);
    }

}
