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

import app.hxreborn.extension.viber.PatchSettings;

@SuppressWarnings("unused")
public final class FolderedGroups {

    private static final int ALL_FOLDER_TYPE = 0;

    private static final int CUSTOM_FOLDER_TYPE = 100;

    private static final int GROUP_CONVERSATION_TYPE = 1;

    private static final int COMMUNITY_CONVERSATION_TYPE = 5;

    private static final String FOLDER_QUERY_MARKER = "folders_to_chats";

    private static final String NOT_FOLDERED_GROUP = "NOT (conversations.conversation_type IN ("
            + GROUP_CONVERSATION_TYPE + ", " + COMMUNITY_CONVERSATION_TYPE + ")\n"
            + "AND EXISTS (SELECT 1 FROM folders_to_chats m JOIN folders f ON f.id = m.folder_id\n" + "WHERE f.type = "
            + CUSTOM_FOLDER_TYPE + " AND m.conversation_id = conversations._id))\n";

    private static volatile boolean allSelected = true;

    private FolderedGroups() {
    }

    static int folderType(Object folder) {
        return -1;
    }

    static boolean hasMainListQueryType(Object query) {
        return false;
    }

    public static void selectFolder(Object folder) {
        if (folder != null) {
            allSelected = folderType(folder) == ALL_FOLDER_TYPE;
        }
    }

    public static String filterSelection(Object query, String original) {
        if (original == null || !allSelected || original.contains(FOLDER_QUERY_MARKER)
                || !PatchSettings.hideFolderedGroups() || !hasMainListQueryType(query)) {
            return original;
        }
        int suffix = original.lastIndexOf(" GROUP BY ");
        if (suffix < 0) {
            suffix = original.lastIndexOf(" ORDER BY ");
        }
        if (suffix < 0) {
            suffix = original.length();
        }
        return NOT_FOLDERED_GROUP + " AND (" + original.substring(0, suffix) + ")" + original.substring(suffix);
    }

}
