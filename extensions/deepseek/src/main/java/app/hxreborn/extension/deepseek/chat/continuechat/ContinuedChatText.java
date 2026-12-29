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
package app.hxreborn.extension.deepseek.chat.continuechat;

import java.util.List;
import java.util.TimeZone;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.chat.TokenEstimate;
import app.hxreborn.extension.deepseek.chat.exportmarkdown.ChatMarkdown;
import app.hxreborn.extension.deepseek.chat.exportmarkdown.ExportedMessage;

final class ContinuedChatText {

    private static final int MAX_TOKENS = 26000;

    private static final int MESSAGE_RESERVE_TOKENS = 2000;

    private static final int MAX_TOKENS_WITH_INSTRUCTIONS = TokenEstimate.FIRST_MESSAGE_MAX_TOKENS
            - MESSAGE_RESERVE_TOKENS;

    private static final int FILE_HEADING_MAX_CHARACTERS = 40;

    private static final String FILE_EXTENSION = ".txt";

    private ContinuedChatText() {
    }

    static String fileName(List<ExportedMessage> messages, long timeMillis, TimeZone zone) {
        String heading = ChatMarkdown.limit(ChatMarkdown.heading(messages), FILE_HEADING_MAX_CHARACTERS);
        return ChatMarkdown.fileName(heading, timeMillis, zone, FILE_EXTENSION);
    }

    static String format(List<ExportedMessage> messages, long timeMillis, TimeZone zone) {
        return format(messages, maxTokens(PatchSettings.customInstructions()), ChatMarkdown.stamp(timeMillis, zone));
    }

    static int maxTokens(String instructions) {
        return Math.min(MAX_TOKENS, MAX_TOKENS_WITH_INSTRUCTIONS - TokenEstimate.tokens(instructions));
    }

    static String format(List<ExportedMessage> messages, int maxTokens, String stamp) {
        NewestMessages newest = NewestMessages.fitting(messages, maxTokens);
        String chat = ChatMarkdown.format(ChatMarkdown.heading(messages), newest.messages, stamp);
        return newest.complete() ? chat : leftOutNote(newest) + "\n\n" + chat;
    }

    private static String leftOutNote(NewestMessages newest) {
        String note = "Older messages of this chat are left out because it is too long for one file. Messages kept: "
                + newest.messages.size() + " of " + newest.total + ", the newest ones.";
        return newest.shortened ? note + " The start of the first one below is left out too." : note;
    }

}
