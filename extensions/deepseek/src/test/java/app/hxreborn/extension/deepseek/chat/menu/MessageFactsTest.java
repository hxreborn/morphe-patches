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
package app.hxreborn.extension.deepseek.chat.menu;

import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import org.junit.Assert;
import org.junit.Test;

public final class MessageFactsTest {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private static final double SENT_AT = 1_765_000_000.75;

    private static final DetailLabels ENGLISH = (name, english) -> english;

    @Test
    public void listEveryFactInOrder() {
        List<DetailLine> lines = new MessageFacts(12, 11, "ASSISTANT", "FINISHED", SENT_AT, 345, true)
            .lines(ENGLISH, Locale.US, UTC);

        Assert.assertEquals(7, lines.size());
        Assert.assertEquals("Sent", lines.get(0).label);
        Assert.assertEquals("Message ID", lines.get(1).label);
        Assert.assertEquals("Parent ID", lines.get(2).label);
        Assert.assertEquals("Role", lines.get(3).label);
        Assert.assertEquals("Status", lines.get(4).label);
        Assert.assertEquals("Thinking", lines.get(5).label);
        Assert.assertEquals("Tokens", lines.get(6).label);
    }

    @Test
    public void formatTheSentTimeFromSecondsInTheGivenZone() {
        List<DetailLine> lines = new MessageFacts(1, null, "USER", "FINISHED", SENT_AT, 0, false)
            .lines(ENGLISH, Locale.US, UTC);

        Assert.assertEquals("Dec 6, 2025, 5:46:40 AM (1765000000 s)", plain(lines.get(0).value));
    }

    @Test
    public void shiftTheSentTimeIntoAnotherZone() {
        List<DetailLine> lines = new MessageFacts(1, null, "USER", "FINISHED", SENT_AT, 0, false)
            .lines(ENGLISH, Locale.US, TimeZone.getTimeZone("GMT+02:00"));

        Assert.assertTrue(plain(lines.get(0).value).startsWith("Dec 6, 2025, 7:46:40 AM"));
    }

    @Test
    public void showUnknownForAMissingSentTime() {
        List<DetailLine> lines = new MessageFacts(1, null, "USER", "FINISHED", 0, 0, false)
            .lines(ENGLISH, Locale.US, UTC);

        Assert.assertEquals("Unknown", lines.get(0).value);
    }

    @Test
    public void showPendingForALocalMessageId() {
        List<DetailLine> lines = new MessageFacts(-3, null, "USER", "WIP", SENT_AT, 0, false)
            .lines(ENGLISH, Locale.US, UTC);

        Assert.assertEquals("Pending", lines.get(1).value);
    }

    @Test
    public void showTheServerMessageId() {
        List<DetailLine> lines = new MessageFacts(0, null, "USER", "FINISHED", SENT_AT, 0, false)
            .lines(ENGLISH, Locale.US, UTC);

        Assert.assertEquals("0", lines.get(1).value);
    }

    @Test
    public void showNoneForAMissingParent() {
        List<DetailLine> lines = new MessageFacts(1, null, "USER", "FINISHED", SENT_AT, 0, false)
            .lines(ENGLISH, Locale.US, UTC);

        Assert.assertEquals("None", lines.get(2).value);
    }

    @Test
    public void showTheParentId() {
        List<DetailLine> lines = new MessageFacts(2, 1, "ASSISTANT", "FINISHED", SENT_AT, 0, false)
            .lines(ENGLISH, Locale.US, UTC);

        Assert.assertEquals("1", lines.get(2).value);
    }

    @Test
    public void keepRoleAndStatusVerbatim() {
        List<DetailLine> lines = new MessageFacts(2, 1, "ASSISTANT", "CONTENT_FILTER", SENT_AT, 0, false)
            .lines(ENGLISH, Locale.US, UTC);

        Assert.assertEquals("ASSISTANT", lines.get(3).value);
        Assert.assertEquals("CONTENT_FILTER", lines.get(4).value);
    }

    @Test
    public void showUnknownForAMissingRoleAndStatus() {
        List<DetailLine> lines = new MessageFacts(2, 1, null, "", SENT_AT, 0, false).lines(ENGLISH, Locale.US, UTC);

        Assert.assertEquals("Unknown", lines.get(3).value);
        Assert.assertEquals("Unknown", lines.get(4).value);
    }

    @Test
    public void showTheThinkingFlagAsYesOrNo() {
        List<DetailLine> thinking = new MessageFacts(2, 1, "ASSISTANT", "FINISHED", SENT_AT, 0, true)
            .lines(ENGLISH, Locale.US, UTC);
        List<DetailLine> instant = new MessageFacts(2, 1, "ASSISTANT", "FINISHED", SENT_AT, 0, false)
            .lines(ENGLISH, Locale.US, UTC);

        Assert.assertEquals("Yes", thinking.get(5).value);
        Assert.assertEquals("No", instant.get(5).value);
    }

    @Test
    public void takeLabelsFromTheLabelSource() {
        List<DetailLine> lines = new MessageFacts(2, 1, "ASSISTANT", "FINISHED", SENT_AT, 9, false)
            .lines((name, english) -> name, Locale.US, UTC);

        Assert.assertEquals("hx_deepseek_details_sent", lines.get(0).label);
        Assert.assertEquals("hx_deepseek_details_tokens", lines.get(6).label);
    }

    @Test
    public void joinLinesIntoLabelAndValuePairs() {
        List<DetailLine> lines = new MessageFacts(2, 1, "USER", "FINISHED", SENT_AT, 9, false)
            .lines(ENGLISH, Locale.US, UTC);

        Assert.assertEquals(
                "Sent: Dec 6, 2025, 5:46:40 AM (1765000000 s)\nMessage ID: 2\nParent ID: 1\nRole: USER\n"
                        + "Status: FINISHED\nThinking: No\nTokens: 9",
                plain(DetailLine.join(lines)));
    }

    private static String plain(String text) {
        return text.replace('\u202f', ' ');
    }

}
