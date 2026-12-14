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
package app.hxreborn.extension.deepseek.keywordrain;

import java.util.Arrays;

import org.junit.Assert;
import org.junit.Test;

public final class RainRulesTest {

    private static final String CHICKEN = "🍗";

    private static final String PIZZA = "🍕";

    @Test
    public void rejectInvalidLinesAndRulesPastTheLimit() {
        StringBuilder text = new StringBuilder("bad line\n\n");
        for (int index = 0; index <= RainRules.MAX_RULES; index++) {
            text.append('w').append(index).append('=').append(CHICKEN).append('\n');
        }

        Assert.assertEquals(Arrays.asList(1, 13), RainRules.rejectedLines(text.toString()));
    }

    @Test
    public void acceptValidRules() {
        Assert.assertTrue(RainRules.rejectedLines("kfc=" + CHICKEN + "\npizza=" + PIZZA).isEmpty());
    }

    @Test
    public void matchIgnoringCase() {
        RainRules rules = RainRules.parse("kfc=" + CHICKEN);

        Assert.assertEquals(CHICKEN, rules.emojiFor("Order some KFC tonight"));
    }

    @Test
    public void matchNothingWhenNoWordIsContained() {
        RainRules rules = RainRules.parse("kfc=" + CHICKEN);

        Assert.assertNull(rules.emojiFor("hello"));
    }

    @Test
    public void firstRuleWinsWhenSeveralMatch() {
        RainRules rules = RainRules.parse("kfc=" + CHICKEN + "\npizza=" + PIZZA);

        Assert.assertEquals(CHICKEN, rules.emojiFor("pizza or kfc"));
    }

    @Test
    public void matchNothingForNullOrBlankPrompt() {
        RainRules rules = RainRules.parse("kfc=" + CHICKEN);

        Assert.assertNull(rules.emojiFor(null));
        Assert.assertNull(rules.emojiFor("  \n"));
    }

    @Test
    public void skipBlankAndMalformedLines() {
        RainRules rules = RainRules.parse("\nno separator\n=" + CHICKEN + "\nkfc=\n  pizza = " + PIZZA + " \n");

        Assert.assertEquals("pizza=" + PIZZA, rules.toText());
    }

    @Test
    public void parseNullTextAsEmpty() {
        Assert.assertTrue(RainRules.parse(null).isEmpty());
    }

    @Test
    public void keepTheTextAfterTheFirstSeparatorAsTheEmoji() {
        RainRules rules = RainRules.parse("a=b=c");

        Assert.assertEquals("a=b=c", rules.toText());
        Assert.assertEquals("b=c", rules.emojiFor("a"));
    }

    @Test
    public void dropAWordLongerThanTheLimit() {
        String word = new String(new char[RainRules.MAX_WORD + 1]).replace('\0', 'a');

        Assert.assertTrue(RainRules.parse(word + "=" + CHICKEN).isEmpty());
    }

    @Test
    public void keepAWordAtTheLimit() {
        String word = new String(new char[RainRules.MAX_WORD]).replace('\0', 'a');

        Assert.assertFalse(RainRules.parse(word + "=" + CHICKEN).isEmpty());
    }

    @Test
    public void dropAnEmojiLongerThanTheLimit() {
        String emoji = new String(new char[RainRules.MAX_EMOJI + 1]).replace('\0', 'x');

        Assert.assertTrue(RainRules.parse("kfc=" + emoji).isEmpty());
    }

    @Test
    public void keepAZeroWidthJoinerSequenceWithinTheLimit() {
        String family = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67\u200D\uD83D\uDC66";

        Assert.assertEquals(family, RainRules.parse("family=" + family).emojiFor("my family"));
    }

    @Test
    public void keepOnlyTheFirstRulesUpToTheLimit() {
        StringBuilder typed = new StringBuilder();
        for (int index = 0; index < RainRules.MAX_RULES + 3; index++) {
            typed.append("w").append(index).append('=').append(CHICKEN).append('\n');
        }

        String[] kept = RainRules.parse(typed.toString()).toText().split("\n");

        Assert.assertEquals(RainRules.MAX_RULES, kept.length);
        Assert.assertEquals("w0=" + CHICKEN, kept[0]);
    }

    @Test
    public void summarizeRulesOnOneLine() {
        RainRules rules = RainRules.parse("kfc=" + CHICKEN + "\npizza=" + PIZZA);

        Assert.assertEquals("kfc " + CHICKEN + ", pizza " + PIZZA, rules.summary());
    }

    @Test
    public void acceptWindowsLineBreaks() {
        RainRules rules = RainRules.parse("kfc=" + CHICKEN + "\r\npizza=" + PIZZA);

        Assert.assertEquals(PIZZA, rules.emojiFor("pizza"));
    }

}
