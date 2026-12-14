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
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class StatisticsReportTest {

    private final StatisticsReport report = new StatisticsReport(RuntimeEnvironment.getApplication());

    private static ChatCounts account(long chats) {
        return new ChatCounts(chats, 1, 2, 3, 40, 50, 6, 0);
    }

    @Test
    public void sayNothingIsStoredForNoAccounts() {
        String text = this.report.build(new ChatStatistics(Collections.<ChatCounts>emptyList(), 0));

        Assert.assertTrue(text.startsWith("Nothing stored on this device yet"));
        Assert.assertFalse(text.contains("Chats:"));
    }

    @Test
    public void listTheTotalsForOneAccountWithoutAccountLines() {
        String text = this.report.build(new ChatStatistics(Arrays.asList(account(7)), 0));

        Assert.assertTrue(text.contains("Chats: 7"));
        Assert.assertTrue(text.contains("Chats with messages stored here: 1"));
        Assert.assertTrue(text.contains("Your messages: 2"));
        Assert.assertTrue(text.contains("Replies: 3"));
        Assert.assertTrue(text.contains("Characters you wrote: 40"));
        Assert.assertTrue(text.contains("Characters in replies: 50"));
        Assert.assertTrue(text.contains("Characters in reasoning: 6"));
        Assert.assertFalse(text.contains("Account"));
        Assert.assertFalse(text.contains("Oldest chat"));
    }

    @Test
    public void addOneLinePerAccountWhenThereAreSeveral() {
        String text = this.report.build(new ChatStatistics(Arrays.asList(account(7), account(2)), 0));

        Assert.assertTrue(text.contains("Chats: 9"));
        Assert.assertTrue(text.contains("Account 1: 7 chats, 5 messages, 96 characters"));
        Assert.assertTrue(text.contains("Account 2: 2 chats, 5 messages, 96 characters"));
    }

    @Test
    public void showTheOldestChatDateWhenKnown() {
        long oldestSeconds = 1797000000L;
        ChatCounts dated = new ChatCounts(1, 0, 0, 0, 0, 0, 0, oldestSeconds);
        String date = DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(oldestSeconds * 1000L));

        String text = this.report.build(new ChatStatistics(Arrays.asList(dated), 0));

        Assert.assertTrue(text.contains("Oldest chat: " + date + "\n"));
    }

    @Test
    public void warnWhenSomethingCouldNotBeRead() {
        String text = this.report.build(new ChatStatistics(Arrays.asList(account(1)), 2));

        Assert.assertTrue(text.contains("Couldn't read the chat database. Try again"));
        Assert.assertTrue(text.contains("Chats: 1"));
    }

    @Test
    public void doNotClaimNothingIsStoredWhenNothingCouldBeRead() {
        String text = this.report.build(new ChatStatistics(Collections.<ChatCounts>emptyList(), 1));

        Assert.assertFalse(text.contains("Nothing stored"));
        Assert.assertTrue(text.contains("Couldn't read the chat database. Try again"));
    }

    @Test
    public void alwaysStateThatNothingIsUploaded() {
        String text = this.report.build(new ChatStatistics(Collections.<ChatCounts>emptyList(), 0));

        Assert.assertTrue(text.endsWith("Counted on this device. Nothing is uploaded"));
    }

    @Test
    public void showAProgressLineWhileReading() {
        Assert.assertEquals("Counting chats...", this.report.progress());
    }

    @Test
    public void nameTheSignedInAccountByItsEmail() {
        AccountNames names = AccountNames.parse("{\"id\":\"b\",\"email\":\"me@example.com\",\"mobile_number\":\"\"}");
        ChatStatistics statistics = new ChatStatistics(Arrays.asList(account(7), account(2)),
                Arrays.asList("a", "b"), 0);

        String text = this.report.build(statistics, names);

        Assert.assertTrue(text.contains("Account 1: 7 chats, 5 messages, 96 characters"));
        Assert.assertTrue(text.contains("me@example.com: 2 chats, 5 messages, 96 characters"));
    }

    @Test
    public void maskTheMiddleOfAMobileNumber() {
        AccountNames names = AccountNames.parse("{\"id\":\"a\",\"mobile_number\":\"13812345678\"}");

        Assert.assertEquals("138****5678", names.labelFor("a"));
        Assert.assertNull(names.labelFor("b"));
    }

    @Test
    public void keepAccountNumbersWhenNoNameIsKnown() {
        Assert.assertNull(AccountNames.parse("{\"id\":\"a\",\"mobile_number\":\"123\"}").labelFor("a"));
        Assert.assertNull(AccountNames.parse("not json").labelFor("a"));
        Assert.assertNull(AccountNames.parse(null).labelFor("a"));
        Assert.assertNull(AccountNames.none().labelFor(""));
    }

    @Test
    public void sayWhenNoMessagesOfAnAccountWereCounted() {
        ChatCounts uncounted = new ChatCounts(61, 0, 0, 0, 0, 0, 0, 0);
        String text = this.report.build(new ChatStatistics(Arrays.asList(account(7), uncounted), 0));

        Assert.assertTrue(text.contains("Account 2: 61 chats, no messages counted on this device"));
    }

}
