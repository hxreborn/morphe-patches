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
package app.hxreborn.extension.deepseek.localapi.host;

import org.json.JSONException;
import org.json.JSONStringer;

final class RequestBodies {

    private static final String SESSION_ID = "chat_session_id";

    private static final String CLIENT_STREAM_ID = "client_stream_id";

    private final String sessionId;

    private final String clientStreamId;

    RequestBodies(String sessionId, String clientStreamId) {
        this.sessionId = sessionId;
        this.clientStreamId = clientStreamId;
    }

    String completion(String prompt, ModelChoice model, boolean search, String deviceId) {
        try {
            return new JSONStringer().object()
                .key(SESSION_ID)
                .value(this.sessionId)
                .key("parent_message_id")
                .value(null)
                .key("prompt")
                .value(prompt)
                .key("ref_file_ids")
                .array()
                .endArray()
                .key("thinking_enabled")
                .value(model.thinking)
                .key("search_enabled")
                .value(search && model.searchAllowed)
                .key("audio_id")
                .value(null)
                .key("preempt")
                .value(false)
                .key("model_type")
                .value(model.modelType)
                .key("action")
                .value(null)
                .key(CLIENT_STREAM_ID)
                .value(this.clientStreamId)
                .key("shumei_device_id")
                .value(deviceId)
                .endObject()
                .toString();
        } catch (JSONException ex) {
            throw new IllegalStateException("Cannot write the completion body");
        }
    }

    String stopMessage(int messageId) {
        return stop("message_id", messageId);
    }

    String stopClientStream() {
        return stop(CLIENT_STREAM_ID, this.clientStreamId);
    }

    private String stop(String replyKey, Object reply) {
        try {
            return new JSONStringer().object()
                .key(SESSION_ID)
                .value(this.sessionId)
                .key(replyKey)
                .value(reply)
                .endObject()
                .toString();
        } catch (JSONException ex) {
            throw new IllegalStateException("Cannot write the stop body", ex);
        }
    }

    static String deleteSession(String sessionId) {
        try {
            return new JSONStringer().object()
                .key(SESSION_ID)
                .value(sessionId)
                .key("chat_session_ids")
                .value(null)
                .endObject()
                .toString();
        } catch (JSONException ex) {
            throw new IllegalStateException("Cannot write the delete body", ex);
        }
    }

}
