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

import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ReasoningChoice;

final class ReasoningParser {

    private static final String THINKING_MODEL_SUFFIX = "-thinking";

    private static final List<String> FLAGS = List.of("enable_thinking", "thinking_enabled", "deep_think");

    private ReasoningParser() {
    }

    static ReasoningChoice parse(JSONObject json, String model) throws ChatFailure {
        ReasoningChoice requested = requested(json);
        return model.endsWith(THINKING_MODEL_SUFFIX) ? ReasoningChoice.MODEL_DEFAULT : requested;
    }

    private static ReasoningChoice requested(JSONObject json) throws ChatFailure {
        if (!json.isNull("thinking")) {
            return thinking(json.opt("thinking"));
        }
        for (String name : FLAGS) {
            if (!json.isNull(name)) {
                return choice(CompletionRequestParser.flag(json, name));
            }
        }
        if (!json.isNull("reasoning")) {
            JSONObject reasoning = json.optJSONObject("reasoning");
            if (reasoning == null) {
                throw CompletionRequestParser.invalid("reasoning must be an object.");
            }
            if (!reasoning.isNull("effort")) {
                return effort(reasoning.opt("effort"), "reasoning.effort");
            }
        }
        return json.isNull("reasoning_effort") ? ReasoningChoice.MODEL_DEFAULT
                : effort(json.opt("reasoning_effort"), "reasoning_effort");
    }

    private static ReasoningChoice thinking(Object thinking) throws ChatFailure {
        if (thinking instanceof Boolean) {
            return choice((Boolean) thinking);
        }
        Object type = (thinking instanceof JSONObject) ? ((JSONObject) thinking).opt("type") : null;
        if ("enabled".equals(type) || "adaptive".equals(type)) {
            return ReasoningChoice.ON;
        }
        if ("disabled".equals(type)) {
            return ReasoningChoice.OFF;
        }
        throw CompletionRequestParser
            .invalid("thinking must be true, false or an object whose type is enabled, disabled or adaptive.");
    }

    private static ReasoningChoice effort(Object effort, String name) throws ChatFailure {
        if (!(effort instanceof String)) {
            throw CompletionRequestParser.invalid(name + " must be a string.");
        }
        return choice(!"none".equals(effort) && !"minimal".equals(effort));
    }

    private static ReasoningChoice choice(boolean on) {
        return on ? ReasoningChoice.ON : ReasoningChoice.OFF;
    }

}
