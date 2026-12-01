/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.outlook.settings;

import java.util.Map;

final class PatchIcons {

    static final String UNREAD = "hx_outlook_ic_unread";

    static final String ADS = "hx_outlook_ic_ads";

    static final String TEMPLATES = "hx_outlook_ic_templates";

    static final String SEARCH = "hx_outlook_ic_search";

    static final String COPILOT = "hx_outlook_ic_copilot";

    static final String SHORTCUT = "hx_outlook_ic_shortcut";

    static final String CALENDAR = "hx_outlook_ic_calendar";

    static final String APPS = "hx_outlook_ic_apps";

    static final String NAVIGATION = "hx_outlook_ic_navigation";

    static final String RESET = "hx_outlook_ic_reset";

    static final String INFO = "hx_outlook_ic_info";

    static final String PATCHES = "hx_outlook_ic_patches";

    static final String BACK = "hx_outlook_ic_back";

    private static final String THEMES = "hx_outlook_ic_themes";

    private static final String SIGN_IN = "hx_outlook_ic_sign_in";

    private static final String GMS = "hx_outlook_ic_gms";

    private static final Map<String, String> APPLIED = Map.of("keepMessagesUnread", UNREAD, "removeInboxAds", ADS,
            "openEmailTemplates", TEMPLATES, "selectMultipleSearchResults", SEARCH, "hideCopilot", COPILOT,
            "addUnreadShortcut", SHORTCUT, "hideNavigationButtons", NAVIGATION, "addCustomThemes", THEMES,
            "fixSignIn", SIGN_IN, "gmsCoreSupport", GMS);

    private PatchIcons() {
    }

    static String forApplied(String key) {
        return APPLIED.get(key);
    }

}
