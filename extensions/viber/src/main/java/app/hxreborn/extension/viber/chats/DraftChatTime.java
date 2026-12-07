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
package app.hxreborn.extension.viber.chats;

import android.content.ContentValues;
import android.database.Cursor;

@SuppressWarnings("unused")
public final class DraftChatTime {

    private static final String DATE = "date";

    private static final String MESSAGE_DRAFT = "message_draft";

    private static final String STORED_DRAFT_QUERY = "SELECT 1 FROM conversations WHERE _id=? AND message_draft<>''";

    private static final int CONVERSATION_ID_ARGUMENT = 0;

    private DraftChatTime() {
    }

    static Cursor query(Object database, String sql, String[] arguments) {
        return null;
    }

    static Long queryLastMessageDate(long conversationId) {
        return null;
    }

    public static void restoreLastMessageTime(Object database, ContentValues draftValues, String[] arguments) {
        if (!"".equals(draftValues.getAsString(MESSAGE_DRAFT))) {
            return;
        }
        String conversationId = arguments[CONVERSATION_ID_ARGUMENT];
        try (Cursor storedDraft = query(database, STORED_DRAFT_QUERY, new String[] { conversationId })) {
            if (storedDraft == null || !storedDraft.moveToFirst()) {
                return;
            }
        }
        Long date = queryLastMessageDate(Long.parseLong(conversationId));
        if (date != null && date > 0) {
            draftValues.put(DATE, date);
        }
    }

}
