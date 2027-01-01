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
package app.hxreborn.extension.patreon.navigation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import app.hxreborn.extension.patreon.PatchSettings;

@SuppressWarnings("unused")
public final class NavigationButtons {

    public static final String FEED = "MemberModeHomeTab";

    public static final String LIBRARY = "MemberModeLibraryTab";

    public static final String QUIP = "MemberModeCreateQuickPostTab";

    public static final String COMMUNITY = "MemberModeChatTab";

    public static final String NOTIFICATIONS = "MemberModeNotificationsTab";

    public static final String[] TABS = { FEED, LIBRARY, QUIP, COMMUNITY, NOTIFICATIONS };

    public static final String[] TAB_LABELS = { "Feed", "Library", "Quip", "Community", "Notifications" };

    public static final String[] TAB_ICONS = { "hx_patreon_ic_feed", "hx_patreon_ic_library", "hx_patreon_ic_quip",
            "hx_patreon_ic_community", "hx_patreon_ic_notifications" };

    public static final String HIDE_TAB_KEY_PREFIX = "hide_navigation_tab_";

    private static final String MEMBER_MODE_PREFIX = "MemberMode";

    private static final String FEED_EXCEPTION = " unless Library and Community are hidden";

    private NavigationButtons() {
    }

    public static boolean isPatched() {
        return false;
    }

    public static String[] tabDescriptions() {
        return new String[] { withFeedException(feedDescription()), libraryDescription(), quipDescription(),
                communityDescription(), notificationsDescription() };
    }

    public static String feedDescription() {
        return null;
    }

    public static String libraryDescription() {
        return null;
    }

    public static String quipDescription() {
        return null;
    }

    public static String communityDescription() {
        return null;
    }

    public static String notificationsDescription() {
        return null;
    }

    public static String defaultHiddenTabs() {
        return "";
    }

    public static Object[] visibleTabs(Object[] tabs) {
        List<Object> visible = new ArrayList<>(tabs.length);
        for (Object tab : tabs) {
            if (tab != null && !isHidden(memberModeName(tab.toString()))) {
                visible.add(tab);
            }
        }
        return visible.toArray();
    }

    private static String memberModeName(String tab) {
        return tab.startsWith(MEMBER_MODE_PREFIX) ? tab : MEMBER_MODE_PREFIX + tab;
    }

    public static boolean startsOnLibrary() {
        return isHidden(FEED) && !isHiddenByUser(LIBRARY);
    }

    public static boolean startsOnCommunity() {
        return isHidden(FEED) && isHiddenByUser(LIBRARY) && !isHiddenByUser(COMMUNITY);
    }

    static String withFeedException(String description) {
        if (description == null) {
            return null;
        }
        int end = description.endsWith(".") ? description.length() - 1 : description.length();
        return description.substring(0, end) + FEED_EXCEPTION;
    }

    static boolean isHidden(String tab) {
        if (FEED.equals(tab)) {
            return isHiddenByUser(FEED) && !(isHiddenByUser(LIBRARY) && isHiddenByUser(COMMUNITY));
        }
        return isHiddenByUser(tab);
    }

    public static boolean isHiddenByUser(String tab) {
        return PatchSettings.isEnabled(HIDE_TAB_KEY_PREFIX + tab, defaultHidden().contains(tab));
    }

    public static boolean isAnyTabHiddenByUser() {
        for (String tab : TABS) {
            if (isHiddenByUser(tab)) {
                return true;
            }
        }
        return false;
    }

    public static void setHiddenByUser(String tab, boolean hidden) {
        PatchSettings.setEnabled(HIDE_TAB_KEY_PREFIX + tab, hidden);
    }

    private static List<String> defaultHidden() {
        return Arrays.asList(defaultHiddenTabs().split(","));
    }

    public static String patchName() {
        return null;
    }

}
