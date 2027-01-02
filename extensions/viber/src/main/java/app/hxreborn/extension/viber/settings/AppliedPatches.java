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
            "hidePromotions", "hideMoreItems", "changeHeader", "hideNavigationButtons", "startFolder", "unfiledChats",
            "hideFolderedGroups", "raiseFolderLimit", "disappearingMediaPrivacy", "saveDisappearingMedia",
            "filterBusinessChats", "muteBusinessChats", "ignoreAccentsInContactSearch", "exportContactPhotos",
            "snoozeChatsForever", "muteReactionSound",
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

    public static boolean gmsCoreSupport() {
        return isApplied("gmsCoreSupport");
    }

    public static boolean cloneApp() {
        return isApplied("cloneApp");
    }

    static List<String> keys() {
        return KEYS;
    }

}
