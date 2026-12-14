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

import java.util.Arrays;
import java.util.Collections;

import org.junit.Assert;
import org.junit.Test;

public final class ReasoningTextTest {

    @Test
    public void joinReasoningPartsWithABlankLine() {
        Assert.assertEquals("first\n\nsecond", ReasoningText.join(Arrays.asList("first", "second")));
    }

    @Test
    public void skipNullAndBlankParts() {
        Assert.assertEquals("kept", ReasoningText.join(Arrays.asList(null, "  \n", "kept", "")));
    }

    @Test
    public void trimOuterWhitespaceOfEachPart() {
        Assert.assertEquals("a\n\nb", ReasoningText.join(Arrays.asList("\na\n", "  b  ")));
    }

    @Test
    public void keepInnerLineBreaks() {
        Assert.assertEquals("line one\nline two", ReasoningText.join(Collections.singletonList("line one\nline two")));
    }

    @Test
    public void joinNothingToAnEmptyString() {
        Assert.assertEquals("", ReasoningText.join(Collections.<String>emptyList()));
    }

    @Test
    public void readNoReasoningFromAMessageWithoutFragments() {
        Assert.assertEquals("", ReasoningText.of(new Object()));
    }

}
