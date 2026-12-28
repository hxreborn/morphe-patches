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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class DeepSeekApi {

    static final String COMPLETION_PATH = "/api/v0/chat/completion";

    static final String CREATE_PATH = "/api/v0/chat_session/create";

    static final String STOP_PATH = "/api/v0/chat/stop_stream";

    static final String DELETE_PATH = "/api/v0/chat_session/delete";

    private static final int MAX_ANSWER_BYTES = 1024 * 1024;

    private static final int BUFFER_BYTES = 8 * 1024;

    private final HostSession session;

    DeepSeekApi(HostSession session) {
        this.session = session;
    }

    String createSession() throws Exception {
        AnswerEnvelope answer = post(CREATE_PATH, "{}");
        if (!answer.isSuccess()) {
            throw refusal(answer);
        }
        String sessionId = answer.createdSessionId();
        if (sessionId == null) {
            throw new ChatFailure(FailureKind.UPSTREAM_ERROR, "DeepSeek did not open a chat for the request");
        }
        return sessionId;
    }

    boolean stop(String json) throws Exception {
        return post(STOP_PATH, json).isSuccess();
    }

    boolean deleteSession(String sessionId) throws Exception {
        AnswerEnvelope answer = post(DELETE_PATH, RequestBodies.deleteSession(sessionId));
        return answer.isSuccess() || answer.isSessionGone();
    }

    static AnswerEnvelope envelope(InputStream body) throws IOException, ChatFailure {
        ByteArrayOutputStream text = new ByteArrayOutputStream();
        byte[] buffer = new byte[BUFFER_BYTES];
        int count = body.read(buffer);
        while (count != -1) {
            if (text.size() + count > MAX_ANSWER_BYTES) {
                throw new ChatFailure(FailureKind.UPSTREAM_ERROR, "DeepSeek sent an answer that is too long");
            }
            text.write(buffer, 0, count);
            count = body.read(buffer);
        }
        return AnswerEnvelope.parse(new String(text.toByteArray(), StandardCharsets.UTF_8));
    }

    static void requireSuccessStatus(HostResponse response) throws ChatFailure {
        int status = response.status();
        if (status < 200 || status > 299) {
            throw UpstreamFailure.ofHttpStatus(status);
        }
    }

    static ChatFailure refusal(AnswerEnvelope answer) {
        return UpstreamFailure.of(answer.failureKind(), answer.codes());
    }

    private AnswerEnvelope post(String path, String json) throws Exception {
        AtomicReference<AnswerEnvelope> answer = new AtomicReference<>();
        this.session.post(path, json, null, (response) -> {
            requireSuccessStatus(response);
            answer.set(envelope(response.body()));
        });
        return answer.get();
    }

}
