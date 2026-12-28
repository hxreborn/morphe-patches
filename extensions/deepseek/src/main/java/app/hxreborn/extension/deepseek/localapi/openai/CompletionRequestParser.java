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
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatMessage;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRequest;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRole;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class CompletionRequestParser {

    private static final int MAX_STOP_TEXTS = 4;

    private static final Pattern PART_TYPE_NAME = Pattern.compile("[a-z0-9_]{1,40}");

    private CompletionRequestParser() {
    }

    static CompletionRequest parse(String body) throws ChatFailure {
        JSONObject json = parseObject(body);
        refuseSeveralChoices(json);
        ToolOptions tools = ToolOptionsParser.parse(json);
        ResponseFormat format = ResponseFormat.parse(json);
        String model = model(json);
        ChatRequest chat = new ChatRequest(model, messages(json, tools, format), ReasoningParser.parse(json, model),
                search(json));
        return new CompletionRequest(chat, flag(json, "stream"), includeUsage(json), tools, stopTexts(json), format);
    }

    private static JSONObject parseObject(String body) throws ChatFailure {
        LeadingJsonObject object = LeadingJsonObject.of(body);
        if (object == null || !object.rest.isEmpty()) {
            throw invalid("The request body must be one JSON object with nothing after it.");
        }
        return object.json;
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

    private static List<ChatMessage> messages(JSONObject json, ToolOptions tools, ResponseFormat format)
            throws ChatFailure {
        JSONArray items = json.optJSONArray("messages");
        if (items == null || items.length() == 0) {
            throw invalid("messages is required and must be a non-empty array.");
        }
        List<ChatMessage> messages = new ArrayList<>(items.length() + 2);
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
        if (format.isJson()) {
            messages.add(new ChatMessage(ChatRole.SYSTEM, format.instructions(tools)));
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
            return joinTextParts((JSONArray) content, role);
        }
        throw invalid("The content of a message must be a string or an array of text parts.");
    }

    private static String joinTextParts(JSONArray parts, ChatRole role) throws ChatFailure {
        StringBuilder joined = new StringBuilder();
        for (int index = 0; index < parts.length(); index++) {
            if (index > 0) {
                joined.append('\n');
            }
            joined.append(partText(parts.optJSONObject(index), role));
        }
        return joined.toString();
    }

    private static String partText(JSONObject part, ChatRole role) throws ChatFailure {
        Object type = (part != null) ? part.opt("type") : null;
        if (!(type instanceof String)) {
            throw invalid("Every content part must be an object with a type.");
        }
        switch ((String) type) {
            case "text":
                return partText(part, "text");
            case "refusal":
                if (role == ChatRole.ASSISTANT) {
                    return partText(part, "refusal");
                }
                break;
            case "image_url":
            case "input_image":
            case "image":
                throw invalid("Content part type " + type
                        + " is not supported. This server cannot pass images on to DeepSeek. Send text only.");
            default:
                break;
        }
        String name = (PART_TYPE_NAME.matcher((String) type).matches()) ? (String) type : "unknown";
        throw invalid("Content part type " + name + " is not supported. Send text parts only.");
    }

    private static String partText(JSONObject part, String field) throws ChatFailure {
        Object text = part.opt(field);
        if (!(text instanceof String)) {
            throw invalid("A content part of the type " + field + " needs a " + field + " string.");
        }
        return (String) text;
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

    private static List<String> stopTexts(JSONObject json) throws ChatFailure {
        if (json.isNull("stop")) {
            return Collections.emptyList();
        }
        JSONArray items = json.optJSONArray("stop");
        if (items == null) {
            items = new JSONArray().put(json.opt("stop"));
        }
        List<String> stopTexts = new ArrayList<>(MAX_STOP_TEXTS);
        for (int index = 0; index < items.length(); index++) {
            Object text = items.opt(index);
            if (index == MAX_STOP_TEXTS || !(text instanceof String) || ((String) text).isEmpty()) {
                throw invalid("stop must be a non-empty string or an array of up to " + MAX_STOP_TEXTS
                        + " non-empty strings.");
            }
            stopTexts.add((String) text);
        }
        return stopTexts;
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
