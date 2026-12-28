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
package app.hxreborn.extension.deepseek.localapi.mock;

import org.json.JSONObject;

final class AnswerStream {

    private static final String START = "event: ready\n"
            + "data: {\"request_message_id\":1,\"response_message_id\":2,\"model_type\":\"default\"}\n\n"
            + "event: update_session\ndata: {\"updated_at\":1798391326.382268}\n\n";

    private static final String ROOT_BEFORE_TEXT = "data: {\"v\":{\"response\":{\"message_id\":2,\"parent_id\":1,"
            + "\"model\":\"\",\"role\":\"ASSISTANT\",\"thinking_enabled\":false,\"status\":\"WIP\","
            + "\"incomplete_message\":null,\"accumulated_token_usage\":0,\"fragments\":[{\"id\":2,"
            + "\"type\":\"RESPONSE\",\"content\":";

    private static final String ROOT_AFTER_TEXT = ",\"references\":[],\"stage_id\":1}],"
            + "\"conversation_mode\":\"DEFAULT\",\"has_pending_fragment\":false,\"auto_continue\":false}}}\n\n";

    private static final String USAGE = "{\"p\":\"accumulated_token_usage\",\"v\":111},"
            + "{\"p\":\"usage_breakdown\",\"v\":{\"title\":\"Quota used\",\"sections\":[{\"items\":["
            + "{\"title\":\"Input\",\"quantity\":\"67 tokens\"},{\"title\":\"Output\",\"quantity\":\"44 tokens\"}]}]}}";

    private static final String END = "event: update_session\ndata: {\"updated_at\":1798391327.102128}\n\n"
            + "event: title\ndata: {\"content\":\"Mock\"}\n\n"
            + "event: close\ndata: {\"click_behavior\":\"none\",\"auto_resume\":false}\n\n";

    private AnswerStream() {
    }

    static String finished(String text, int deltaChars) {
        return of(text, deltaChars, "FINISHED");
    }

    static String cut(String text, int deltaChars) {
        return of(text, deltaChars, "INCOMPLETE");
    }

    private static String of(String text, int deltaChars, String status) {
        StringBuilder stream = new StringBuilder(START);
        String patchTarget = "\"p\":\"response/fragments/-1/content\",\"o\":\"APPEND\",";
        for (int start = 0; start < text.length(); start += deltaChars) {
            String delta = JSONObject.quote(text.substring(start, Math.min(text.length(), start + deltaChars)));
            if (start == 0) {
                stream.append(ROOT_BEFORE_TEXT).append(delta).append(ROOT_AFTER_TEXT);
            } else {
                stream.append("data: {").append(patchTarget).append("\"v\":").append(delta).append("}\n\n");
                patchTarget = "";
            }
        }
        return stream.append("data: {\"p\":\"response\",\"o\":\"BATCH\",\"v\":[{\"p\":\"quasi_status\",\"v\":\"")
            .append(status)
            .append("\"},")
            .append(USAGE)
            .append("]}\n\ndata: {\"p\":\"response/status\",\"o\":\"SET\",\"v\":\"")
            .append(status)
            .append("\"}\n\n")
            .append(END)
            .toString();
    }

}
