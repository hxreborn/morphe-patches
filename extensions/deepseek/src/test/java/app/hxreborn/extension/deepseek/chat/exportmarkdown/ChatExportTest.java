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

import java.util.Arrays;
import java.util.Collections;

import org.junit.Assert;
import org.junit.Test;

public final class ChatExportTest {

    @Test
    public void exportNothingFromAnEmptyChat() {
        Assert.assertFalse(ChatExport.hasContent(Collections.emptyList()));
    }

    @Test
    public void exportNothingWhenEveryMessageIsBlank() {
        Assert.assertFalse(ChatExport.hasContent(Arrays.asList(new ExportedMessage(true, MessageState.COMPLETE, " \n"),
                new ExportedMessage(false, MessageState.UNFINISHED, ""))));
    }

    @Test
    public void exportAChatWithOneMessageOfText() {
        Assert.assertTrue(ChatExport.hasContent(Collections.singletonList(
                new ExportedMessage(true, MessageState.COMPLETE, "Hello"))));
    }

    @Test
    public void exportAChatWithOnlyAFilteredMessage() {
        Assert.assertTrue(ChatExport.hasContent(Collections.singletonList(
                new ExportedMessage(false, MessageState.FILTERED, ""))));
    }

}
