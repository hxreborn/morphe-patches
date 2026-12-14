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

import java.text.DateFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import android.content.Context;
import android.text.TextUtils;

import app.hxreborn.extension.shared.patchesmenu.MenuStrings;

final class StatisticsReport {

    private static final long MILLIS_PER_SECOND = 1000;

    private final Context context;

    private final NumberFormat numbers = NumberFormat.getIntegerInstance();

    StatisticsReport(Context context) {
        this.context = context;
    }

    String progress() {
        return text("hx_deepseek_statistics_reading", "Counting chats...");
    }

    String build(ChatStatistics statistics) {
        return build(statistics, AccountNames.none());
    }

    String build(ChatStatistics statistics, AccountNames names) {
        ChatCounts total = statistics.total();
        List<String> lines = new ArrayList<>();
        if (total.chats != 0 || total.chatsWithMessages != 0) {
            addTotals(lines, total);
            addAccounts(lines, statistics, names);
        } else if (statistics.unreadable == 0) {
            lines.add(text("hx_deepseek_statistics_empty", "Nothing stored on this device yet"));
        }
        if (statistics.unreadable > 0) {
            lines.add(text("hx_deepseek_statistics_unreadable", "Couldn't read the chat database. Try again"));
        }
        lines.add(text("hx_deepseek_statistics_local_only", "Counted on this device. Nothing is uploaded"));
        return TextUtils.join("\n", lines);
    }

    private void addTotals(List<String> lines, ChatCounts total) {
        lines.add(text("hx_deepseek_statistics_chats", "Chats: %1$s", number(total.chats)));
        lines.add(text("hx_deepseek_statistics_stored_chats", "Chats with messages stored here: %1$s",
                number(total.chatsWithMessages)));
        lines.add(text("hx_deepseek_statistics_your_messages", "Your messages: %1$s", number(total.yourMessages)));
        lines.add(text("hx_deepseek_statistics_replies", "Replies: %1$s", number(total.replies)));
        lines.add(text("hx_deepseek_statistics_your_characters", "Characters you wrote: %1$s",
                number(total.yourCharacters)));
        lines.add(text("hx_deepseek_statistics_reply_characters", "Characters in replies: %1$s",
                number(total.replyCharacters)));
        lines.add(text("hx_deepseek_statistics_reasoning_characters", "Characters in reasoning: %1$s",
                number(total.reasoningCharacters)));
        if (total.oldestChatSeconds > 0) {
            String date = DateFormat.getDateInstance(DateFormat.MEDIUM)
                .format(new Date(total.oldestChatSeconds * MILLIS_PER_SECOND));
            lines.add(text("hx_deepseek_statistics_oldest", "Oldest chat: %1$s", date));
        }
    }

    private void addAccounts(List<String> lines, ChatStatistics statistics, AccountNames names) {
        List<ChatCounts> accounts = statistics.accounts;
        if (accounts.size() < 2) {
            return;
        }
        lines.add("");
        for (int index = 0; index < accounts.size(); index++) {
            ChatCounts account = accounts.get(index);
            String label = names.labelFor(statistics.accountIds.get(index));
            if (label == null) {
                label = text("hx_deepseek_statistics_account_number", "Account %1$d", index + 1);
            }
            if (account.chatsWithMessages == 0) {
                lines.add(text("hx_deepseek_statistics_account_uncounted",
                        "%1$s: %2$s chats, no messages counted on this device", label, number(account.chats)));
            } else {
                lines.add(text("hx_deepseek_statistics_account", "%1$s: %2$s chats, %3$s messages, %4$s characters",
                        label, number(account.chats), number(account.messages()), number(account.characters())));
            }
        }
    }

    private String number(long value) {
        return this.numbers.format(value);
    }

    private String text(String name, String english, Object... arguments) {
        return MenuStrings.text(this.context, name, english, arguments);
    }

}
