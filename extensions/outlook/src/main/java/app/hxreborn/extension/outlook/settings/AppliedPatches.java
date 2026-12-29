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
package app.hxreborn.extension.outlook.settings;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("unused")
public final class AppliedPatches {

    public static final String KEEP_MESSAGES_UNREAD = "keepMessagesUnread";

    public static final String KEEP_NOTIFICATIONS_DISMISSED = "keepNotificationsDismissed";

    public static final String REMOVE_INBOX_ADS = "removeInboxAds";

    public static final String OPEN_EMAIL_TEMPLATES = "openEmailTemplates";

    public static final String SELECT_MULTIPLE_SEARCH_RESULTS = "selectMultipleSearchResults";

    public static final String MOVE_ACTION_BUTTONS_TO_TOP = "moveActionButtonsToTop";

    public static final String IMPROVE_EMAIL_PRINTING = "improveEmailPrinting";

    public static final String HIDE_COPILOT = "hideCopilot";

    public static final String ADD_UNREAD_SHORTCUT = "addUnreadShortcut";

    public static final String HIDE_NAVIGATION_BUTTONS = "hideNavigationButtons";

    public static final String ADD_CUSTOM_THEMES = "addCustomThemes";

    public static final String MATERIAL3_LOADING_INDICATOR = "material3LoadingIndicator";

    public static final String SUMMARIZE_MESSAGES_WITH_AI = "summarizeMessagesWithAi";

    public static final String FLOATING_NAVIGATION_BAR = "floatingNavigationBar";

    private static final List<String> KEYS = Collections.unmodifiableList(Arrays.asList("fixSignIn", REMOVE_INBOX_ADS,
            KEEP_MESSAGES_UNREAD, KEEP_NOTIFICATIONS_DISMISSED, ADD_UNREAD_SHORTCUT, OPEN_EMAIL_TEMPLATES,
            SUMMARIZE_MESSAGES_WITH_AI, HIDE_COPILOT, SELECT_MULTIPLE_SEARCH_RESULTS, MOVE_ACTION_BUTTONS_TO_TOP,
            IMPROVE_EMAIL_PRINTING, HIDE_NAVIGATION_BUTTONS, FLOATING_NAVIGATION_BAR, ADD_CUSTOM_THEMES,
            "unlockDynamicColorsTheme", MATERIAL3_LOADING_INDICATOR, "gmsCoreSupport"));

    private AppliedPatches() {
    }

    private static String metadata(String key, boolean description) {
        return null;
    }

    public static List<String> keys() {
        return KEYS;
    }

    public static boolean isApplied(String key) {
        return name(key) != null;
    }

    public static String name(String key) {
        return metadata(key, false);
    }

}
