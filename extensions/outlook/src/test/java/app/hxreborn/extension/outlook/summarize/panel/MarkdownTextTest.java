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
package app.hxreborn.extension.outlook.summarize.panel;

import android.graphics.Typeface;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class MarkdownTextTest {

    private static final String BULLET = String.valueOf((char) 0x2022);

    @Test
    public void headingBecomesBoldLineWithoutHashes() {
        // when
        Spanned result = (Spanned) MarkdownText.render("## Key points\nBody");

        // then
        assertEquals("Key points\nBody", result.toString());
        StyleSpan[] spans = result.getSpans(0, result.length(), StyleSpan.class);
        assertEquals(1, spans.length);
        assertEquals(Typeface.BOLD, spans[0].getStyle());
        assertEquals(0, result.getSpanStart(spans[0]));
        assertEquals("Key points".length(), result.getSpanEnd(spans[0]));
    }

    @Test
    public void doubleAsterisksBecomeBoldSpan() {
        // when
        Spanned result = (Spanned) MarkdownText.render("Due **Friday** noon");

        // then
        assertEquals("Due Friday noon", result.toString());
        StyleSpan[] spans = result.getSpans(0, result.length(), StyleSpan.class);
        assertEquals(1, spans.length);
        assertEquals(4, result.getSpanStart(spans[0]));
        assertEquals(10, result.getSpanEnd(spans[0]));
        assertEquals(Typeface.BOLD, spans[0].getStyle());
    }

    @Test
    public void asterisksInsideCodeDoNotCloseBold() {
        // when
        Spanned result = (Spanned) MarkdownText.render("**Use `**` here** and **Friday**");

        // then
        assertEquals("Use ** here and Friday", result.toString());
        StyleSpan[] bold = result.getSpans(0, result.length(), StyleSpan.class);
        assertEquals(2, bold.length);
        assertEquals(0, result.getSpanStart(bold[0]));
        assertEquals("Use ** here".length(), result.getSpanEnd(bold[0]));
        TypefaceSpan[] code = result.getSpans(0, result.length(), TypefaceSpan.class);
        assertEquals(1, code.length);
        assertEquals("Use ".length(), result.getSpanStart(code[0]));
    }

    @Test
    public void backticksBecomeMonospaceSpan() {
        // when
        Spanned result = (Spanned) MarkdownText.render("Run `make` now");

        // then
        assertEquals("Run make now", result.toString());
        TypefaceSpan[] spans = result.getSpans(0, result.length(), TypefaceSpan.class);
        assertEquals(1, spans.length);
        assertEquals("monospace", spans[0].getFamily());
        assertEquals(4, result.getSpanStart(spans[0]));
        assertEquals(8, result.getSpanEnd(spans[0]));
    }

    @Test
    public void dashAndAsteriskLinesGetBullets() {
        // when
        CharSequence result = MarkdownText.render("- one\n* two\nplain");

        // then
        assertEquals(BULLET + " one\n" + BULLET + " two\nplain", result.toString());
    }

    @Test
    public void fencedCodeBecomesMonospaceWithoutFenceLines() {
        // when
        Spanned result = (Spanned) MarkdownText.render("Before\n```java\nint a = 1;\n**not bold**\n```\nAfter");

        // then
        assertEquals("Before\nint a = 1;\n**not bold**\nAfter", result.toString());
        TypefaceSpan[] spans = result.getSpans(0, result.length(), TypefaceSpan.class);
        assertEquals(2, spans.length);
        assertEquals(0, result.getSpans(0, result.length(), StyleSpan.class).length);
        assertEquals("Before\n".length(), result.getSpanStart(spans[0]));
    }

    @Test
    public void fenceIndentedFourSpacesStaysCode() {
        // when
        Spanned result = (Spanned) MarkdownText.render("```\nexample:\n    ```\n**code**\n```\nAfter");

        // then
        assertEquals("example:\n    ```\n**code**\nAfter", result.toString());
        assertEquals(0, result.getSpans(0, result.length(), StyleSpan.class).length);
    }

    @Test
    public void fenceOpenedInsideAListClosesAtTheSameIndent() {
        // when
        Spanned result = (Spanned) MarkdownText.render("- step\n    ```\n    code\n    ```\n**After**");

        // then
        assertEquals(BULLET + " step\n    code\nAfter", result.toString());
        assertEquals(1, result.getSpans(0, result.length(), StyleSpan.class).length);
    }

    @Test
    public void shorterFenceInsideALongerFenceStaysCode() {
        // when
        Spanned result = (Spanned) MarkdownText.render("````md\n```\n**code**\n````\nAfter");

        // then
        assertEquals("```\n**code**\nAfter", result.toString());
        TypefaceSpan[] spans = result.getSpans(0, result.length(), TypefaceSpan.class);
        assertEquals(2, spans.length);
        assertEquals(0, result.getSpans(0, result.length(), StyleSpan.class).length);
    }

    @Test
    public void lineStartingWithInlineCodeIsNoFence() {
        // when
        Spanned result = (Spanned) MarkdownText.render("```Friday``` is the deadline.\nBring the form.");

        // then
        assertEquals("Friday is the deadline.\nBring the form.", result.toString());
        TypefaceSpan[] spans = result.getSpans(0, result.length(), TypefaceSpan.class);
        assertEquals(1, spans.length);
        assertEquals(0, result.getSpanStart(spans[0]));
        assertEquals("Friday".length(), result.getSpanEnd(spans[0]));
    }

    @Test
    public void inlineCodeClosesOnlyOnARunOfTheSameLength() {
        // when
        Spanned result = (Spanned) MarkdownText.render("Use ``a`b`` here");

        // then
        assertEquals("Use a`b here", result.toString());
        TypefaceSpan[] spans = result.getSpans(0, result.length(), TypefaceSpan.class);
        assertEquals(1, spans.length);
        assertEquals("Use ".length(), result.getSpanStart(spans[0]));
        assertEquals("Use a`b".length(), result.getSpanEnd(spans[0]));
    }

    @Test
    public void unmatchedBacktickRunStaysLiteral() {
        // when
        Spanned result = (Spanned) MarkdownText.render("A ``b` c");

        // then
        assertEquals("A ``b` c", result.toString());
        assertEquals(0, result.getSpans(0, result.length(), TypefaceSpan.class).length);
    }

    @Test
    public void unterminatedFenceKeepsRestMonospace() {
        // when
        Spanned result = (Spanned) MarkdownText.render("```\ncode");

        // then
        assertEquals("code", result.toString());
        assertEquals(1, result.getSpans(0, result.length(), TypefaceSpan.class).length);
    }

    @Test
    public void otherTextPassesThroughUnchanged() {
        // given
        String text = "A [link](http://x.y) | table | ![img](a.png) #hashtag 5 * 3 ** open";

        // when
        CharSequence result = MarkdownText.render(text);

        // then
        assertEquals(text, result.toString());
    }

    @Test
    public void plainRunsAroundSpansKeepOrderAndUnmatchedMarks() {
        // when
        Spanned result = (Spanned) MarkdownText.render("a **b** c `d` e ** f ` g");

        // then
        assertEquals("a b c d e ** f ` g", result.toString());
        assertEquals(1, result.getSpans(0, result.length(), StyleSpan.class).length);
        assertEquals(1, result.getSpans(0, result.length(), TypefaceSpan.class).length);
    }

    @Test
    public void oddInputNeverThrows() {
        // given
        String[] inputs = { null, "", "\n\n", "**", "****", "`", "``", "# ", "#", "-", "- ", "```", "``` ```", "**a",
                "`a", "\r\n- x\r\n", "#######  x", "\u0000" };

        // then
        for (String input : inputs) {
            assertNotNull(MarkdownText.render(input));
        }
        assertTrue(MarkdownText.render(null).length() == 0);
    }

}
