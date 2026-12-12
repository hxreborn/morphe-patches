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

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.hxreborn.extension.outlook.summarize.provider.KeyState;
import app.hxreborn.extension.outlook.summarize.provider.ProviderConfig;
import app.hxreborn.extension.outlook.summarize.provider.ProviderFixtures;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public final class RequestLogTest {

    private static final String API_KEY = "sk-log-0123456789";

    private static final String MODEL = "model-log";

    private static final String EMAIL_TEXT = "Quarterly numbers for the board are attached";

    private static final String QUESTION = "Which deadline is the earliest";

    private static final String ANSWER = "The earliest deadline is Friday";

    private static final String COMPLETION = "{\"choices\":[{\"index\":0,\"message\":{\"role\":\"assistant\","
            + "\"content\":\"" + ANSWER + "\"},\"finish_reason\":\"stop\"}],"
            + "\"usage\":{\"prompt_tokens\":11,\"completion_tokens\":7,\"total_tokens\":18}}";

    private LocalChatServer server;

    private SharedPreferences preferences;

    private RequestLog log;

    private Handler mainThread;

    @Before
    public void openLog() throws IOException {
        this.server = new LocalChatServer();
        this.preferences = RuntimeEnvironment.getApplication()
            .getSharedPreferences(RequestLog.PREFERENCES_NAME, Context.MODE_PRIVATE);
        this.log = new RequestLog(this.preferences);
        this.mainThread = new Handler(Looper.getMainLooper());
    }

    @After
    public void closeLog() {
        this.server.close();
        this.preferences.edit().clear().commit();
    }

    @Test
    public void everyKindIsWrittenWithItsTokenUse() {
        // given
        this.server.respondWith(200, COMPLETION);

        // when
        for (RequestKind kind : RequestKind.values()) {
            request(kind).complete(client(), messages());
        }

        // then
        List<LoggedRequest> entries = this.log.entries();
        assertEquals(RequestKind.values().length, entries.size());
        for (int index = 0; index < entries.size(); index++) {
            LoggedRequest entry = entries.get(index);
            RequestKind kind = RequestKind.values()[RequestKind.values().length - 1 - index];
            assertEquals(kind, entry.kind());
            assertEquals(kind.usesTokens(), entry.usedTokens());
            assertEquals("127.0.0.1:" + this.server.port(), entry.host());
            assertEquals((kind == RequestKind.MODEL_LIST) ? "" : MODEL, entry.model());
            assertEquals(200, entry.status());
            assertNull(entry.failure());
            assertTrue(entry.durationMs() >= 0);
            assertEquals(18, entry.totalTokens());
        }
        assertTrue(RequestKind.SUMMARY.usesTokens());
        assertTrue(RequestKind.FOLLOW_UP.usesTokens());
        assertTrue(RequestKind.REGENERATE.usesTokens());
        assertTrue(RequestKind.TEST_MESSAGE.usesTokens());
        assertFalse(RequestKind.MODEL_LIST.usesTokens());
        assertFalse(RequestKind.CONNECTION_CHECK.usesTokens());
    }

    @Test
    public void modelListIsLoggedAsFree() {
        // given
        this.server.respondWith(200, "{\"data\":[{\"id\":\"model-a\"}]}");

        // when
        request(RequestKind.MODEL_LIST).listModels(client());

        // then
        LoggedRequest entry = this.log.entries().get(0);
        assertEquals(RequestKind.MODEL_LIST, entry.kind());
        assertFalse(entry.usedTokens());
        assertFalse(entry.hasUsage());
    }

    @Test
    public void storedLogKeepsTheRedactedExchangeButNeverTheKey() {
        // given
        this.server.respondWith(200, COMPLETION);

        // when
        request(RequestKind.FOLLOW_UP).complete(client(), messages());
        request(RequestKind.SUMMARY).stream(client(), messages());

        // then
        assertEquals(2, this.log.size());
        StringBuilder bytes = new StringBuilder();
        for (Map.Entry<String, ?> stored : this.preferences.getAll().entrySet()) {
            bytes.append(stored.getKey()).append('=').append(stored.getValue()).append('\n');
        }
        assertFalse(bytes.toString().contains(API_KEY));
        assertFalse(bytes.toString().contains("Bearer " + API_KEY));
        String details = this.log.entries().get(0).details();
        assertTrue(details.startsWith("POST "));
        assertTrue(details.contains("/chat/completions"));
        assertTrue(details.contains("Authorization: Bearer <redacted>"));
        assertTrue(details.contains(QUESTION));
        assertTrue(details.contains("HTTP 200"));
        assertTrue(details.contains(ANSWER));
    }

    @Test
    public void onlyTheNewestEntriesKeepTheirDetails() {
        // given
        this.server.respondWith(200, COMPLETION);
        for (int index = 0; index < RequestLog.MAX_DETAILED_ENTRIES + 2; index++) {
            request(RequestKind.FOLLOW_UP).complete(client(), messages());
        }

        // when
        List<LoggedRequest> entries = this.log.entries();

        // then
        assertEquals(RequestLog.MAX_DETAILED_ENTRIES + 2, entries.size());
        assertEquals(RequestLog.MAX_DETAILED_ENTRIES + 2, this.log.size());
        assertFalse(entries.get(RequestLog.MAX_DETAILED_ENTRIES - 1).details().isEmpty());
        assertTrue(entries.get(RequestLog.MAX_DETAILED_ENTRIES).details().isEmpty());
        assertTrue(entries.get(RequestLog.MAX_DETAILED_ENTRIES + 1).details().isEmpty());
        assertEquals(200, entries.get(RequestLog.MAX_DETAILED_ENTRIES + 1).status());
    }

    @Test
    public void sizeIsCountedOnceForALogWrittenBeforeTheCountExisted() {
        // given
        ChatFixtures.recordSentRequest(this.log, RequestKind.SUMMARY, config(), 200);
        ChatFixtures.recordSentRequest(this.log, RequestKind.SUMMARY, config(), 200);
        this.preferences.edit().remove("entry_count").commit();

        // when
        int size = this.log.size();

        // then
        assertEquals(2, size);
        assertEquals(2, this.preferences.getInt("entry_count", -1));
    }

    @Test
    public void failedRequestIsLoggedWithItsStatus() {
        // given
        this.server.respondWith(401, "{\"error\":{\"message\":\"Incorrect API key provided\"}}");

        // when
        request(RequestKind.TEST_MESSAGE).complete(client(), messages());

        // then
        LoggedRequest entry = this.log.entries().get(0);
        assertEquals(401, entry.status());
        assertEquals(ChatFailure.UNAUTHORIZED, entry.failure());
    }

    @Test
    public void requestStoppedBeforeSendingIsNotLogged() {
        // given
        ChatRequest request = request(RequestKind.SUMMARY);
        request.close();

        // when
        request.complete(client(), messages());

        // then
        assertEquals(0, this.log.size());
    }

    @Test
    public void usageIsReadFromAStreamedReply() {
        // given
        this.server.respondWithEvents(
                "data: {\"choices\":[{\"index\":0,\"delta\":{\"content\":\"Done\"}," + "\"finish_reason\":null}]}\n\n",
                "data: {\"choices\":[{\"index\":0,\"delta\":{},\"finish_reason\":\"stop\"}]}\n\n",
                "data: {\"choices\":[],\"usage\":{\"prompt_tokens\":30,\"completion_tokens\":4,"
                        + "\"total_tokens\":34}}\n\n",
                "data: [DONE]\n\n");

        // when
        ChatReply reply = request(RequestKind.SUMMARY).stream(client(), messages());

        // then
        assertTrue(reply.isSuccess());
        LoggedRequest entry = this.log.entries().get(0);
        assertEquals(30, entry.promptTokens());
        assertEquals(4, entry.completionTokens());
        assertEquals(34, entry.totalTokens());
    }

    @Test
    public void usageChunkWithOnlyATotalKeepsTheEarlierCounts() {
        // given
        this.server.respondWithEvents(
                "data: {\"choices\":[{\"index\":0,\"delta\":{\"content\":\"Done\"},\"finish_reason\":\"stop\"}]}\n\n",
                "data: {\"choices\":[],\"usage\":{\"prompt_tokens\":30,\"completion_tokens\":4}}\n\n",
                "data: {\"choices\":[],\"usage\":{\"total_tokens\":34}}\n\n", "data: [DONE]\n\n");

        // when
        request(RequestKind.SUMMARY).stream(client(), messages());

        // then
        LoggedRequest entry = this.log.entries().get(0);
        assertEquals(30, entry.promptTokens());
        assertEquals(4, entry.completionTokens());
        assertEquals(34, entry.totalTokens());
    }

    @Test
    public void logKeepsTheNewestEntriesUpToTheCap() {
        // given
        ProviderConfig config = config();

        // when
        for (int index = 0; index < RequestLog.MAX_ENTRIES + 5; index++) {
            ChatFixtures.recordSentRequest(this.log, (index % 2 == 0) ? RequestKind.SUMMARY : RequestKind.MODEL_LIST,
                    config, 200 + index);
        }

        // then
        List<LoggedRequest> entries = this.log.entries();
        assertEquals(RequestLog.MAX_ENTRIES, entries.size());
        assertEquals(200 + RequestLog.MAX_ENTRIES + 4, entries.get(0).status());
        assertEquals(205, entries.get(entries.size() - 1).status());
    }

    @Test
    public void clearRemovesEveryEntry() {
        // given
        ChatFixtures.recordSentRequest(this.log, RequestKind.SUMMARY, config(), 200);

        // when
        boolean cleared = this.log.clear();

        // then
        assertTrue(cleared);
        assertEquals(0, this.log.size());
        assertTrue(this.log.entries().isEmpty());
        assertFalse(this.preferences.contains("entries"));
    }

    @Test
    public void unreadableStoredLogNeverBreaksARequest() {
        // given
        this.preferences.edit().putInt("entries", 3).commit();
        this.server.respondWith(200, COMPLETION);

        // when
        ChatReply reply = request(RequestKind.SUMMARY).complete(client(), messages());

        // then
        assertTrue(reply.isSuccess());
        assertEquals(1, this.log.entries().size());
    }

    private ChatRequest request(RequestKind kind) {
        return new ChatRequest(this.mainThread, null, this.log, kind);
    }

    private ChatClient client() {
        return new ChatClient(config());
    }

    private ProviderConfig config() {
        return ProviderFixtures.config(this.server.baseUrl(), MODEL, API_KEY, KeyState.SAVED);
    }

    private static List<ChatMessage> messages() {
        return Arrays.asList(new ChatMessage(ChatFixtures.SYSTEM, "Summarize this email. " + EMAIL_TEXT),
                new ChatMessage(ChatMessage.USER, QUESTION));
    }

}
