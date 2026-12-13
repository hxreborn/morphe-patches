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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONException;
import org.json.JSONTokener;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.outlook.summarize.provider.ProviderConfig;
import app.hxreborn.extension.outlook.summarize.provider.ProviderSettings;

public final class ChatFixtures {

    public static final String SYSTEM = ChatMessage.SYSTEM;

    public static final String ASSISTANT = ChatMessage.ASSISTANT;

    public static final String REDACTED_KEY = ChatClient.REDACTED_KEY;

    public static final int EXCHANGE_MAX_BODY_CHARS = Exchange.MAX_BODY_CHARS;

    public static final int CONVERSATION_MAX_BODY_CHARS = Conversation.MAX_BODY_CHARS;

    public static final long MIN_FLUSH_INTERVAL_MS = ChatRequest.MIN_FLUSH_INTERVAL_MS;

    private ChatFixtures() {
    }

    public static ChatBackend backend(ProviderSettings settings, RecordingChatCalls calls,
            Executor backgroundExecutor) {
        return new ChatBackend(settings, calls, backgroundExecutor, requestLog(), savedSummaries());
    }

    public static ChatBackend backend(ProviderSettings settings, Executor backgroundExecutor) {
        return new ChatBackend(settings, ChatClient::new, backgroundExecutor, requestLog(), savedSummaries());
    }

    public static ModelList parsedModels(String json) throws JSONException {
        return ModelList.parse(new JSONTokener(json).nextValue());
    }

    public static void recordSentRequest(RequestLog log, RequestKind kind, ProviderConfig config, int status) {
        Exchange exchange = new Exchange();
        exchange.method = "POST";
        exchange.status = status;
        exchange.durationMs = 1;
        log.record(kind, config, exchange, ChatReply.success("", ""), "");
    }

    public static void recordKeyedRequest(RequestLog log, RequestKind kind, ProviderConfig config) {
        Exchange exchange = new Exchange();
        exchange.method = "POST";
        exchange.requestHeaders.add("Authorization: Bearer " + config.apiKey());
        exchange.status = 200;
        exchange.durationMs = 1;
        log.record(kind, config, exchange, ChatReply.success("", ""), "");
    }

    public static void recordFailedRequest(RequestLog log, RequestKind kind, ProviderConfig config, int status,
            ChatReply reply) {
        Exchange exchange = new Exchange();
        exchange.method = "POST";
        exchange.status = status;
        exchange.durationMs = 1;
        log.record(kind, config, exchange, reply, "");
    }

    public static RequestLog requestLog() {
        return RequestLog.forContext(RuntimeEnvironment.getApplication());
    }

    public static SavedSummaries savedSummaries() {
        return SavedSummaries.forContext(RuntimeEnvironment.getApplication());
    }

    public static SharedPreferences savedSummariesPreferences() {
        return RuntimeEnvironment.getApplication()
            .getSharedPreferences(SavedSummaries.PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    public static List<RequestKind> loggedKinds() {
        List<RequestKind> kinds = new ArrayList<>();
        for (LoggedRequest entry : requestLog().entries()) {
            kinds.add(entry.kind());
        }
        return kinds;
    }

    public static ChatReply success(String text, String thinking) {
        return ChatReply.success(text, thinking);
    }

    public static ChatReply failure(ChatFailure failure, int httpStatus) {
        return ChatReply.failure(failure, httpStatus, "");
    }

    public static ChatReply hostNotFound(String host) {
        return ChatReply.hostNotFound(host);
    }

    public static ChatReply rateLimited(int httpStatus, String providerMessage, int retryAfterSeconds) {
        return ChatReply.rateLimited(httpStatus, providerMessage, retryAfterSeconds);
    }

    public static ChatReply withPartial(ChatReply reply, String partialText, String thinking) {
        return reply.withPartial(partialText, thinking);
    }

    public static ModelList models(List<String> ids) {
        return ModelList.of(ids);
    }

    public static ModelList modelFailure(ChatReply failure) {
        return ModelList.failure(failure);
    }

    public static String role(ChatMessage message) {
        return message.role;
    }

    public static String content(ChatMessage message) {
        return message.content;
    }

}
