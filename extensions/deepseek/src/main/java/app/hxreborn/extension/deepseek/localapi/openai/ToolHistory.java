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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;

final class ToolHistory {

    private final Map<String, String> toolNames = new HashMap<>();

    String assistantText(JSONObject message, String text) throws ChatFailure {
        if (message.isNull("tool_calls")) {
            return text;
        }
        JSONArray items = message.optJSONArray("tool_calls");
        if (items == null) {
            throw CompletionRequestParser.invalid("tool_calls must be an array.");
        }
        if (items.length() == 0) {
            return text;
        }
        List<ToolCall> calls = new ArrayList<>(items.length());
        for (int index = 0; index < items.length(); index++) {
            ToolCall call = call(items.optJSONObject(index));
            this.toolNames.put(call.id, call.name);
            calls.add(call);
        }
        String block = ToolCallBlock.render(calls);
        return text.isEmpty() ? block : text + "\n\n" + block;
    }

    String resultText(JSONObject message, String text) throws ChatFailure {
        Object id = message.opt("tool_call_id");
        String name = (id instanceof String) ? this.toolNames.get(id) : null;
        if (name == null) {
            throw CompletionRequestParser
                .invalid("The tool_call_id of a tool message must match an earlier assistant tool call.");
        }
        return ToolCallBlock.withoutMarkers("Result of the call " + JSONObject.quote((String) id) + " to the tool "
                + name + " as a JSON string:\n" + JSONObject.quote(text));
    }

    private static ToolCall call(JSONObject call) throws ChatFailure {
        if (call == null || !(call.isNull("type") || "function".equals(call.opt("type")))) {
            throw CompletionRequestParser.invalid("Every entry of tool_calls must be an object of the type function.");
        }
        JSONObject function = call.optJSONObject("function");
        Object id = call.opt("id");
        Object name = (function != null) ? function.opt("name") : null;
        if (!(id instanceof String) || ((String) id).isEmpty() || !ToolDefinition.isValidName(name)) {
            throw CompletionRequestParser
                .invalid("Every entry of tool_calls needs an id and a function with a valid name.");
        }
        return new ToolCall((String) id, (String) name, argumentsJson(function));
    }

    private static String argumentsJson(JSONObject function) throws ChatFailure {
        Object arguments = function.isNull("arguments") ? "" : function.opt("arguments");
        if (!(arguments instanceof String)) {
            throw CompletionRequestParser.invalid("The arguments of a tool call must be a string.");
        }
        String text = (String) arguments;
        if (text.trim().isEmpty()) {
            return "{}";
        }
        String json = LeadingJsonObject.normalized(text);
        return (json != null) ? json : JSONObject.quote(text);
    }

}
