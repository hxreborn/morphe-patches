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
package app.hxreborn.extension.deepseek.chat.menu;

import java.lang.ref.ReferenceQueue;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import android.content.Context;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.chat.continuechat.ContinueChatRow;
import app.hxreborn.extension.deepseek.chat.exportmarkdown.ChatExportRow;

@SuppressWarnings("unused")
public final class MessageMenu {

    private static final String STRING_TYPE = "string";

    private static final MenuRow DETAILS = new DetailsRow();

    private static final MenuRow CHAT_EXPORT = new ChatExportRow();

    private static final MenuRow CONTINUE_CHAT = new ContinueChatRow();

    private static final List<MenuRow> ASSISTANT_ROWS = Collections.unmodifiableList(
            Arrays.<MenuRow>asList(new MarkdownCopyRow(), new ReasoningCopyRow(), CHAT_EXPORT, CONTINUE_CHAT, DETAILS));

    private static final List<MenuRow> USER_ROWS = Collections
        .unmodifiableList(Arrays.<MenuRow>asList(CHAT_EXPORT, CONTINUE_CHAT, DETAILS));

    private static final Map<IdentityKey, Map<MenuRow, Object>> ITEMS = new HashMap<>();

    private static final ReferenceQueue<Object> STALE_KEYS = new ReferenceQueue<>();

    private MessageMenu() {
    }

    public static void appendAssistantRows(List<Object> items, Object message, Object session) {
        append(items, ASSISTANT_ROWS, message, session);
    }

    public static void appendUserRows(List<Object> items, Object message, Object session) {
        append(items, USER_ROWS, message, session);
    }

    static void append(List<Object> items, List<MenuRow> rows, Object message, Object session) {
        if (message == null) {
            return;
        }
        for (MenuRow row : rows) {
            if (!row.enabled()) {
                continue;
            }
            Object item = cachedItem(row, message, session);
            if (item != null) {
                items.add(item);
            }
        }
    }

    public static Object item(Object icon, int labelResource, Object message, Object session, MenuAction action) {
        return hostItem(icon, labelResource, new MenuClick(message, session, action));
    }

    public static int labelResource(String name) {
        Context context = PatchSettings.applicationContext();
        if (context == null) {
            return 0;
        }
        return context.getResources().getIdentifier(name, STRING_TYPE, context.getPackageName());
    }

    static Object copyIcon() {
        return null;
    }

    public static Object shareIcon() {
        return null;
    }

    public static String messageText(Object message) {
        return null;
    }

    static List<?> fragments(Object message) {
        return Collections.emptyList();
    }

    static String reasoningOf(Object fragment) {
        return null;
    }

    private static Object hostItem(Object icon, int labelResource, Object click) {
        return null;
    }

    private static synchronized Object cachedItem(MenuRow row, Object message, Object session) {
        removeStaleKeys();
        IdentityKey key = new IdentityKey(message, null);
        Map<MenuRow, Object> byRow = ITEMS.get(key);
        if (byRow == null) {
            byRow = new HashMap<>();
            ITEMS.put(new IdentityKey(message, STALE_KEYS), byRow);
        }
        Object item = byRow.get(row);
        if (item == null) {
            item = row.item(message, session);
            if (item != null) {
                byRow.put(row, item);
            }
        }
        return item;
    }

    private static void removeStaleKeys() {
        Object stale = STALE_KEYS.poll();
        while (stale != null) {
            ITEMS.remove(stale);
            stale = STALE_KEYS.poll();
        }
    }

}
