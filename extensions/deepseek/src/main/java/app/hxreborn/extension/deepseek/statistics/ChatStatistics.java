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
import java.util.Collections;
import java.util.List;

final class ChatStatistics {

    final List<ChatCounts> accounts;

    final List<String> accountIds;

    final int unreadable;

    ChatStatistics(List<ChatCounts> accounts, int unreadable) {
        this(accounts, Collections.nCopies(accounts.size(), ""), unreadable);
    }

    ChatStatistics(List<ChatCounts> accounts, List<String> accountIds, int unreadable) {
        this.accounts = Collections.unmodifiableList(new ArrayList<>(accounts));
        this.accountIds = Collections.unmodifiableList(new ArrayList<>(accountIds));
        this.unreadable = unreadable;
    }

    ChatStatistics combine(ChatStatistics other) {
        List<ChatCounts> combined = new ArrayList<>(this.accounts);
        combined.addAll(other.accounts);
        List<String> ids = new ArrayList<>(this.accountIds);
        ids.addAll(other.accountIds);
        return new ChatStatistics(combined, ids, this.unreadable + other.unreadable);
    }

    ChatCounts total() {
        ChatCounts total = ChatCounts.EMPTY;
        for (ChatCounts account : this.accounts) {
            total = total.add(account);
        }
        return total;
    }

}
