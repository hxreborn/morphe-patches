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

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatMessage;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRequest;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRole;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.chat.ReasoningChoice;

final class CompletionRequestParser {

    private static final Pattern PART_TYPE_NAME = Pattern.compile("[a-z0-9_]{1,40}");

    private CompletionRequestParser() {
    }

    static CompletionRequest parse(String body) throws ChatFailure {
        JSONObject json = parseObject(body);
        refuseSeveralChoices(json);
        ToolOptions tools = ToolOptionsParser.parse(json);
        ChatRequest chat = new ChatRequest(model(json), messages(json, tools), reasoning(json), search(json));
        return new CompletionRequest(chat, flag(json, "stream"), includeUsage(json), tools);
    }

    private static JSONObject parseObject(String body) throws ChatFailure {
        try {
            return new JSONObject(body);
        } catch (JSONException | StackOverflowError ex) {
            throw invalid("The request body must be a JSON object.");
        }
    }

    private static void refuseSeveralChoices(JSONObject json) throws ChatFailure {
        if (json.isNull("n")) {
            return;
        }
        Object count = json.opt("n");
        if (!(count instanceof Number) || ((Number) count).doubleValue() != 1) {
            throw invalid("n must be 1. Only one choice per request is supported.");
        }
    }

    private static String model(JSONObject json) throws ChatFailure {
        Object model = json.opt("model");
        if (!(model instanceof String) || ((String) model).isEmpty()) {
            throw invalid("model is required and must be a string.");
        }
        return (String) model;
    }

    private static List<ChatMessage> messages(JSONObject json, ToolOptions tools) throws ChatFailure {
        JSONArray items = json.optJSONArray("messages");
        if (items == null || items.length() == 0) {
            throw invalid("messages is required and must be a non-empty array.");
        }
        List<ChatMessage> messages = new ArrayList<>(items.length() + 1);
        ToolHistory history = new ToolHistory();
        for (int index = 0; index < items.length(); index++) {
            JSONObject item = items.optJSONObject(index);
            if (item == null) {
                throw invalid("Every entry of messages must be an object.");
            }
            ChatRole role = role(item);
            String content = content(item, role);
            String text = tools.mayCall() ? ToolCallBlock.withoutMarkers(content) : content;
            messages.add(new ChatMessage(role, withToolHistory(item, role, text, history)));
        }
        if (tools.mayCall()) {
            messages.add(new ChatMessage(ChatRole.SYSTEM, ToolPrompt.instructions(tools)));
        }
        return messages;
    }

    private static String withToolHistory(JSONObject message, ChatRole role, String text, ToolHistory history)
            throws ChatFailure {
        if (role == ChatRole.ASSISTANT) {
            return history.assistantText(message, text);
        }
        return "tool".equals(message.opt("role")) ? history.resultText(message, text) : text;
    }

    private static ChatRole role(JSONObject message) throws ChatFailure {
        Object role = message.opt("role");
        if (role instanceof String) {
            switch ((String) role) {
                case "system":
                case "developer":
                    return ChatRole.SYSTEM;
                case "user":
                    return ChatRole.USER;
                case "assistant":
                    return ChatRole.ASSISTANT;
                case "tool":
                case "function":
                    return ChatRole.TOOL;
                default:
                    break;
            }
        }
        throw invalid("The role of a message must be system, developer, user, assistant, tool or function.");
    }

    private static String content(JSONObject message, ChatRole role) throws ChatFailure {
        if (message.isNull("content") && role == ChatRole.ASSISTANT) {
            return "";
        }
        Object content = message.opt("content");
        if (content instanceof String) {
            return (String) content;
        }
        if (content instanceof JSONArray) {
            return joinTextParts((JSONArray) content);
        }
        throw invalid("The content of a message must be a string or an array of text parts.");
    }

    private static String joinTextParts(JSONArray parts) throws ChatFailure {
        StringBuilder joined = new StringBuilder();
        for (int index = 0; index < parts.length(); index++) {
            if (index > 0) {
                joined.append('\n');
            }
            joined.append(partText(parts.optJSONObject(index)));
        }
        return joined.toString();
    }

    private static String partText(JSONObject part) throws ChatFailure {
        Object type = (part != null) ? part.opt("type") : null;
        if (!(type instanceof String)) {
            throw invalid("Every content part must be an object with a type.");
        }
        if (!"text".equals(type)) {
            String name = (PART_TYPE_NAME.matcher((String) type).matches()) ? (String) type : "unknown";
            throw invalid("Content part type " + name + " is not supported. Send text parts only.");
        }
        Object text = part.opt("text");
        if (!(text instanceof String)) {
            throw invalid("A text content part needs a text string.");
        }
        return (String) text;
    }

    private static ReasoningChoice reasoning(JSONObject json) throws ChatFailure {
        if (!json.isNull("thinking")) {
            return thinking(json.optJSONObject("thinking"));
        }
        if (!json.isNull("reasoning_effort")) {
            return reasoningEffort(json.opt("reasoning_effort"));
        }
        return ReasoningChoice.MODEL_DEFAULT;
    }

    private static ReasoningChoice thinking(JSONObject thinking) throws ChatFailure {
        Object type = (thinking != null) ? thinking.opt("type") : null;
        if ("enabled".equals(type)) {
            return ReasoningChoice.ON;
        }
        if ("disabled".equals(type)) {
            return ReasoningChoice.OFF;
        }
        throw invalid("thinking must be an object whose type is enabled or disabled.");
    }

    private static ReasoningChoice reasoningEffort(Object effort) throws ChatFailure {
        if (effort instanceof String) {
            switch ((String) effort) {
                case "none":
                case "minimal":
                    return ReasoningChoice.OFF;
                case "low":
                case "medium":
                case "high":
                case "xhigh":
                case "max":
                case "ultra":
                    return ReasoningChoice.ON;
                default:
                    break;
            }
        }
        throw invalid("reasoning_effort must be none, minimal, low, medium, high, xhigh, max or ultra.");
    }

    private static boolean search(JSONObject json) throws ChatFailure {
        if (!json.isNull("web_search")) {
            return flag(json, "web_search");
        }
        return json.optJSONObject("web_search_options") != null;
    }

    private static boolean includeUsage(JSONObject json) throws ChatFailure {
        JSONObject options = json.optJSONObject("stream_options");
        return options != null && flag(options, "include_usage");
    }

    static boolean flag(JSONObject json, String name) throws ChatFailure {
        if (json.isNull(name)) {
            return false;
        }
        Object value = json.opt(name);
        if (!(value instanceof Boolean)) {
            throw invalid(name + " must be true or false.");
        }
        return (Boolean) value;
    }

    static ChatFailure invalid(String message) {
        return new ChatFailure(FailureKind.INVALID_REQUEST, message);
    }

}
