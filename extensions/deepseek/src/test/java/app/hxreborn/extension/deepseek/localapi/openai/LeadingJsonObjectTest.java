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
package app.hxreborn.extension.deepseek.localapi.openai;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;

public final class LeadingJsonObjectTest {

    @Test
    public void keepsTextAfterObject() throws JSONException {
        LeadingJsonObject object = LeadingJsonObject.of(" {\"a\":\"}\\\"\\u003c\"} rest ");

        Assert.assertEquals("}\"<", object.json.getString("a"));
        Assert.assertEquals("rest", object.rest);
    }

    @Test
    public void writesNothingForObjectNestedTooDeeply() throws JSONException {
        JSONObject nested = new JSONObject();
        for (int depth = 0; depth < 100_000; depth++) {
            nested = new JSONObject().put("a", nested);
        }

        Assert.assertNull(LeadingJsonObject.textOf(nested));
    }

}
