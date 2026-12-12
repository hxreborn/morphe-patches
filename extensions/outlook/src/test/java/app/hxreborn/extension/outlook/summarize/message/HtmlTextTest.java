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
package app.hxreborn.extension.outlook.summarize.message;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class HtmlTextTest {

    private static final String NBSP = String.valueOf((char) 0x00A0);

    private static final String ZERO_WIDTH_SPACE = String.valueOf((char) 0x200B);

    private static final String ZERO_WIDTH_JOINER = String.valueOf((char) 0x200D);

    private static final String ZERO_WIDTH_NON_JOINER = String.valueOf((char) 0x200C);

    private static final String PERSIAN_WORD = new String(new char[] { 0x0645, 0x06CC, 0x200C, 0x062E, 0x0648 });

    private static final String FAMILY_EMOJI = new String(Character.toChars(0x1F468)) + ZERO_WIDTH_JOINER
            + new String(Character.toChars(0x1F469));

    private static final long LINEAR_TIME_LIMIT_MS = 5_000;

    private static final String BYTE_ORDER_MARK = String.valueOf((char) 0xFEFF);

    private static final String EM_DASH = String.valueOf((char) 0x2014);

    private static final String HORIZONTAL_ELLIPSIS = String.valueOf((char) 0x2026);

    private static final String EURO = String.valueOf((char) 0x20AC);

    private static final String ACCENTED_E = String.valueOf((char) 0x00E9);

    private static final String REALISTIC_EMAIL = "<!DOCTYPE html><html><head><title>Hidden title</title>"
            + "<style type=\"text/css\">p { color: red; } td > a { x: y }</style>"
            + "<script>var a = 1 < 2 && \"</p>\";</script></head><body>"
            + "<!-- tracking pixel --><!--[if mso]><table><tr><td>Outlook only</td></tr></table><![endif]-->"
            + "<table><tr><td><table><tr><td>Hello&nbsp;Ana,</td></tr>"
            + "<tr><td>Costs 5&euro; &mdash; see &#233;t&#xE9; &amp; more&hellip;</td></tr></table></td></tr></table>"
            + "<p>Agenda:</p><ul><li>Budget</li><li>Hiring <b>plan</b></li></ul>" + ZERO_WIDTH_SPACE + BYTE_ORDER_MARK
            + "<div>Thanks" + ZERO_WIDTH_JOINER + "!</div><br><br><br><br>"
            + "<a href=\"http://x.example/?a=1&b=2\" title=\"a > b\">Sign here</a></body></html>";

    private static final String REALISTIC_EMAIL_TEXT = "Hello Ana,\nCosts 5" + EURO + " " + EM_DASH + " see "
            + ACCENTED_E + "t" + ACCENTED_E + " & more" + HORIZONTAL_ELLIPSIS + "\n\nAgenda:\n\n- Budget\n"
            + "- Hiring plan\n\nThanks!\n\nSign here";

    @Test
    public void realisticEmailBecomesCleanText() {
        // when
        String text = plainText(REALISTIC_EMAIL);

        // then
        assertEquals(REALISTIC_EMAIL_TEXT, text);
    }

    @Test
    public void headStyleScriptAndCommentsAreDropped() {
        // when
        String text = plainText("<head><style>a{}</style></head><!-- c --><script>x()</script>Body");

        // then
        assertEquals("Body", text);
    }

    @Test
    public void listItemsAreDashLinesWithoutBlankLinesBetween() {
        // when
        String text = plainText("<ul><li>One</li><li>Two</li><li>Three</li></ul>After");

        // then
        assertEquals("- One\n- Two\n- Three\nAfter", text);
    }

    @Test
    public void breakRunCollapsesToOneBlankLine() {
        // when
        String text = plainText("a<br><br><br><br><br>b");

        // then
        assertEquals("a\n\nb", text);
    }

    @Test
    public void cellsBecomeSpaces() {
        // when
        String text = plainText("<table><tr><td>Name</td><td>Ana</td></tr></table>");

        // then
        assertEquals("Name Ana", text);
    }

    @Test
    public void whitespaceCollapsesAndNoBreakSpaceCountsAsSpace() {
        // when
        String text = plainText("  a \t\n  b" + NBSP + NBSP + "c&nbsp;d  ");

        // then
        assertEquals("a b c d", text);
    }

    @Test
    public void uppercaseTagsAreRecognized() {
        // when
        String text = plainText("<STYLE>x{}</STYLE><P>One</P><LI>Two</LI>");

        // then
        assertEquals("One\n\n- Two", text);
    }

    @Test
    public void unclosedTagKeepsTheTextAsWritten() {
        // when
        String text = plainText("Hello <b world");

        // then
        assertEquals("Hello <b world", text);
    }

    @Test
    public void unclosedHeadKeepsTheBody() {
        // when
        String text = plainText("<head><title>t</title>Body text");

        // then
        assertEquals("tBody text", text);
    }

    @Test
    public void strayLessThanAndAmpersandStayLiteral() {
        // when
        String text = plainText("1 < 2 and 3 > 2, Tom & Jerry, AT&T; R&D 5<3");

        // then
        assertEquals("1 < 2 and 3 > 2, Tom & Jerry, AT&T; R&D 5<3", text);
    }

    @Test
    public void unknownEntityIsKeptAsWritten() {
        // when
        String text = plainText("a &bogus; b &#zzz; c &#0; d &#x110000; e");

        // then
        assertEquals("a &bogus; b &#zzz; c &#0; d &#x110000; e", text);
    }

    @Test
    public void quotedAttributeWithGreaterThanDoesNotLeakIntoText() {
        // when
        String text = plainText("<a title=\"x > y\">link</a>");

        // then
        assertEquals("link", text);
    }

    @Test
    public void nullAndEmptyGiveEmptyText() {
        // then
        assertEquals("", plainText(null));
        assertEquals("", plainText(""));
        assertEquals("", plainText("<p></p>"));
    }

    @Test
    public void inlineHiddenElementsAreSkipped() {
        // when
        String text = plainText("<div style=\"display:none\">Preheader</div>"
                + "<span style=\"color: red; VISIBILITY : Hidden\">Tracker</span><p hidden>Secret</p>"
                + "<span aria-hidden=\"true\">Shown</span> Body");

        // then
        assertEquals("Shown Body", text);
    }

    @Test
    public void nestedHiddenElementOfTheSameTagIsSkippedWhole() {
        // when
        String text = plainText(
                "<div style=\"display: none !important\">a<div>b</div>c<div>d</div>e</div>" + "<div>Visible</div>");

        // then
        assertEquals("Visible", text);
    }

    @Test
    public void unclosedHiddenElementKeepsTheRestOfTheDocument() {
        // when
        String text = plainText("Start <div style=\"display:none\">rest of the mail");

        // then
        assertEquals("Start rest of the mail", text);
    }

    @Test
    public void hiddenVoidElementSkipsOnlyItself() {
        // when
        String text = plainText("<img hidden alt=\"pixel\">Body <img alt=\"Logo &amp; name\" src=\"x\">");

        // then
        assertEquals("Body Logo & name", text);
    }

    @Test
    public void emptyAltTextAddsNothing() {
        // when
        String text = plainText("a<img alt=\"\" src=\"x\">b<img src=\"y\">c");

        // then
        assertEquals("abc", text);
    }

    @Test
    public void imageOnlyMailBecomesItsAltText() {
        // when
        String text = plainText(
                "<table><tr><td><img src=\"banner.png\" alt=\"Sale ends Friday\"></td></tr>" + "</table>");

        // then
        assertEquals("Sale ends Friday", text);
    }

    @Test
    public void joinersInsideWordsAndEmojiAreKept() {
        // when
        String text = plainText("<p>" + PERSIAN_WORD + " " + FAMILY_EMOJI + " k&zwnj;t</p>");

        // then
        assertEquals(PERSIAN_WORD + " " + FAMILY_EMOJI + " k" + ZERO_WIDTH_NON_JOINER + "t", text);
    }

    @Test
    public void joinersOutsideWordsAreRemoved() {
        // when
        String text = plainText(ZERO_WIDTH_NON_JOINER + "a " + ZERO_WIDTH_JOINER + " b" + ZERO_WIDTH_NON_JOINER
                + ZERO_WIDTH_JOINER + ZERO_WIDTH_NON_JOINER);

        // then
        assertEquals("a b", text);
    }

    @Test
    public void manyUnclosedTagStartsFinishInLinearTime() {
        // given
        StringBuilder html = new StringBuilder();
        for (int index = 0; index < 200_000; index++) {
            html.append("<a \"x");
        }
        long started = System.nanoTime();

        // when
        PlainText text = HtmlText.convert(html.toString());

        // then
        assertTrue(elapsedMs(started) < LINEAR_TIME_LIMIT_MS);
        assertFalse(text.text.isEmpty());
    }

    @Test
    public void manyUnclosedSkippedAndHiddenElementsFinishInLinearTime() {
        // given
        StringBuilder html = new StringBuilder();
        for (int index = 0; index < 100_000; index++) {
            html.append("<script>x<div hidden>y<style>z");
        }
        long started = System.nanoTime();

        // when
        HtmlText.convert(html.toString());

        // then
        assertTrue(elapsedMs(started) < LINEAR_TIME_LIMIT_MS);
    }

    @Test
    public void longInputIsCappedAndReportedAsTruncated() {
        // given
        StringBuilder html = new StringBuilder();
        while (html.length() <= HtmlText.MAX_INPUT_CHARS) {
            html.append("<p>word word word</p>");
        }

        // when
        PlainText text = HtmlText.convert(html.toString());

        // then
        assertTrue(text.truncated);
        assertTrue(text.text.length() <= HtmlText.MAX_OUTPUT_CHARS);
    }

    @Test
    public void shortInputIsNotTruncated() {
        // when
        PlainText text = HtmlText.convert("<p>Hello</p>");

        // then
        assertFalse(text.truncated);
        assertEquals("Hello", text.text);
    }

    private static String plainText(String html) {
        return HtmlText.convert(html).text;
    }

    private static long elapsedMs(long startedNanos) {
        return (System.nanoTime() - startedNanos) / 1_000_000;
    }

}
