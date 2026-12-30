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
package app.hxreborn.extension.viber.chats;

import java.util.regex.Pattern;

import app.hxreborn.extension.viber.PatchSettings;

@SuppressWarnings("unused")
public final class AssistantChats {

    private static final long CHATGPT = 1L << 29;

    private static final long NEWS_BRIEF = 1L << 31;

    private static final long HOROSCOPE = 1L << 34;

    private static final long QUIZ = 1L << 39;

    private static final long TODAY_IN_HISTORY = 1L << 41;

    private static final long GREETINGS = 1L << 42;

    private static final long UKRAINE_NEWS = 1L << 43;

    private static final long MOTIVATION = 1L << 44;

    private static final long DAILY_RECIPES = 1L << 45;

    private static final long DAILY_JOKE = 1L << 46;

    private static final long HIDDEN_CHATS = CHATGPT | NEWS_BRIEF | HOROSCOPE | QUIZ | TODAY_IN_HISTORY | GREETINGS
            | UKRAINE_NEWS | MOTIVATION | DAILY_RECIPES | DAILY_JOKE;

    private static final Pattern SHADOW_CHAT_EXCLUSION = Pattern.compile("flags2 & \\(1 << 33\\) ?= ?0");

    private static final String VISIBLE_CHAT = visibleChat("conversations");

    private static final String VISIBLE_UNREAD_CHAT = visibleChat("view_unread_conversation");

    private AssistantChats() {
    }

    public static boolean isHidden(long flags2) {
        return (flags2 & HIDDEN_CHATS) != 0 && PatchSettings.disableAiFeatures();
    }

    public static String filterSelection(String prefix) {
        if (prefix == null || !PatchSettings.disableAiFeatures()) {
            return prefix;
        }
        return prefix + VISIBLE_CHAT + " AND ";
    }

    public static String filterFolderSelection(String condition) {
        if (condition == null || !PatchSettings.disableAiFeatures()) {
            return condition;
        }
        return condition + " AND " + VISIBLE_CHAT;
    }

    public static String filterConversationQuery(String query) {
        if (query == null || !PatchSettings.disableAiFeatures()) {
            return query;
        }
        return SHADOW_CHAT_EXCLUSION.matcher(query).replaceAll("$0 AND " + VISIBLE_CHAT);
    }

    public static String filterUnreadViewQuery(String query) {
        if (query == null || !PatchSettings.disableAiFeatures()) {
            return query;
        }
        return query.replace(" where ", " where " + VISIBLE_UNREAD_CHAT + " and ")
            .replace(" WHERE ", " WHERE " + VISIBLE_UNREAD_CHAT + " AND ");
    }

    private static String visibleChat(String table) {
        return "(COALESCE(" + table + ".flags2, 0) & " + HIDDEN_CHATS + ") = 0";
    }

}
