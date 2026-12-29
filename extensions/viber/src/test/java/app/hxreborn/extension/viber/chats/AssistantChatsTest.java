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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = AiPreferencesTest.EnabledSettings.class,
        instrumentedPackages = "app.hxreborn.extension.viber")
public class AssistantChatsTest {

    private static final long AI_ASSISTANT = 1L << 22;

    private static final long SHADOW_CHAT = 1L << 33;

    private static final List<Integer> ASSISTANT_BITS = Arrays.asList(29, 31, 34, 39, 41, 42, 43, 44, 45, 46);

    private static final List<Integer> OTHER_CHAT_BITS = Arrays.asList(21, 22, 27, 28, 30, 32, 35, 38, 40);

    private static final String SELECTION = "conversations.deleted = 0 AND ";

    private static final String FOLDER_SELECTION = "conversations.deleted = 0";

    private static final String MARKED_UNREAD = "SELECT COUNT() FROM conversations WHERE flags & (1 << 33) != 0  "
            + "AND flags2 & (1 << 33) = 0  AND conversation_type <> 7";

    private static final String UNREAD_SUM = "SELECT SUM([messages].[unread]) AS unread FROM messages "
            + "WHERE [messages].[unread] > 0  AND [messages].[conversation_id] IN(SELECT _id FROM conversations "
            + "WHERE flags & (1 << 18) = 0  AND flags2 & (1 << 33) = 0  AND flags2 & (1 << 20) = 0)";

    private static final String NOTIFICATIONS = "SELECT COUNT(*) FROM messages LEFT OUTER JOIN conversations "
            + "ON (messages.conversation_id=conversations._id) WHERE messages.unread>0 "
            + "AND conversations.flags2 & (1 << 33)=0 AND (conversations.flags & (1 << 24))=0";

    private static final String UNREAD_CHATS = "select count(*) from view_unread_conversation "
            + "where view_unread_conversation.conversation_type not in (7)";

    private static final String FOLDER_CHATS = "SELECT COUNT(*) FROM `folders_to_chats` AS _junction "
            + "INNER JOIN `view_unread_conversation` ON (_junction.`conversation_id` = "
            + "`view_unread_conversation`.`_id`) WHERE _junction.`folder_id` IN (1)";

    private SQLiteDatabase database;

    @Before
    public void createChats() {
        database = SQLiteDatabase.create(null);
        database.execSQL("CREATE TABLE conversations (_id INTEGER PRIMARY KEY, deleted INTEGER, "
                + "conversation_type INTEGER, flags INTEGER, flags2 INTEGER)");
        database.execSQL("CREATE TABLE messages (conversation_id INTEGER, unread INTEGER)");
        database.execSQL("CREATE TABLE folders_to_chats (folder_id INTEGER, conversation_id INTEGER)");
        database.execSQL("CREATE VIEW view_unread_conversation AS SELECT _id, conversation_type, flags2 "
                + "FROM conversations");
        for (int bit : ASSISTANT_BITS) {
            addChat(1L << bit | AI_ASSISTANT);
        }
        for (int bit : OTHER_CHAT_BITS) {
            addChat(1L << bit);
        }
        addChat(0);
        addChat(SHADOW_CHAT);
    }

    @After
    public void closeDatabase() {
        database.close();
        AiPreferencesTest.EnabledSettings.enabled = true;
    }

    @Test
    public void hidesEveryAssistantChat() {
        for (int bit : ASSISTANT_BITS) {
            Assert.assertTrue("bit " + bit, AssistantChats.isHidden(1L << bit | AI_ASSISTANT));
        }
    }

    @Test
    public void keepsOtherChats() {
        Assert.assertFalse(AssistantChats.isHidden(0));
        for (int bit : OTHER_CHAT_BITS) {
            Assert.assertFalse("bit " + bit, AssistantChats.isHidden(1L << bit));
        }
    }

    @Test
    public void leavesAssistantChatsOutOfChatList() {
        Assert.assertEquals(11, count(chatList()));
    }

    @Test
    public void leavesAssistantChatsOutOfFolders() {
        String query = "SELECT COUNT(*) FROM conversations WHERE ";
        Assert.assertEquals(21, count(query + FOLDER_SELECTION));
        Assert.assertEquals(11, count(query + AssistantChats.filterFolderSelection(FOLDER_SELECTION)));
    }

    @Test
    public void leavesAssistantChatsOutOfUnreadCounts() {
        for (String query : Arrays.asList(MARKED_UNREAD, UNREAD_SUM, NOTIFICATIONS)) {
            Assert.assertEquals(query, 20, count(query));
            Assert.assertEquals(query, 10, count(AssistantChats.filterConversationQuery(query)));
        }
    }

    @Test
    public void leavesAssistantChatsOutOfUnreadChatQueries() {
        for (String query : Arrays.asList(UNREAD_CHATS, FOLDER_CHATS)) {
            Assert.assertEquals(query, 21, count(query));
            Assert.assertEquals(query, 11, count(AssistantChats.filterUnreadViewQuery(query)));
        }
    }

    @Test
    public void keepsChatsWithoutFlags() {
        database.execSQL("INSERT INTO conversations VALUES (NULL, 0, 0, 0, NULL)");
        Assert.assertEquals(12, count(chatList()));
        Assert.assertEquals(12, count(AssistantChats.filterUnreadViewQuery(UNREAD_CHATS)));
    }

    @Test
    public void preservesHostValuesWhenDisabled() {
        AiPreferencesTest.EnabledSettings.enabled = false;
        for (int bit : ASSISTANT_BITS) {
            Assert.assertFalse(AssistantChats.isHidden(1L << bit));
        }
        Assert.assertEquals(SELECTION, AssistantChats.filterSelection(SELECTION));
        Assert.assertEquals(FOLDER_SELECTION, AssistantChats.filterFolderSelection(FOLDER_SELECTION));
        Assert.assertEquals(UNREAD_SUM, AssistantChats.filterConversationQuery(UNREAD_SUM));
        Assert.assertEquals(UNREAD_CHATS, AssistantChats.filterUnreadViewQuery(UNREAD_CHATS));
    }

    @Test
    public void preservesNullQueries() {
        Assert.assertEquals(Collections.nCopies(4, null),
                Arrays.asList(AssistantChats.filterSelection(null), AssistantChats.filterFolderSelection(null),
                        AssistantChats.filterConversationQuery(null), AssistantChats.filterUnreadViewQuery(null)));
    }

    private void addChat(long flags2) {
        database.execSQL("INSERT INTO conversations VALUES (NULL, 0, 0, 1 << 33, ?)", new Object[] { flags2 });
        database.execSQL("INSERT INTO messages VALUES (last_insert_rowid(), 1)");
        database.execSQL("INSERT INTO folders_to_chats SELECT 1, MAX(_id) FROM conversations");
    }

    private long count(String query) {
        return DatabaseUtils.longForQuery(database, query, null);
    }

    private static String chatList() {
        return "SELECT COUNT(*) FROM conversations WHERE " + AssistantChats.filterSelection(SELECTION) + "1";
    }

}
