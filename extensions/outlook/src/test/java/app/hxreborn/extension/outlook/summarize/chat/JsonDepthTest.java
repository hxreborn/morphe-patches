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
package app.hxreborn.extension.outlook.summarize.chat;

import org.json.JSONArray;
import org.json.JSONException;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class JsonDepthTest {

    private static final int PARSER_BREAKING_DEPTH = 20_000;

    @Test
    public void androidParserReadsAQuoteInsideALiteralAsPartOfIt() throws JSONException {
        // when
        JSONArray parsed = new JSONArray("[a\",[1]]");

        // then
        assertEquals("a\"", parsed.getString(0));
        assertEquals(1, parsed.getJSONArray(1).getInt(0));
    }

    @Test
    public void quoteInsideALiteralCannotHideNestedArrays() {
        // given
        StringBuilder text = new StringBuilder("[a\",");
        for (int index = 0; index < PARSER_BREAKING_DEPTH; index++) {
            text.append('[');
        }
        text.append('"');

        // when
        boolean accepted = JsonDepth.isWithinLimit(text.toString());

        // then
        assertFalse(accepted);
    }

    @Test
    public void quoteAfterAnArrowSeparatorOpensAString() {
        // when
        boolean accepted = JsonDepth.isWithinLimit("{\"a\"=>\"b\", \"c\": [1, \"x\\\"[\"], \"d\" :> \"e\"}");

        // then
        assertTrue(accepted);
    }

    @Test
    public void arrowWithoutASeparatorBeforeItIsRefused() {
        // when
        boolean accepted = JsonDepth.isWithinLimit("[a>\"[[\"]");

        // then
        assertFalse(accepted);
    }

}
