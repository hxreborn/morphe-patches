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
package app.hxreborn.extension.deepseek.statistics;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class ChatBranch {

    private ChatBranch() {
    }

    static List<ChatMessage> walk(Map<Long, ChatMessage> messages, long currentId) {
        List<ChatMessage> branch = new ArrayList<>();
        Set<Long> visited = new HashSet<>();
        long next = messages.containsKey(currentId) ? currentId : latestId(messages);
        while (messages.containsKey(next) && visited.add(next)) {
            ChatMessage message = messages.get(next);
            branch.add(message);
            next = message.parentId;
        }
        return branch;
    }

    private static long latestId(Map<Long, ChatMessage> messages) {
        long latest = ChatMessage.NO_ID;
        for (Long id : messages.keySet()) {
            latest = Math.max(latest, id);
        }
        return latest;
    }

}
