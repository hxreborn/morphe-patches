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
package app.hxreborn.extension.deepseek.chat.exportmarkdown;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.TimeZone;

import org.junit.Assert;
import org.junit.Test;

public final class ChatMarkdownTest {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private static final long EXPORTED_AT = 1797264000000L;

    private static final String STAMP = "2026-12-14 16:00";

    private static ExportedMessage user(String text) {
        return new ExportedMessage(true, MessageState.COMPLETE, text);
    }

    private static ExportedMessage reply(String text) {
        return new ExportedMessage(false, MessageState.COMPLETE, text);
    }

    private static ExportedMessage reply(MessageState state, String text) {
        return new ExportedMessage(false, state, text);
    }

    @Test
    public void formatEveryMessageInOrderUnderItsRole() {
        List<ExportedMessage> messages = Arrays.asList(user("Hello"), reply("Hi there"), user("Thanks"));

        Assert.assertEquals("# Hello\n\nExported " + STAMP + "\n\n## You\n\nHello\n\n## DeepSeek\n\nHi there\n"
                + "\n## You\n\nThanks\n", ChatMarkdown.format(messages, STAMP));
    }

    @Test
    public void keepFencedCodeAndTablesUnchanged() {
        String code = "```java\nint a = 1;\n```\n\n| a | b |\n|---|---|\n| 1 | 2 |";

        String markdown = ChatMarkdown.format(Arrays.asList(user("Show"), reply(code)), STAMP);

        Assert.assertTrue(markdown.contains("## DeepSeek\n\n" + code + "\n"));
    }

    @Test
    public void printAPlaceholderForAFilteredReplyWithoutItsText() {
        List<ExportedMessage> messages = Arrays.asList(user("Question"),
                reply(MessageState.FILTERED, "retracted words"));

        String markdown = ChatMarkdown.format(messages, STAMP);

        Assert.assertTrue(markdown.contains("## DeepSeek\n\n[Removed by the content filter]\n"));
        Assert.assertFalse(markdown.contains("retracted"));
    }

    @Test
    public void markAnUnfinishedReplyAfterItsText() {
        List<ExportedMessage> messages = Arrays.asList(user("Question"), reply(MessageState.UNFINISHED, "Partial"));

        Assert.assertTrue(ChatMarkdown.format(messages, STAMP).endsWith("## DeepSeek\n\nPartial\n\n[unfinished]\n"));
    }

    @Test
    public void skipAMessageWithoutText() {
        List<ExportedMessage> messages = Arrays.asList(user("Question"), reply("  \n"),
                reply(MessageState.UNFINISHED, ""));

        Assert.assertFalse(ChatMarkdown.format(messages, STAMP).contains("DeepSeek"));
    }

    @Test
    public void trimOuterNewlinesButKeepIndentation() {
        String markdown = ChatMarkdown.format(Arrays.asList(user("Q"), reply("\n\n    indented\n\n")), STAMP);

        Assert.assertTrue(markdown.endsWith("## DeepSeek\n\n    indented\n"));
    }

    @Test
    public void useTheFirstLineOfTheFirstUserMessageAsHeading() {
        List<ExportedMessage> messages = Arrays.asList(reply("Welcome"), user("\n  ## Plan a trip  \nsecond line"));

        Assert.assertEquals("Plan a trip", ChatMarkdown.heading(messages));
    }

    @Test
    public void limitTheHeadingToEightyCharacters() {
        String heading = ChatMarkdown.heading(Collections.singletonList(user(repeat("a", 120))));

        Assert.assertEquals(80, heading.length());
    }

    @Test
    public void limitTheHeadingWithoutSplittingASurrogatePair() {
        String emoji = new String(Character.toChars(0x1F600));

        String heading = ChatMarkdown.heading(Collections.singletonList(user(repeat(emoji, 100))));

        Assert.assertEquals(160, heading.length());
        Assert.assertEquals(80, heading.codePointCount(0, heading.length()));
    }

    @Test
    public void fallBackToChatWithoutAUsableUserLine() {
        List<ExportedMessage> messages = new ArrayList<>(Arrays.asList(reply("Hello"),
                new ExportedMessage(true, MessageState.FILTERED, ""), user(" \n ")));

        Assert.assertEquals("Chat", ChatMarkdown.heading(messages));
    }

    @Test
    public void nameTheFileAfterTheHeadingAndTheExportTime() {
        Assert.assertEquals("Plan a trip-20261214-160000.md",
                ChatMarkdown.fileName("Plan a trip", EXPORTED_AT, UTC));
    }

    @Test
    public void replaceCharactersAFileNameCannotHold() {
        Assert.assertEquals("a_b_c_d_e_f_g_h_i_j-20261214-160000.md",
                ChatMarkdown.fileName("a\\b/c:d*e?f\"g<h>i|j", EXPORTED_AT, UTC));
    }

    @Test
    public void limitTheFileHeadingToSixtyCharactersAndTrimItsEdges() {
        String name = ChatMarkdown.fileName(repeat("a", 59) + " . tail", EXPORTED_AT, UTC);

        Assert.assertEquals(repeat("a", 59) + "-20261214-160000.md", name);
    }

    @Test
    public void nameAnUnusableHeadingChat() {
        Assert.assertEquals("Chat-20261214-160000.md", ChatMarkdown.fileName(" .. ", EXPORTED_AT, UTC));
    }

    @Test
    public void stampTheExportInTheGivenZone() {
        Assert.assertEquals(STAMP, ChatMarkdown.stamp(EXPORTED_AT, UTC));
        Assert.assertEquals("2026-12-14 17:00", ChatMarkdown.stamp(EXPORTED_AT, TimeZone.getTimeZone("GMT+1")));
    }

    @Test
    public void copyUpToFiveHundredKilobytes() {
        Assert.assertTrue(ChatMarkdown.fitsClipboard(repeat("a", ChatMarkdown.CLIPBOARD_MAX_BYTES)));
        Assert.assertFalse(ChatMarkdown.fitsClipboard(repeat("a", ChatMarkdown.CLIPBOARD_MAX_BYTES + 1)));
    }

    @Test
    public void countBytesNotCharactersForTheClipboardLimit() {
        Assert.assertFalse(ChatMarkdown.fitsClipboard(repeat("\u00e9", ChatMarkdown.CLIPBOARD_MAX_BYTES / 2 + 1)));
    }

    private static String repeat(String unit, int count) {
        StringBuilder text = new StringBuilder();
        for (int index = 0; index < count; index++) {
            text.append(unit);
        }
        return text.toString();
    }

}
