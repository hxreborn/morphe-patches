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

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.chat.ChatUsage;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

final class CompletionJson {

    private final String id;

    private final long createdSeconds;

    private final String model;

    CompletionJson(String id, long createdSeconds, String model) {
        this.id = id;
        this.createdSeconds = createdSeconds;
        this.model = model;
    }

    static boolean isKnown(ChatUsage usage) {
        return usage != null && usage.promptTokens != ChatUsage.UNKNOWN && usage.completionTokens != ChatUsage.UNKNOWN
                && usage.totalTokens != ChatUsage.UNKNOWN;
    }

    static JSONObject usage(ChatUsage usage) {
        return new JsonFields().with("prompt_tokens", usage.promptTokens)
            .with("completion_tokens", usage.completionTokens)
            .with("total_tokens", usage.totalTokens)
            .json();
    }

    static String finishReason(FinishReason reason, List<ToolCall> calls) {
        if (!calls.isEmpty()) {
            return "tool_calls";
        }
        switch (reason) {
            case LENGTH:
                return "length";
            case CONTENT_FILTER:
                return "content_filter";
            case STOP:
            default:
                return "stop";
        }
    }

    static JsonFields toolCall(ToolCall call) {
        JSONObject function = new JsonFields().with("name", call.name).with("arguments", call.argumentsJson).json();
        return new JsonFields().with("id", call.id).with("type", "function").with("function", function);
    }

    String completion(String reasoning, String content, List<ToolCall> calls, ChatFinish finish) {
        boolean onlyCalls = !calls.isEmpty() && content.trim().isEmpty();
        JsonFields message = new JsonFields().with("role", "assistant")
            .with("content", onlyCalls ? JSONObject.NULL : content);
        if (!reasoning.isEmpty()) {
            message.with("reasoning_content", reasoning);
        }
        if (!calls.isEmpty()) {
            JSONArray items = new JSONArray();
            for (ToolCall call : calls) {
                items.put(toolCall(call).json());
            }
            message.with("tool_calls", items);
        }
        JSONArray choices = new JSONArray().put(choice("message", message.json(), finishReason(finish.reason, calls)));
        JsonFields completion = envelope("chat.completion", choices);
        if (isKnown(finish.usage)) {
            completion.with("usage", usage(finish.usage));
        }
        return completion.json().toString();
    }

    JsonFields chunk(JSONObject delta, Object finishReason) {
        return envelope("chat.completion.chunk", new JSONArray().put(choice("delta", delta, finishReason)));
    }

    JsonFields usageChunk(ChatUsage usage) {
        return envelope("chat.completion.chunk", new JSONArray()).with("usage", usage(usage));
    }

    private JsonFields envelope(String object, JSONArray choices) {
        return new JsonFields().with("id", this.id)
            .with("object", object)
            .with("created", this.createdSeconds)
            .with("model", this.model)
            .with("choices", choices);
    }

    private static JSONObject choice(String textField, JSONObject text, Object finishReason) {
        return new JsonFields().with("index", 0)
            .with(textField, text)
            .with("logprobs", JSONObject.NULL)
            .with("finish_reason", finishReason)
            .json();
    }

}
