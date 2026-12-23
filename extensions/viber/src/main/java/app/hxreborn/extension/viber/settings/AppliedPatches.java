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

import java.util.List;

@SuppressWarnings("unused")
public final class AppliedPatches {

    private static final List<String> KEYS = List.of("removeListGaps", "removeTypingPrivacyBanner", "disableAiFeatures",
            "removeChatPayments", "removeDeletedMessageNotices", "keepDeletedMessages", "hideImageRemix", "hideAds",
            "hidePromotions", "hideMoreItems", "hideNavigationButtons", "startFolder", "unfiledChats",
            "hideFolderedGroups", "raiseFolderLimit", "disappearingMediaPrivacy", "saveDisappearingMedia",
            "filterBusinessChats", "ignoreAccentsInContactSearch", "snoozeChatsForever", "muteReactionSound",
            "removeOnlineStatusLimit", "disableAnalytics", "disableUpdatePrompts", "linkAsSecondaryDevice",
            "spoofSignature", "gmsCoreSupport", "explainDriveErrors", "unlockViberPlus", "hidePolishMessage",
            "hideViberDating", "removeCallerIdPrompts", "removeLockedPlusItems", "floatingNavigationBar",
            "keepEditHistory", "fixDraftChatTime", "showWhoCalledInGroups", "chatBackupToFile", "compactChatGptReplies",
            "sendAnyFileType", "cloneApp");

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    static boolean isApplied(String key) {
        return name(key) != null;
    }

    static String name(String key) {
        return metadata(key, false);
    }

    static String description(String key) {
        return metadata(key, true);
    }

    public static boolean disableAiFeatures() {
        return isApplied("disableAiFeatures");
    }

    public static String disableAiFeaturesName() {
        return name("disableAiFeatures");
    }

    public static String disableAiFeaturesDescription() {
        return description("disableAiFeatures");
    }

    public static boolean compactChatGptReplies() {
        return isApplied("compactChatGptReplies");
    }

    public static String compactChatGptRepliesName() {
        return name("compactChatGptReplies");
    }

    public static String compactChatGptRepliesDescription() {
        return description("compactChatGptReplies");
    }

    public static boolean removeChatPayments() {
        return isApplied("removeChatPayments");
    }

    public static String removeChatPaymentsName() {
        return name("removeChatPayments");
    }

    public static String removeChatPaymentsDescription() {
        return description("removeChatPayments");
    }

    public static boolean hideAds() {
        return isApplied("hideAds");
    }

    public static String hideAdsName() {
        return name("hideAds");
    }

    public static String hideAdsDescription() {
        return description("hideAds");
    }

    public static boolean hideMoreItems() {
        return isApplied("hideMoreItems");
    }

    public static String hideMoreItemsName() {
        return name("hideMoreItems");
    }

    public static String hideMoreItemsDescription() {
        return description("hideMoreItems");
    }

    public static boolean hideNavigationButtons() {
        return isApplied("hideNavigationButtons");
    }

    public static String hideNavigationButtonsName() {
        return name("hideNavigationButtons");
    }

    public static String hideNavigationButtonsDescription() {
        return description("hideNavigationButtons");
    }

    public static boolean floatingNavigationBar() {
        return isApplied("floatingNavigationBar");
    }

    public static String floatingNavigationBarName() {
        return name("floatingNavigationBar");
    }

    public static String floatingNavigationBarDescription() {
        return description("floatingNavigationBar");
    }

    public static boolean startFolder() {
        return isApplied("startFolder");
    }

    public static String startFolderName() {
        return name("startFolder");
    }

    public static String startFolderDescription() {
        return description("startFolder");
    }

    public static boolean unfiledChats() {
        return isApplied("unfiledChats");
    }

    public static String unfiledChatsName() {
        return name("unfiledChats");
    }

    public static String unfiledChatsDescription() {
        return description("unfiledChats");
    }

    public static boolean hideFolderedGroups() {
        return isApplied("hideFolderedGroups");
    }

    public static String hideFolderedGroupsName() {
        return name("hideFolderedGroups");
    }

    public static String hideFolderedGroupsDescription() {
        return description("hideFolderedGroups");
    }

    public static boolean raiseFolderLimit() {
        return isApplied("raiseFolderLimit");
    }

    public static String raiseFolderLimitName() {
        return name("raiseFolderLimit");
    }

    public static String raiseFolderLimitDescription() {
        return description("raiseFolderLimit");
    }

    public static boolean filterBusinessChats() {
        return isApplied("filterBusinessChats");
    }

    public static String filterBusinessChatsName() {
        return name("filterBusinessChats");
    }

    public static String filterBusinessChatsDescription() {
        return description("filterBusinessChats");
    }

    public static boolean disableAnalytics() {
        return isApplied("disableAnalytics");
    }

    public static String disableAnalyticsName() {
        return name("disableAnalytics");
    }

    public static String disableAnalyticsDescription() {
        return description("disableAnalytics");
    }

    public static boolean ignoreAccentsInContactSearch() {
        return isApplied("ignoreAccentsInContactSearch");
    }

    public static String ignoreAccentsInContactSearchName() {
        return name("ignoreAccentsInContactSearch");
    }

    public static String ignoreAccentsInContactSearchDescription() {
        return description("ignoreAccentsInContactSearch");
    }

    public static boolean snoozeChatsForever() {
        return isApplied("snoozeChatsForever");
    }

    public static String snoozeChatsForeverName() {
        return name("snoozeChatsForever");
    }

    public static String snoozeChatsForeverDescription() {
        return description("snoozeChatsForever");
    }

    public static boolean muteReactionSound() {
        return isApplied("muteReactionSound");
    }

    public static String muteReactionSoundName() {
        return name("muteReactionSound");
    }

    public static String muteReactionSoundDescription() {
        return description("muteReactionSound");
    }

    public static boolean removeOnlineStatusLimit() {
        return isApplied("removeOnlineStatusLimit");
    }

    public static String removeOnlineStatusLimitName() {
        return name("removeOnlineStatusLimit");
    }

    public static String removeOnlineStatusLimitDescription() {
        return description("removeOnlineStatusLimit");
    }

    public static boolean disappearingMediaPrivacy() {
        return isApplied("disappearingMediaPrivacy");
    }

    public static String disappearingMediaPrivacyName() {
        return name("disappearingMediaPrivacy");
    }

    public static String disappearingMediaPrivacyDescription() {
        return description("disappearingMediaPrivacy");
    }

    public static boolean saveDisappearingMedia() {
        return isApplied("saveDisappearingMedia");
    }

    public static String saveDisappearingMediaName() {
        return name("saveDisappearingMedia");
    }

    public static String saveDisappearingMediaDescription() {
        return description("saveDisappearingMedia");
    }

    public static boolean hidePromotions() {
        return isApplied("hidePromotions");
    }

    public static String hidePromotionsName() {
        return name("hidePromotions");
    }

    public static String hidePromotionsDescription() {
        return description("hidePromotions");
    }

    public static boolean disableUpdatePrompts() {
        return isApplied("disableUpdatePrompts");
    }

    public static boolean linkAsSecondaryDevice() {
        return isApplied("linkAsSecondaryDevice");
    }

    public static String linkAsSecondaryDeviceName() {
        return name("linkAsSecondaryDevice");
    }

    public static String linkAsSecondaryDeviceDescription() {
        return description("linkAsSecondaryDevice");
    }

    public static boolean spoofSignature() {
        return isApplied("spoofSignature");
    }

    public static boolean cloneApp() {
        return isApplied("cloneApp");
    }

    public static boolean gmsCoreSupport() {
        return isApplied("gmsCoreSupport");
    }

    public static boolean unlockViberPlus() {
        return isApplied("unlockViberPlus");
    }

    public static String unlockViberPlusName() {
        return name("unlockViberPlus");
    }

    public static String unlockViberPlusDescription() {
        return description("unlockViberPlus");
    }

    public static boolean removeListGaps() {
        return isApplied("removeListGaps");
    }

    public static String removeListGapsName() {
        return name("removeListGaps");
    }

    public static String removeListGapsDescription() {
        return description("removeListGaps");
    }

    public static boolean removeTypingPrivacyBanner() {
        return isApplied("removeTypingPrivacyBanner");
    }

    public static String removeTypingPrivacyBannerName() {
        return name("removeTypingPrivacyBanner");
    }

    public static String removeTypingPrivacyBannerDescription() {
        return description("removeTypingPrivacyBanner");
    }

    public static boolean removeDeletedMessageNotices() {
        return isApplied("removeDeletedMessageNotices");
    }

    public static String removeDeletedMessageNoticesName() {
        return name("removeDeletedMessageNotices");
    }

    public static String removeDeletedMessageNoticesDescription() {
        return description("removeDeletedMessageNotices");
    }

    public static boolean keepEditHistory() {
        return isApplied("keepEditHistory");
    }

    public static String keepEditHistoryName() {
        return name("keepEditHistory");
    }

    public static String keepEditHistoryDescription() {
        return description("keepEditHistory");
    }

    public static boolean chatBackupToFile() {
        return isApplied("chatBackupToFile");
    }

    public static String chatBackupToFileName() {
        return name("chatBackupToFile");
    }

    public static String chatBackupToFileDescription() {
        return description("chatBackupToFile");
    }

    public static boolean keepDeletedMessages() {
        return isApplied("keepDeletedMessages");
    }

    public static String keepDeletedMessagesName() {
        return name("keepDeletedMessages");
    }

    public static String keepDeletedMessagesDescription() {
        return description("keepDeletedMessages");
    }

    public static boolean hideImageRemix() {
        return isApplied("hideImageRemix");
    }

    public static String hideImageRemixName() {
        return name("hideImageRemix");
    }

    public static String hideImageRemixDescription() {
        return description("hideImageRemix");
    }

    public static boolean explainDriveErrors() {
        return isApplied("explainDriveErrors");
    }

    static List<String> keys() {
        return KEYS;
    }

}
