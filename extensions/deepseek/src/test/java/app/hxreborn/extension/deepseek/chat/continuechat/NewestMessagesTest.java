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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.chat.exportmarkdown.ExportedMessage;
import app.hxreborn.extension.deepseek.chat.exportmarkdown.MessageState;

public final class NewestMessagesTest {

    private static final int TOKENS_FOR_TWO_MESSAGES = 70;

    private static final int TOKENS_FOR_TEN_DIGITS = 11;

    private static final int TOKENS_FOR_SEVEN_SURROGATES = 12;

    private static ExportedMessage message(boolean fromUser, String text) {
        return new ExportedMessage(fromUser, MessageState.COMPLETE, text);
    }

    private static String repeat(String text, int count) {
        return String.join("", Collections.nCopies(count, text));
    }

    @Test
    public void keepEveryMessageThatFits() {
        List<ExportedMessage> messages = Arrays.asList(message(true, "Question"), message(false, "Answer"));

        NewestMessages newest = NewestMessages.fitting(messages, TOKENS_FOR_TWO_MESSAGES);

        Assert.assertTrue(newest.complete());
        Assert.assertEquals(messages, newest.messages);
    }

    @Test
    public void dropTheOldestMessagesFirst() {
        ExportedMessage oldest = message(true, repeat("a", 100));
        ExportedMessage middle = message(false, repeat("b", 100));
        ExportedMessage newestMessage = message(true, repeat("c", 90));

        NewestMessages newest = NewestMessages.fitting(Arrays.asList(oldest, middle, newestMessage),
                TOKENS_FOR_TWO_MESSAGES);

        Assert.assertEquals(Arrays.asList(middle, newestMessage), newest.messages);
        Assert.assertEquals(3, newest.total);
        Assert.assertFalse(newest.complete());
        Assert.assertFalse(newest.shortened);
    }

    @Test
    public void countChineseCharactersAsMoreTokensThanLetters() {
        ExportedMessage oldest = message(true, repeat("\u4f60", 50));
        ExportedMessage newestMessage = message(false, repeat("\u597d", 90));

        NewestMessages newest = NewestMessages.fitting(Arrays.asList(oldest, newestMessage), TOKENS_FOR_TWO_MESSAGES);

        Assert.assertEquals(Collections.singletonList(newestMessage), newest.messages);
    }

    @Test
    public void keepTheEndOfANewestMessageThatIsTooLong() {
        ExportedMessage tooLong = message(false, repeat("a", 100) + "0123456789");

        NewestMessages newest = NewestMessages.fitting(Collections.singletonList(tooLong), TOKENS_FOR_TEN_DIGITS);

        Assert.assertTrue(newest.shortened);
        Assert.assertFalse(newest.complete());
        Assert.assertEquals("0123456789", newest.messages.get(0).text);
    }

    @Test
    public void neverStartWithHalfAnEmoji() {
        ExportedMessage emoji = message(false, repeat("\ud83d\ude00", 100));

        String kept = NewestMessages.fitting(Collections.singletonList(emoji), TOKENS_FOR_SEVEN_SURROGATES).messages
            .get(0).text;

        Assert.assertTrue(Character.isHighSurrogate(kept.charAt(0)));
    }

    @Test
    public void leaveMessagesWithoutTextOutOfTheCount() {
        NewestMessages newest = NewestMessages.fitting(Arrays.asList(message(true, ""), message(false, "Answer")),
                TOKENS_FOR_TWO_MESSAGES);

        Assert.assertEquals(1, newest.total);
        Assert.assertTrue(newest.complete());
    }

}
