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
package app.hxreborn.extension.deepseek.chat;

import org.junit.Assert;
import org.junit.Test;

public final class TokenEstimateTest {

    private static final double TOLERANCE = 0.15;

    private static void assertNear(int counted, String text) {
        Assert.assertEquals(counted, TokenEstimate.tokens(text), counted * TOLERANCE);
    }

    private static String cut(String sentence) {
        return sentence.repeat(40).substring(0, 3000);
    }

    @Test
    public void countNothingForAnEmptyText() {
        Assert.assertEquals(0, TokenEstimate.tokens(""));
    }

    @Test
    public void countPolishLikeTheServer() {
        assertNear(986,
                cut("Wszyscy ludzie rodz\u0105 si\u0119 wolni i r\u00f3wni pod wzgl\u0119dem swej godno\u015bci i "
                        + "swych praw. S\u0105 oni obdarzeni rozumem i sumieniem i powinni post\u0119powa\u0107 wobec innych w "
                        + "duchu braterstwa. "));
    }

    @Test
    public void countArabicLikeTheServer() {
        assertNear(1154,
                cut("\u064a\u0648\u0644\u062f \u062c\u0645\u064a\u0639 \u0627\u0644\u0646\u0627\u0633 "
                        + "\u0623\u062d\u0631\u0627\u0631\u064b\u0627 "
                        + "\u0645\u062a\u0633\u0627\u0648\u064a\u0646 \u0641\u064a "
                        + "\u0627\u0644\u0643\u0631\u0627\u0645\u0629 "
                        + "\u0648\u0627\u0644\u062d\u0642\u0648\u0642. \u0648\u0642\u062f "
                        + "\u0648\u0647\u0628\u0648\u0627 \u0639\u0642\u0644\u0627\u064b "
                        + "\u0648\u0636\u0645\u064a\u0631\u064b\u0627 \u0648\u0639\u0644\u064a\u0647\u0645 "
                        + "\u0623\u0646 \u064a\u0639\u0627\u0645\u0644 \u0628\u0639\u0636\u0647\u0645 "
                        + "\u0628\u0639\u0636\u064b\u0627 \u0628\u0631\u0648\u062d "
                        + "\u0627\u0644\u0625\u062e\u0627\u0621. "));
    }

    @Test
    public void countAnEmojiAsTwoTokens() {
        Assert.assertEquals(2, TokenEstimate.tokens("\ud83d\ude00"));
    }

}
