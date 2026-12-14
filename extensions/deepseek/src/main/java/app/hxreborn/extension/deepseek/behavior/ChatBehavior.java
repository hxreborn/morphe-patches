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
package app.hxreborn.extension.deepseek.behavior;

import android.content.SharedPreferences;

@SuppressWarnings("unused")
public final class ChatBehavior {

    private ChatBehavior() {
    }

    public static boolean containsSelectText(SharedPreferences host, String key) {
        return contains(BehaviorSetting.SELECT_TEXT, host, key);
    }

    public static boolean readSelectText(SharedPreferences host, String key) {
        return readBoolean(BehaviorSetting.SELECT_TEXT, host, key);
    }

    public static boolean containsSelectionStyle(SharedPreferences host, String key) {
        return contains(BehaviorSetting.SELECTION_STYLE, host, key);
    }

    public static boolean readSelectionStyle(SharedPreferences host, String key) {
        return readBoolean(BehaviorSetting.SELECTION_STYLE, host, key);
    }

    public static boolean containsSingleDollarMath(SharedPreferences host, String key) {
        return contains(BehaviorSetting.SINGLE_DOLLAR_MATH, host, key);
    }

    public static boolean readSingleDollarMath(SharedPreferences host, String key) {
        return readBoolean(BehaviorSetting.SINGLE_DOLLAR_MATH, host, key);
    }

    public static boolean containsHtmlPreview(SharedPreferences host, String key) {
        return contains(BehaviorSetting.HTML_PREVIEW, host, key);
    }

    public static boolean readHtmlPreview(SharedPreferences host, String key) {
        return readBoolean(BehaviorSetting.HTML_PREVIEW, host, key);
    }

    public static boolean containsSearchAtLaunch(SharedPreferences host, String key) {
        return contains(BehaviorSetting.SEARCH_AT_LAUNCH, host, key);
    }

    public static String readSearchAtLaunch(SharedPreferences host, String key) {
        return readText(BehaviorSetting.SEARCH_AT_LAUNCH, host, key);
    }

    public static boolean containsSearchInNewChats(SharedPreferences host, String key) {
        return contains(BehaviorSetting.SEARCH_IN_NEW_CHATS, host, key);
    }

    public static String readSearchInNewChats(SharedPreferences host, String key) {
        return readText(BehaviorSetting.SEARCH_IN_NEW_CHATS, host, key);
    }

    static boolean contains(BehaviorSetting setting, SharedPreferences host, String key) {
        return setting.chosen() != null || host.contains(key);
    }

    static boolean readBoolean(BehaviorSetting setting, SharedPreferences host, String key) {
        BehaviorChoice choice = setting.chosen();
        return (choice != null) ? choice.booleanValue() : host.getBoolean(key, false);
    }

    static String readText(BehaviorSetting setting, SharedPreferences host, String key) {
        BehaviorChoice choice = setting.chosen();
        return (choice != null) ? choice.hostValue : host.getString(key, null);
    }

}
