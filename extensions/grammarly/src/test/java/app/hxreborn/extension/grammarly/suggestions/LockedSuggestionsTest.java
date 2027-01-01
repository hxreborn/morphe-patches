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
package app.hxreborn.extension.grammarly.suggestions;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class LockedSuggestionsTest {

    private static final String TEMPLATE = "{\"action\":\"alert\",\"begin\":189,\"end\":223,"
            + "\"replacements\":[\"The staff rejected the plan\"],"
            + "\"transformJson\":{\"context\":{\"s\":%d,\"e\":266}},\"free\":null,\"hidden\":%s,"
            + "\"extra_properties\":{\"free_premium\":\"%s\",\"progress\":\"1.0\"}}";

    @Test
    public void lockedSuggestionBecomesFree() throws JSONException {
        JSONObject alert = unlocked(189, "locked");

        assertFalse(alert.getBoolean("hidden"));
        assertTrue(alert.getBoolean("free"));
        assertFalse(alert.getJSONObject("extra_properties").has("free_premium"));
        assertEquals("1.0", alert.getJSONObject("extra_properties").getString("progress"));
    }

    @Test
    public void suggestionAfterUsedUpSamplesBecomesFree() throws JSONException {
        assertTrue(unlocked(189, "uphook").getBoolean("free"));
    }

    @Test
    public void replacementBecomesAnEdit() throws JSONException {
        assertEquals(new JSONObject("{\"ops\":[{\"delete\":34,\"attributes\":{\"type\":\"main\"}},"
                + "{\"insert\":\"The staff rejected the plan\",\"attributes\":{\"type\":\"main\"}}]}")
            .toString(), firstAlternative(unlocked(189, "locked")).toString());
    }

    @Test
    public void editStartsAfterTheSentenceStart() throws JSONException {
        assertEquals(9,
                firstAlternative(unlocked(180, "locked")).getJSONArray("ops").getJSONObject(0).getInt("retain"));
    }

    @Test
    public void visibleSuggestionStaysUntouched() {
        String message = String.format(TEMPLATE, 189, "false", "unlocked");

        assertSame(message, LockedSuggestions.unlock(message));
    }

    @Test
    public void unreadableMessageStaysUntouched() {
        String message = "{\"free_premium\":";

        assertSame(message, LockedSuggestions.unlock(message));
    }

    private static JSONObject unlocked(int contextStart, String lock) throws JSONException {
        return new JSONObject(LockedSuggestions.unlock(String.format(TEMPLATE, contextStart, "true", lock)));
    }

    private static JSONObject firstAlternative(JSONObject alert) throws JSONException {
        return alert.getJSONObject("transformJson").getJSONArray("alternatives").getJSONObject(0);
    }

}
