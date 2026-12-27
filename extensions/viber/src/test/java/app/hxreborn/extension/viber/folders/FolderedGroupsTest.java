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
package app.hxreborn.extension.viber.folders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import app.hxreborn.extension.viber.PatchSettings;
import app.hxreborn.extension.viber.settings.AppliedPatches;
import app.hxreborn.extension.viber.settings.PatchSetting;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28,
        shadows = { FolderedGroupsTest.AppliedFolderedGroups.class, FolderedGroupsTest.HostFolderAccess.class },
        instrumentedPackages = "app.hxreborn.extension.viber")
@SuppressWarnings("deprecation")
public class FolderedGroupsTest {

    private static final int ALL_TAB = 0;

    private static final int UNREAD_TAB = 3;

    private static final int CUSTOM_TAB = 100;

    private static final String WHERE = "deleted = 0 ORDER BY _id";

    private static final Object MAIN_LIST_QUERY = new Object();

    private SQLiteDatabase database;

    @Before
    public void createConversations() {
        PatchSettings.initialize(RuntimeEnvironment.getApplication());
        PatchSettings.resetToDefaults();
        PatchSettings.setEnabled(PatchSetting.HIDE_FOLDERED_GROUPS.id, true);
        FolderedGroups.selectFolder(ALL_TAB);
        this.database = SQLiteDatabase.create(null);
        this.database.execSQL("CREATE TABLE conversations (_id INTEGER PRIMARY KEY, conversation_type INTEGER,"
                + " deleted INTEGER)");
        this.database.execSQL("CREATE TABLE folders (id TEXT PRIMARY KEY, type INTEGER)");
        this.database.execSQL("CREATE TABLE folders_to_chats (folder_id TEXT, conversation_id INTEGER)");
        this.database.execSQL("INSERT INTO folders VALUES ('work', 100), ('family', 100), ('customers', 2),"
                + " ('unfiled', 1), ('unread', 3)");
        this.database.execSQL("INSERT INTO conversations VALUES (1, 1, 0), (2, 1, 0), (3, 0, 0), (4, 5, 0),"
                + " (5, 5, 0), (6, 1, 1), (7, 4, 0), (8, 1, 0)");
        this.database.execSQL("INSERT INTO folders_to_chats VALUES ('work', 1), ('family', 1), ('work', 3),"
                + " ('work', 4), ('customers', 8), ('unfiled', 2), ('unread', 5), ('work', 6)");
    }

    @After
    public void closeConversations() {
        this.database.close();
        PatchSettings.resetToDefaults();
    }

    @Test
    public void hideGroupInCustomFolderFromAllTab() {
        Assert.assertFalse(readChats(WHERE).contains(1L));
    }

    @Test
    public void hideCommunityInCustomFolderFromAllTab() {
        Assert.assertFalse(readChats(WHERE).contains(4L));
    }

    @Test
    public void keepGroupOutsideCustomFolders() {
        Assert.assertTrue(readChats(WHERE).contains(2L));
        Assert.assertTrue(readChats(WHERE).contains(5L));
        Assert.assertTrue(readChats(WHERE).contains(8L));
    }

    @Test
    public void keepOneToOneChatInCustomFolder() {
        Assert.assertTrue(readChats(WHERE).contains(3L));
    }

    @Test
    public void keepOtherConversationTypes() {
        Assert.assertTrue(readChats(WHERE).contains(7L));
    }

    @Test
    public void listEveryVisibleChatOnceInOrder() {
        Assert.assertEquals(Arrays.asList(2L, 3L, 5L, 7L, 8L), readChats(WHERE));
    }

    @Test
    public void keepDeletedChatFilterOfOriginalSelection() {
        Assert.assertFalse(readChats(WHERE).contains(6L));
    }

    @Test
    public void reflectMembershipChangesWithoutChangingFolders() {
        this.database.execSQL("DELETE FROM folders_to_chats WHERE conversation_id = 1");
        this.database.execSQL("INSERT INTO folders_to_chats VALUES ('work', 2)");
        Assert.assertEquals(Arrays.asList(1L, 3L, 5L, 7L, 8L), readChats(WHERE));
    }

    @Test
    public void showGroupAfterItLeavesEveryCustomFolder() {
        this.database.execSQL("DELETE FROM folders_to_chats WHERE conversation_id = 4");
        Assert.assertTrue(readChats(WHERE).contains(4L));
    }

    @Test
    public void preserveGroupingAndOrderingAroundNestedSubquery() {
        String where = "_id IN (SELECT _id FROM conversations GROUP BY _id) AND deleted = 0"
                + " GROUP BY _id ORDER BY _id DESC";
        Assert.assertEquals(Arrays.asList(8L, 7L, 5L, 3L, 2L), readChats(where));
    }

    @Test
    public void keepUnreadTabUnfiltered() {
        FolderedGroups.selectFolder(UNREAD_TAB);
        Assert.assertSame(WHERE, FolderedGroups.filterSelection(MAIN_LIST_QUERY, WHERE));
    }

    @Test
    public void keepCustomFolderTabUnfiltered() {
        FolderedGroups.selectFolder(CUSTOM_TAB);
        Assert.assertSame(WHERE, FolderedGroups.filterSelection(MAIN_LIST_QUERY, WHERE));
    }

    @Test
    public void filterAgainAfterReturningToAllTab() {
        FolderedGroups.selectFolder(CUSTOM_TAB);
        FolderedGroups.selectFolder(ALL_TAB);
        Assert.assertNotEquals(WHERE, FolderedGroups.filterSelection(MAIN_LIST_QUERY, WHERE));
    }

    @Test
    public void keepSelectedTabWhenFolderIsMissing() {
        FolderedGroups.selectFolder(CUSTOM_TAB);
        FolderedGroups.selectFolder(null);
        Assert.assertSame(WHERE, FolderedGroups.filterSelection(MAIN_LIST_QUERY, WHERE));
    }

    @Test
    public void keepFolderMembershipQueryUnfiltered() {
        String folderQuery = "[conversations].[_id] in (select conversation_id from folders_to_chats"
                + " where folder_id = 'work')";
        Assert.assertSame(folderQuery, FolderedGroups.filterSelection(MAIN_LIST_QUERY, folderQuery));
    }

    @Test
    public void keepFolderedGroupsInOtherChatLists() {
        Assert.assertSame(WHERE, FolderedGroups.filterSelection(new Object(), WHERE));
    }

    @Test
    public void leaveQueryUnchangedWhenSwitchIsOff() {
        PatchSettings.setEnabled(PatchSetting.HIDE_FOLDERED_GROUPS.id, false);
        Assert.assertSame(WHERE, FolderedGroups.filterSelection(MAIN_LIST_QUERY, WHERE));
        Assert.assertEquals(Arrays.asList(1L, 2L, 3L, 4L, 5L, 7L, 8L), readChats(WHERE));
    }

    @Test
    public void startWithSwitchOff() {
        PatchSettings.resetToDefaults();
        Assert.assertFalse(PatchSettings.hideFolderedGroups());
        Assert.assertSame(WHERE, FolderedGroups.filterSelection(MAIN_LIST_QUERY, WHERE));
    }

    @Test
    public void keepNullSelection() {
        Assert.assertNull(FolderedGroups.filterSelection(MAIN_LIST_QUERY, null));
    }

    private List<Long> readChats(String selection) {
        String query = "SELECT _id FROM conversations WHERE "
                + FolderedGroups.filterSelection(MAIN_LIST_QUERY, selection);
        List<Long> ids = new ArrayList<>();
        try (Cursor chats = this.database.rawQuery(query, null)) {
            while (chats.moveToNext()) {
                ids.add(chats.getLong(0));
            }
        }
        return ids;
    }

    @Implements(FolderedGroups.class)
    @SuppressWarnings("unused")
    public static final class HostFolderAccess {

        @Implementation
        public static int folderType(Object folder) {
            return (Integer) folder;
        }

        @Implementation
        public static boolean hasMainListQueryType(Object query) {
            return query == MAIN_LIST_QUERY;
        }

    }

    @Implements(AppliedPatches.class)
    @SuppressWarnings("unused")
    public static final class AppliedFolderedGroups {

        @Implementation
        protected static String metadata(String key, boolean description) {
            return "hideFolderedGroups".equals(key) ? "hideFolderedGroups" : null;
        }

    }

}
