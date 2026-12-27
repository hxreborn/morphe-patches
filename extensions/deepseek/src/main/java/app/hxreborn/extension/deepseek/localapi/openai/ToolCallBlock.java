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

import org.json.JSONArray;
import org.json.JSONObject;

final class ToolCallBlock {

    static final String START = "<<<TOOL_CALLS>>>";

    static final String END = "<<<END_TOOL_CALLS>>>";

    static final int MAX_CALLS = 16;

    private static final String NO_ARGUMENTS = "{}";

    private ToolCallBlock() {
    }

    static String withoutMarkers(String text) {
        return text.replace(START, "[TOOL_CALLS]").replace(END, "[END_TOOL_CALLS]");
    }

    static String render(List<ToolCall> calls) {
        StringBuilder json = new StringBuilder("{\"calls\":[");
        for (int index = 0; index < calls.size(); index++) {
            ToolCall call = calls.get(index);
            if (index > 0) {
                json.append(',');
            }
            json.append("{\"id\":")
                .append(JSONObject.quote(call.id))
                .append(",\"name\":")
                .append(JSONObject.quote(call.name))
                .append(",\"arguments\":")
                .append(call.argumentsJson)
                .append('}');
        }
        json.append("]}");
        return START + "\n" + withoutMarkers(json.toString()) + "\n" + END;
    }

    static List<ToolCall> parse(String block, ToolOptions options, boolean mayMissEnd) {
        LeadingJsonObject body = LeadingJsonObject.of(block.substring(START.length()));
        if (body == null || !(body.rest.startsWith(END) || (mayMissEnd && END.startsWith(body.rest)))) {
            return Collections.emptyList();
        }
        JSONArray items = body.json.optJSONArray("calls");
        if (items == null) {
            return Collections.emptyList();
        }
        int count = Math.min(items.length(), options.parallelCalls ? MAX_CALLS : 1);
        List<ToolCall> calls = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            JSONObject item = items.optJSONObject(index);
            Object name = (item != null) ? item.opt("name") : null;
            String arguments = (item != null) ? arguments(item) : null;
            if (!(name instanceof String) || !options.lists((String) name) || arguments == null) {
                return Collections.emptyList();
            }
            calls.add(new ToolCall(OpenAiId.create("call_"), (String) name, arguments));
        }
        return calls;
    }

    private static String arguments(JSONObject call) {
        if (!call.has("arguments")) {
            return NO_ARGUMENTS;
        }
        Object arguments = call.opt("arguments");
        if (arguments instanceof String) {
            return LeadingJsonObject.normalized((String) arguments);
        }
        return (arguments instanceof JSONObject) ? LeadingJsonObject.textOf((JSONObject) arguments) : null;
    }

}
