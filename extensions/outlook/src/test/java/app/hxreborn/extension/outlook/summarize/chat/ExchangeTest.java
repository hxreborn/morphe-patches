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
package app.hxreborn.extension.outlook.summarize.chat;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class ExchangeTest {

    private static final String API_KEY = "sk-test-key";

    @Test
    public void bodyOverTheDetailLimitIsKeptCompact() {
        // given
        StringBuilder body = new StringBuilder("[");
        while (body.length() < Exchange.MAX_BODY_CHARS) {
            body.append("1,");
        }
        body.append("1]");
        Exchange exchange = new Exchange();

        // when
        exchange.setResponseBody(body.toString(), API_KEY);

        // then
        assertFalse(exchange.responseBody().contains("\n"));
        assertEquals(body.length(), exchange.responseChars());
    }

}
