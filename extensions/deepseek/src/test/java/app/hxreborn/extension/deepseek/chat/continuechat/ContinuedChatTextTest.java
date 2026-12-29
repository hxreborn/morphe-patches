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

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TimeZone;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.chat.exportmarkdown.ExportedMessage;
import app.hxreborn.extension.deepseek.chat.exportmarkdown.MessageState;

public final class ContinuedChatTextTest {

    private static final String STAMP = "2026-12-14 16:00";

    private static final long CONTINUED_AT = 1797264000000L;

    private static final int FILE_NAME_MAX_BYTES = 255;

    private static ExportedMessage user(String text) {
        return new ExportedMessage(true, MessageState.COMPLETE, text);
    }

    private static ExportedMessage reply(String text) {
        return new ExportedMessage(false, MessageState.COMPLETE, text);
    }

    @Test
    public void startWithTheHeadingWhenTheWholeChatFits() {
        String text = ContinuedChatText.format(Arrays.asList(user("Hello"), reply("Hi")), 100, STAMP);

        Assert.assertEquals("# Hello\n\nExported " + STAMP + "\n\n## You\n\nHello\n\n## DeepSeek\n\nHi\n", text);
    }

    @Test
    public void useTheWholeFileWithShortInstructions() {
        Assert.assertEquals(26_000, ContinuedChatText.maxTokens(""));
        Assert.assertEquals(26_000, ContinuedChatText.maxTokens("Answer in three bullet points."));
    }

    @Test
    public void leaveRoomForLongInstructions() {
        Assert.assertEquals(8_000, ContinuedChatText.maxTokens("a".repeat(100_000)));
    }

    @Test
    public void sayInTheFirstLineThatOlderMessagesAreLeftOut() {
        List<ExportedMessage> messages = Arrays.asList(user("Hello"), reply("First answer"), user("Second question"));

        String text = ContinuedChatText.format(messages, 20, STAMP);

        Assert.assertEquals("Older messages of this chat are left out because it is too long for one file. "
                + "Messages kept: 2 of 3, the newest ones.", text.substring(0, text.indexOf('\n')));
        Assert.assertTrue(text.contains("\n\n# Hello\n"));
        Assert.assertFalse(text.contains("## You\n\nHello"));
        Assert.assertTrue(text.endsWith("## You\n\nSecond question\n"));
    }

    @Test
    public void sayWhenTheFirstKeptMessageIsCut() {
        String text = ContinuedChatText.format(Collections.singletonList(reply("aaaaaaaaaaaaaaaaaaaa0123456789")), 11,
                STAMP);

        Assert.assertTrue(
                text.substring(0, text.indexOf('\n')).endsWith("The start of the first one below is left out too."));
        Assert.assertTrue(text.endsWith("## DeepSeek\n\n0123456789\n"));
    }

    @Test
    public void nameTheTextFileAfterTheChat() {
        Assert.assertEquals("Plan a trip-20261214-160000.txt", ContinuedChatText
            .fileName(Collections.singletonList(user("Plan a trip")), CONTINUED_AT, TimeZone.getTimeZone("UTC")));
    }

    @Test
    public void keepAnEmojiFileNameWithinTheFileSystemLimit() {
        String emoji = String.join("", Collections.nCopies(80, "\ud83d\ude00"));

        String name = ContinuedChatText.fileName(Collections.singletonList(user(emoji)), CONTINUED_AT,
                TimeZone.getTimeZone("UTC"));

        Assert.assertTrue(name.getBytes(StandardCharsets.UTF_8).length <= FILE_NAME_MAX_BYTES);
    }

}
