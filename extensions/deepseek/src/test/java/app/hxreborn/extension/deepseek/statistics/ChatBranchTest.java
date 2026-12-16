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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

public final class ChatBranchTest {

    private static Map<Long, ChatMessage> messages(long[][] idAndParent) {
        Map<Long, ChatMessage> messages = new LinkedHashMap<>();
        for (long[] pair : idAndParent) {
            messages.put(pair[0], new ChatMessage(pair[0], pair[1], "USER", "[]"));
        }
        return messages;
    }

    private static List<Long> ids(List<ChatMessage> branch) {
        List<Long> ids = new ArrayList<>();
        for (ChatMessage message : branch) {
            ids.add(message.id);
        }
        return ids;
    }

    @Test
    public void walkFromTheCurrentMessageToTheRoot() {
        Map<Long, ChatMessage> messages = messages(
                new long[][] { { 1, ChatMessage.NO_ID }, { 2, 1 }, { 3, 2 }, { 4, 2 } });

        Assert.assertEquals(java.util.Arrays.asList(3L, 2L, 1L), ids(ChatBranch.walk(messages, 3)));
    }

    @Test
    public void leaveRegeneratedSiblingsOut() {
        Map<Long, ChatMessage> messages = messages(new long[][] { { 1, ChatMessage.NO_ID }, { 2, 1 }, { 3, 1 } });

        Assert.assertEquals(java.util.Arrays.asList(2L, 1L), ids(ChatBranch.walk(messages, 2)));
    }

    @Test
    public void fallBackToTheLargestIdWhenCurrentIsMissing() {
        Map<Long, ChatMessage> messages = messages(new long[][] { { 1, ChatMessage.NO_ID }, { 2, 1 }, { 5, 2 } });

        Assert.assertEquals(java.util.Arrays.asList(5L, 2L, 1L), ids(ChatBranch.walk(messages, ChatMessage.NO_ID)));
    }

    @Test
    public void fallBackToTheLargestIdWhenCurrentIsUnknown() {
        Map<Long, ChatMessage> messages = messages(new long[][] { { 1, ChatMessage.NO_ID }, { 2, 1 } });

        Assert.assertEquals(java.util.Arrays.asList(2L, 1L), ids(ChatBranch.walk(messages, 99)));
    }

    @Test
    public void stopAtAParentCycle() {
        Map<Long, ChatMessage> messages = messages(new long[][] { { 1, 2 }, { 2, 1 } });

        Assert.assertEquals(java.util.Arrays.asList(2L, 1L), ids(ChatBranch.walk(messages, 2)));
    }

    @Test
    public void stopAtAParentThatIsNotStored() {
        Map<Long, ChatMessage> messages = messages(new long[][] { { 7, 3 } });

        Assert.assertEquals(java.util.Arrays.asList(7L), ids(ChatBranch.walk(messages, 7)));
    }

    @Test
    public void walkNothingWhenThereAreNoMessages() {
        Assert.assertTrue(ChatBranch.walk(new LinkedHashMap<Long, ChatMessage>(), 1).isEmpty());
    }

}
