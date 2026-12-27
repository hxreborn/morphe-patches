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

import java.io.IOException;
import java.util.Locale;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class CompletionReader implements HostResponseReader {

    private static final String EVENT_STREAM = "text/event-stream";

    private static final String JSON = "application/json";

    private final WorkLimit limit;

    private final long silenceMs;

    private final ReplyDecoder decoder;

    private AnswerEnvelope refusal;

    CompletionReader(WorkLimit limit, long silenceMs, ReplyDecoder decoder) {
        this.limit = limit;
        this.silenceMs = silenceMs;
        this.decoder = decoder;
    }

    @Override
    public void read(HostResponse response) throws IOException, ChatFailure {
        DeepSeekApi.requireSuccessStatus(response);
        TimedStream body = new TimedStream(response.body(), this.limit, this.silenceMs, this.decoder);
        String contentType = contentType(response);
        if (contentType.startsWith(EVENT_STREAM)) {
            new EventStreamReader(body, this.decoder).readToEnd();
            this.decoder.end();
        } else if (contentType.startsWith(JSON)) {
            this.refusal = DeepSeekApi.envelope(body);
        } else {
            throw new ChatFailure(FailureKind.UPSTREAM_ERROR, "DeepSeek answered with an unknown content type");
        }
    }

    AnswerEnvelope refusal() {
        return this.refusal;
    }

    int responseMessageId() {
        return this.decoder.responseMessageId();
    }

    private static String contentType(HostResponse response) {
        String value = response.header("Content-Type");
        return (value != null) ? value.trim().toLowerCase(Locale.ROOT) : "";
    }

}
