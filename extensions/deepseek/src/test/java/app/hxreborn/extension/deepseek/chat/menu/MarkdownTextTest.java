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
package app.hxreborn.extension.deepseek.chat.menu;

import org.junit.Assert;
import org.junit.Test;

public final class MarkdownTextTest {

    @Test
    public void keepMarkdownMarkupUnchanged() {
        String reply = "# Title\n\n**bold** and `code`\n\n- one\n- two\n\n| a | b |\n|---|---|\n| 1 | 2 |";

        Assert.assertEquals(reply, MarkdownText.forClipboard(reply));
    }

    @Test
    public void removeCitationMarkers() {
        Assert.assertEquals("Water boils at 100 C.", MarkdownText.forClipboard("Water boils at 100 C.[citation:1][citation:23]"));
    }

    @Test
    public void keepBracketsThatAreNotCitations() {
        String reply = "See [citation:x] and [link](https://example.com) and [citation:].";

        Assert.assertEquals(reply, MarkdownText.forClipboard(reply));
    }

    @Test
    public void trimLeadingAndTrailingNewlines() {
        Assert.assertEquals("text", MarkdownText.forClipboard("\n\r\ntext\r\n\n"));
    }

    @Test
    public void keepSpacesAndInnerNewlines() {
        Assert.assertEquals("  indented\n\nnext  ", MarkdownText.forClipboard("\n  indented\n\nnext  \n"));
    }

    @Test
    public void returnEmptyTextForNullAndBlankSource() {
        Assert.assertEquals("", MarkdownText.forClipboard(null));
        Assert.assertEquals("", MarkdownText.forClipboard("\n\n"));
        Assert.assertEquals("", MarkdownText.forClipboard("[citation:4]\n"));
    }

}
