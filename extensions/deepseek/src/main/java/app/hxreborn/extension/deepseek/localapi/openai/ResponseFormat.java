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

import java.util.regex.Pattern;

import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;

final class ResponseFormat {

    private static final ResponseFormat TEXT = new ResponseFormat(null);

    private static final String OBJECT_RULE = "Answer with one JSON object and nothing else.";

    private static final String SCHEMA_RULE = "Answer with one JSON value that fits this JSON Schema "
            + "and nothing else: ";

    private static final String FENCE_RULE = "\nDo not put the JSON in a code fence.";

    private static final String TOOLS_RULE = " This does not apply to a block that calls tools.";

    private static final String FENCE = "```";

    private static final Pattern OPENING_FENCE = Pattern.compile("```[A-Za-z0-9]*\\s*");

    private final String jsonRule;

    private ResponseFormat(String jsonRule) {
        this.jsonRule = jsonRule;
    }

    static ResponseFormat parse(JSONObject json) throws ChatFailure {
        if (json.isNull("response_format")) {
            return TEXT;
        }
        JSONObject format = json.optJSONObject("response_format");
        Object type = (format != null) ? format.opt("type") : null;
        if ("text".equals(type)) {
            return TEXT;
        }
        if ("json_object".equals(type)) {
            return new ResponseFormat(OBJECT_RULE);
        }
        if ("json_schema".equals(type)) {
            return new ResponseFormat(SCHEMA_RULE + schema(format.optJSONObject("json_schema")));
        }
        throw CompletionRequestParser
            .invalid("response_format must be an object whose type is text, json_object or json_schema.");
    }

    boolean isJson() {
        return this.jsonRule != null;
    }

    String instructions(ToolOptions tools) {
        return this.jsonRule + FENCE_RULE + (tools.mayCall() ? TOOLS_RULE : "");
    }

    String withoutCodeFence(String answer) {
        String text = answer.trim();
        int firstLineEnd = text.indexOf('\n');
        if (!isJson() || firstLineEnd < 0 || !text.endsWith(FENCE)
                || !OPENING_FENCE.matcher(text.substring(0, firstLineEnd)).matches()) {
            return answer;
        }
        String fenced = text.substring(firstLineEnd + 1, text.length() - FENCE.length()).trim();
        return fenced.contains("\n" + FENCE) ? answer : fenced;
    }

    private static String schema(JSONObject jsonSchema) throws ChatFailure {
        JSONObject schema = (jsonSchema != null) ? jsonSchema.optJSONObject("schema") : null;
        String text = (schema != null) ? LeadingJsonObject.textOf(schema) : null;
        if (text == null) {
            throw CompletionRequestParser.invalid("response_format.json_schema.schema must be a JSON Schema object.");
        }
        return ToolCallBlock.withoutMarkers(text);
    }

}
