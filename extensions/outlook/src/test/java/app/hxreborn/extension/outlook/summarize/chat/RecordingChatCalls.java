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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

import app.hxreborn.extension.outlook.summarize.provider.ProviderConfig;

public final class RecordingChatCalls implements ChatCallFactory {

    public static final String DEFAULT_ANSWER = "Default answer.";

    public final List<List<ChatMessage>> requests = new ArrayList<>();

    public final List<ProviderConfig> configs = new ArrayList<>();

    private final Deque<ChatReply> replies = new ArrayDeque<>();

    private ModelList models = ModelList.of(Collections.<String>emptyList());

    private Runnable duringNextRequest;

    private ChatProgressListener progress;

    private int cancellations;

    private int modelListRequests;

    private final Deque<TokenUsage> usages = new ArrayDeque<>();

    public void replyWith(ChatReply reply) {
        this.replies.add(reply);
    }

    public void reportUsage(TokenUsage usage) {
        this.usages.add(usage);
    }

    public void duringNextRequest(Runnable action) {
        this.duringNextRequest = action;
    }

    public void listModelsWith(ModelList list) {
        this.models = list;
    }

    public int cancellations() {
        return this.cancellations;
    }

    public int modelListRequests() {
        return this.modelListRequests;
    }

    public void sendAnswer(String delta) {
        this.progress.onAnswer(delta);
    }

    public void sendThinking(String delta) {
        this.progress.onThinking(delta);
    }

    @Override
    public ChatCall create(ProviderConfig config) {
        this.configs.add(config);
        return new ChatCall() {

            private boolean cancelled;

            @Override
            public ProviderConfig config() {
                return config;
            }

            @Override
            public ChatReply complete(List<ChatMessage> messages) {
                RecordingChatCalls.this.requests.add(messages);
                Runnable action = RecordingChatCalls.this.duringNextRequest;
                RecordingChatCalls.this.duringNextRequest = null;
                if (action != null) {
                    action.run();
                }
                if (this.cancelled) {
                    return ChatReply.failure(ChatFailure.CANCELLED);
                }
                ChatReply reply = RecordingChatCalls.this.replies.poll();
                return (reply != null) ? reply : ChatReply.success(DEFAULT_ANSWER, "");
            }

            @Override
            public ChatReply stream(List<ChatMessage> messages, ChatProgressListener progress) {
                RecordingChatCalls.this.progress = progress;
                return complete(messages);
            }

            @Override
            public ModelList listModels() {
                RecordingChatCalls.this.modelListRequests++;
                Runnable action = RecordingChatCalls.this.duringNextRequest;
                RecordingChatCalls.this.duringNextRequest = null;
                if (action != null) {
                    action.run();
                }
                if (this.cancelled) {
                    return ModelList.failure(ChatReply.failure(ChatFailure.CANCELLED));
                }
                return RecordingChatCalls.this.models;
            }

            @Override
            public void recordExchange(Exchange exchange) {
                exchange.method = "POST";
                TokenUsage usage = RecordingChatCalls.this.usages.poll();
                if (usage != null) {
                    exchange.promptTokens = usage.promptTokens();
                    exchange.completionTokens = usage.completionTokens();
                    exchange.totalTokens = usage.totalTokens();
                }
            }

            @Override
            public void cancel() {
                this.cancelled = true;
                RecordingChatCalls.this.cancellations++;
            }

        };
    }

}
