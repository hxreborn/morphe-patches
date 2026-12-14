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

import org.junit.Assert;
import org.junit.Test;

public final class ChatCountsTest {

    @Test
    public void addEveryField() {
        ChatCounts first = new ChatCounts(1, 2, 3, 4, 5, 6, 7, 100);
        ChatCounts second = new ChatCounts(10, 20, 30, 40, 50, 60, 70, 50);

        ChatCounts sum = first.add(second);

        Assert.assertEquals(11, sum.chats);
        Assert.assertEquals(22, sum.chatsWithMessages);
        Assert.assertEquals(33, sum.yourMessages);
        Assert.assertEquals(44, sum.replies);
        Assert.assertEquals(55, sum.yourCharacters);
        Assert.assertEquals(66, sum.replyCharacters);
        Assert.assertEquals(77, sum.reasoningCharacters);
        Assert.assertEquals(50, sum.oldestChatSeconds);
    }

    @Test
    public void keepTheKnownOldestChatWhenOtherIsEmpty() {
        ChatCounts sum = ChatCounts.EMPTY.add(ChatCounts.ofChat(42)).add(ChatCounts.EMPTY);

        Assert.assertEquals(42, sum.oldestChatSeconds);
    }

    @Test
    public void undatedChatMakesOldestChatUnknown() {
        ChatCounts sum = ChatCounts.ofChat(0).add(ChatCounts.ofChat(42)).add(ChatCounts.EMPTY);

        Assert.assertEquals(ChatCounts.UNKNOWN_SECONDS, sum.oldestChatSeconds);
    }

    @Test
    public void emptyStaysEmpty() {
        ChatCounts sum = ChatCounts.EMPTY.add(ChatCounts.EMPTY);

        Assert.assertEquals(0, sum.chats);
        Assert.assertEquals(0, sum.messages());
        Assert.assertEquals(0, sum.characters());
        Assert.assertEquals(0, sum.oldestChatSeconds);
    }

    @Test
    public void treatANegativeInsertTimeAsUnknown() {
        Assert.assertEquals(ChatCounts.UNKNOWN_SECONDS, ChatCounts.ofChat(-5).oldestChatSeconds);
    }

    @Test
    public void countYourMessageSeparatelyFromReplies() {
        ChatCounts yours = ChatCounts.ofMessage(true, new FragmentCharacters(4, 0));
        ChatCounts reply = ChatCounts.ofMessage(false, new FragmentCharacters(6, 2));
        ChatCounts sum = yours.add(reply);

        Assert.assertEquals(1, sum.yourMessages);
        Assert.assertEquals(1, sum.replies);
        Assert.assertEquals(2, sum.messages());
        Assert.assertEquals(4, sum.yourCharacters);
        Assert.assertEquals(6, sum.replyCharacters);
        Assert.assertEquals(2, sum.reasoningCharacters);
        Assert.assertEquals(12, sum.characters());
    }

}
