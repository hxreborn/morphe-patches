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
package app.hxreborn.extension.deepseek.localapi.host;

import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;

import app.hxreborn.extension.deepseek.localapi.chat.ChatUsage;

public final class TokenUsageTest {

    @Test
    public void plainReplyGivesBothCounts() {
        assertUsage(67, 2, 69, usage(item("Input", "67 tokens"), item("Output", "2 tokens")));
    }

    @Test
    public void thinkingReplyGivesBothCounts() {
        assertUsage(73, 21, 94, usage(item("Input", "73 tokens"), item("Output", "21 tokens")));
    }

    @Test
    public void stoppedReplyGivesBothCounts() {
        assertUsage(67, 44, 111, usage(item("Input", "67 tokens"), item("Output", "44 tokens")));
    }

    @Test
    public void inputItemsWithThousandsCommasAreAdded() {
        assertUsage(1301, 2, 1303,
                usage(item("Input", "1,234 tokens"), item("Input", "67 tokens"), item("Output", "2 tokens")));
    }

    @Test
    public void translatedTitleStaysUnknown() {
        assertUnknown(usage(item("输入", "67 tokens"), item("Output", "2 tokens")));
    }

    @Test
    public void additionalTitleStaysUnknown() {
        assertUnknown(usage(item("Input", "67 tokens"), item("Output", "2 tokens"), item("Search", "5 tokens")));
    }

    @Test
    public void otherQuantityFormatsStayUnknown() {
        for (String quantity : new String[] { "1.2K tokens", "1,23 tokens", "tokens", "67", "" }) {
            assertUnknown(usage(item("Input", quantity), item("Output", "2 tokens")));
        }
    }

    @Test
    public void missingKindStaysUnknown() {
        assertUnknown(usage(item("Input", "67 tokens")));
        assertUnknown(usage(item("Output", "2 tokens")));
    }

    @Test
    public void missingBreakdownStaysUnknown() {
        assertUnknown(TokenUsage.of(new JSONObject()));
        assertUnknown(TokenUsage.of(JsonText.objectOrNull("{\"sections\":[null,{\"items\":null},{}]}")));
    }

    private static void assertUnknown(ChatUsage usage) {
        assertUsage(ChatUsage.UNKNOWN, ChatUsage.UNKNOWN, ChatUsage.UNKNOWN, usage);
    }

    private static void assertUsage(int prompt, int completion, int total, ChatUsage usage) {
        Assert.assertEquals(prompt, usage.promptTokens);
        Assert.assertEquals(completion, usage.completionTokens);
        Assert.assertEquals(total, usage.totalTokens);
    }

    private static ChatUsage usage(String... items) {
        return TokenUsage.of(JsonText.objectOrNull("{\"sections\":[{\"items\":[" + String.join(",", items) + "]}]}"));
    }

    private static String item(String title, String quantity) {
        return "{\"title\":\"" + title + "\",\"quantity\":\"" + quantity + "\"}";
    }

}
