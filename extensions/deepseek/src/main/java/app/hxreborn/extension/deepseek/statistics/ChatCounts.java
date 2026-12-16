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

final class ChatCounts {

    static final ChatCounts EMPTY = new ChatCounts(0, 0, 0, 0, 0, 0, 0, 0);

    static final long UNKNOWN_SECONDS = -1;

    final long chats;

    final long chatsWithMessages;

    final long yourMessages;

    final long replies;

    final long yourCharacters;

    final long replyCharacters;

    final long reasoningCharacters;

    final long oldestChatSeconds;

    ChatCounts(long chats, long chatsWithMessages, long yourMessages, long replies, long yourCharacters,
            long replyCharacters, long reasoningCharacters, long oldestChatSeconds) {
        this.chats = chats;
        this.chatsWithMessages = chatsWithMessages;
        this.yourMessages = yourMessages;
        this.replies = replies;
        this.yourCharacters = yourCharacters;
        this.replyCharacters = replyCharacters;
        this.reasoningCharacters = reasoningCharacters;
        this.oldestChatSeconds = oldestChatSeconds;
    }

    static ChatCounts ofChat(long insertedAtSeconds) {
        return new ChatCounts(1, 0, 0, 0, 0, 0, 0, (insertedAtSeconds > 0) ? insertedAtSeconds : UNKNOWN_SECONDS);
    }

    static ChatCounts ofStoredChat() {
        return new ChatCounts(0, 1, 0, 0, 0, 0, 0, 0);
    }

    static ChatCounts ofMessage(boolean fromUser, FragmentCharacters characters) {
        if (fromUser) {
            return new ChatCounts(0, 0, 1, 0, characters.text, 0, 0, 0);
        }
        return new ChatCounts(0, 0, 0, 1, 0, characters.text, characters.reasoning, 0);
    }

    long messages() {
        return this.yourMessages + this.replies;
    }

    long characters() {
        return this.yourCharacters + this.replyCharacters + this.reasoningCharacters;
    }

    ChatCounts add(ChatCounts other) {
        return new ChatCounts(this.chats + other.chats, this.chatsWithMessages + other.chatsWithMessages,
                this.yourMessages + other.yourMessages, this.replies + other.replies,
                this.yourCharacters + other.yourCharacters, this.replyCharacters + other.replyCharacters,
                this.reasoningCharacters + other.reasoningCharacters,
                earlier(this.oldestChatSeconds, other.oldestChatSeconds));
    }

    private static long earlier(long first, long second) {
        if (first == 0) {
            return second;
        }
        if (second == 0) {
            return first;
        }
        if (first == UNKNOWN_SECONDS || second == UNKNOWN_SECONDS) {
            return UNKNOWN_SECONDS;
        }
        return Math.min(first, second);
    }

}
