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

import org.json.JSONArray;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;

final class ToolOptionsParser {

    private static final int MAX_TOOLS = 128;

    private static final String NO_PARAMETERS = "{}";

    private ToolOptionsParser() {
    }

    static ToolOptions parse(JSONObject json) throws ChatFailure {
        refuseFunctions(json);
        List<ToolDefinition> tools = definitions(json);
        boolean parallelCalls = json.isNull("parallel_tool_calls")
                || CompletionRequestParser.flag(json, "parallel_tool_calls");
        Object choice = json.isNull("tool_choice") ? null : json.opt("tool_choice");
        if ("none".equals(choice)) {
            return ToolOptions.NO_TOOLS;
        }
        if (choice == null || "auto".equals(choice)) {
            return new ToolOptions(tools, false, null, parallelCalls);
        }
        if (tools.isEmpty()) {
            throw CompletionRequestParser.invalid("tool_choice needs at least one entry in tools.");
        }
        if ("required".equals(choice)) {
            return new ToolOptions(tools, true, null, parallelCalls);
        }
        return new ToolOptions(tools, true, chosenTool(choice, tools), parallelCalls);
    }

    private static void refuseFunctions(JSONObject json) throws ChatFailure {
        if (!json.isNull("functions") || !json.isNull("function_call")) {
            throw CompletionRequestParser
                .invalid("functions and function_call are not supported. Send tools and tool_choice instead.");
        }
    }

    private static List<ToolDefinition> definitions(JSONObject json) throws ChatFailure {
        List<ToolDefinition> tools = new ArrayList<>();
        if (json.isNull("tools")) {
            return tools;
        }
        JSONArray items = json.optJSONArray("tools");
        if (items == null) {
            throw CompletionRequestParser.invalid("tools must be an array.");
        }
        if (items.length() > MAX_TOOLS) {
            throw CompletionRequestParser.invalid("tools must not have more than " + MAX_TOOLS + " entries.");
        }
        for (int index = 0; index < items.length(); index++) {
            String position = "tools[" + index + "]";
            ToolDefinition tool = definition(items.optJSONObject(index), position);
            if (ToolOptions.contains(tools, tool.name)) {
                throw CompletionRequestParser.invalid(position + ".function.name is already used by another tool.");
            }
            tools.add(tool);
        }
        return tools;
    }

    private static ToolDefinition definition(JSONObject tool, String position) throws ChatFailure {
        if (tool == null || !"function".equals(tool.opt("type"))) {
            throw CompletionRequestParser.invalid(position + " must be an object of the type function.");
        }
        JSONObject function = tool.optJSONObject("function");
        if (function == null) {
            throw CompletionRequestParser.invalid(position + ".function must be an object.");
        }
        Object name = function.opt("name");
        if (!ToolDefinition.isValidName(name)) {
            throw CompletionRequestParser.invalid(position
                    + ".function.name must have 1 to 64 characters: letters, digits, underscore, dot or hyphen.");
        }
        return new ToolDefinition((String) name, description(function, position), parameters(function, position));
    }

    private static String description(JSONObject function, String position) throws ChatFailure {
        if (function.isNull("description")) {
            return "";
        }
        Object description = function.opt("description");
        if (!(description instanceof String)) {
            throw CompletionRequestParser.invalid(position + ".function.description must be a string.");
        }
        return (String) description;
    }

    private static String parameters(JSONObject function, String position) throws ChatFailure {
        if (function.isNull("parameters")) {
            return NO_PARAMETERS;
        }
        JSONObject parameters = function.optJSONObject("parameters");
        String json = (parameters != null) ? LeadingJsonObject.textOf(parameters) : null;
        if (json == null) {
            throw CompletionRequestParser.invalid(position + ".function.parameters must be a JSON Schema object.");
        }
        return json;
    }

    private static String chosenTool(Object choice, List<ToolDefinition> tools) throws ChatFailure {
        JSONObject tool = (choice instanceof JSONObject) ? (JSONObject) choice : null;
        JSONObject function = (tool != null && "function".equals(tool.opt("type"))) ? tool.optJSONObject("function")
                : null;
        Object name = (function != null) ? function.opt("name") : null;
        if (!(name instanceof String)) {
            throw CompletionRequestParser
                .invalid("tool_choice must be none, auto, required or an object that names one function.");
        }
        if (!ToolOptions.contains(tools, (String) name)) {
            throw CompletionRequestParser.invalid("tool_choice names a function that is not in tools.");
        }
        return (String) name;
    }

}
