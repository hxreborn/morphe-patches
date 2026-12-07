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
import android.database.sqlite.SQLiteDatabase;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = DraftChatTimeTest.HostDatabase.class)
public final class DraftChatTimeTest {

    private static final long CONVERSATION_ID = 4L;

    private static final long LAST_MESSAGE_DATE = 1_000L;

    private static Long lastMessageDate;

    private SQLiteDatabase database;

    @Before
    public void prepare() {
        lastMessageDate = LAST_MESSAGE_DATE;
        this.database = SQLiteDatabase.create(null);
        this.database.execSQL("CREATE TABLE conversations (_id INTEGER PRIMARY KEY, message_draft TEXT)");
    }

    @After
    public void close() {
        this.database.close();
    }

    @Test
    public void deletedDraftRestoresLastMessageTime() {
        insertConversation("'draft'");

        Assert.assertEquals(Long.valueOf(LAST_MESSAGE_DATE), saveDraft("").getAsLong("date"));
    }

    @Test
    public void changedDraftLeavesDateUntouched() {
        insertConversation("'draft'");

        Assert.assertFalse(saveDraft("draft two").containsKey("date"));
    }

    @Test
    public void conversationWithoutDraftLeavesDateUntouched() {
        insertConversation("''");

        Assert.assertFalse(saveDraft("").containsKey("date"));
    }

    @Test
    public void conversationNeverDraftedLeavesDateUntouched() {
        insertConversation("NULL");

        Assert.assertFalse(saveDraft("").containsKey("date"));
    }

    @Test
    public void conversationWithoutMessagesLeavesDateUntouched() {
        insertConversation("'draft'");
        lastMessageDate = 0L;

        Assert.assertFalse(saveDraft("").containsKey("date"));
    }

    @Test
    public void missingMessageDateLeavesDateUntouched() {
        insertConversation("'draft'");
        lastMessageDate = null;

        Assert.assertFalse(saveDraft("").containsKey("date"));
    }

    private void insertConversation(String draft) {
        this.database.execSQL("INSERT INTO conversations VALUES (" + CONVERSATION_ID + ", " + draft + ")");
    }

    private ContentValues saveDraft(String draft) {
        ContentValues values = new ContentValues();
        values.put("message_draft", draft);
        DraftChatTime.restoreLastMessageTime(this.database, values,
                new String[] { Long.toString(CONVERSATION_ID), draft, "" });
        return values;
    }

    @Implements(value = DraftChatTime.class, isInAndroidSdk = false)
    @SuppressWarnings({ "unused", "ProtectedMemberInFinalClass" })
    public static final class HostDatabase {

        @Implementation
        protected static Cursor query(Object database, String sql, String[] arguments) {
            return ((SQLiteDatabase) database).rawQuery(sql, arguments);
        }

        @Implementation
        protected static Long queryLastMessageDate(long conversationId) {
            return lastMessageDate;
        }

    }

}
