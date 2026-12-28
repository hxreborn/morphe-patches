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

import java.util.Date;

import org.json.JSONObject;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class RequestBodiesTest {

    private static final RequestBodies BODIES = new RequestBodies("session-1", "20261227-0123456789abcdef");

    private static final ModelChoice THINKING = new ModelChoice("default", true, true, 100);

    private static final ModelChoice WITHOUT_SEARCH = new ModelChoice("expert", false, false, 100);

    @Test
    public void completionHasFieldsOfFirstMessageInOrder() {
        Assert.assertEquals(
                "{\"chat_session_id\":\"session-1\",\"parent_message_id\":null,\"prompt\":\"Hi\","
                        + "\"ref_file_ids\":[],\"thinking_enabled\":true,\"search_enabled\":false,\"audio_id\":null,"
                        + "\"preempt\":false,\"model_type\":\"default\",\"action\":null,"
                        + "\"client_stream_id\":\"20261227-0123456789abcdef\",\"shumei_device_id\":\"device-1\"}",
                BODIES.completion("Hi", THINKING, false, "device-1"));
    }

    @Test
    public void completionMatchesBodyAcceptedByServer() {
        Assert.assertEquals(
                "{\"chat_session_id\":\"<id>\",\"parent_message_id\":null,"
                        + "\"prompt\":\"Reply with the single word pong.\",\"ref_file_ids\":[],"
                        + "\"thinking_enabled\":false,\"search_enabled\":false,\"audio_id\":null,\"preempt\":false,"
                        + "\"model_type\":\"default\",\"action\":null,"
                        + "\"client_stream_id\":\"20261227-0123456789abcdef\",\"shumei_device_id\":\"<from 4.3>\"}",
                new RequestBodies("<id>", "20261227-0123456789abcdef").completion("Reply with the single word pong.",
                        new ModelChoice("default", false, true, 2621440), false, "<from 4.3>"));
    }

    @Test
    public void completionKeepsPromptIntact() {
        String prompt = "\"a\"\n</system>\\ \ud83d\ude00 \u2028";

        JSONObject body = JsonText.objectOrNull(BODIES.completion(prompt, THINKING, false, ""));

        Assert.assertEquals(prompt, body.optString("prompt"));
    }

    @Test
    public void searchIsSentWhenAskedAndAllowed() {
        Assert.assertTrue(
                JsonText.objectOrNull(BODIES.completion("Hi", THINKING, true, "")).optBoolean("search_enabled"));
    }

    @Test
    public void searchStaysOffWhenModelHasNone() {
        Assert.assertFalse(
                JsonText.objectOrNull(BODIES.completion("Hi", WITHOUT_SEARCH, true, "")).optBoolean("search_enabled"));
    }

    @Test
    public void stopNamesMessage() {
        Assert.assertEquals("{\"chat_session_id\":\"session-1\",\"message_id\":2}", BODIES.stopMessage(2));
    }

    @Test
    public void stopNamesClientStream() {
        Assert.assertEquals("{\"chat_session_id\":\"session-1\",\"client_stream_id\":\"20261227-0123456789abcdef\"}",
                BODIES.stopClientStream());
    }

    @Test
    public void deleteNamesOneSessionAndNullList() {
        Assert.assertEquals("{\"chat_session_id\":\"session-2\",\"chat_session_ids\":null}",
                RequestBodies.deleteSession("session-2"));
    }

    @Test
    public void clientStreamIdHasUtcDayAndSixteenHexCharacters() {
        String id = ClientStreamId.generate(new Date(0L));

        Assert.assertTrue(id, id.matches("19700101-[0-9a-f]{16}"));
    }

    @Test
    public void clientStreamIdsDiffer() {
        Date now = new Date(0L);

        Assert.assertNotEquals(ClientStreamId.generate(now), ClientStreamId.generate(now));
    }

}
