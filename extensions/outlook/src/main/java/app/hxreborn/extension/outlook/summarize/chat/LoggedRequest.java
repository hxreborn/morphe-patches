/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.outlook.summarize.chat;

import org.json.JSONException;
import org.json.JSONObject;

public final class LoggedRequest {

    static final String STOPPED = "stopped";

    static final String CLOSED = "closed";

    static final String DETAILS_FIELD = "details";

    private static final String TIME_FIELD = "time";

    private static final String KIND_FIELD = "kind";

    private static final String HOST_FIELD = "host";

    private static final String MODEL_FIELD = "model";

    private static final String STATUS_FIELD = "status";

    private static final String FAILURE_FIELD = "failure";

    private static final String ENDED_FIELD = "ended";

    private static final String DURATION_FIELD = "duration_ms";

    private static final String PROMPT_TOKENS_FIELD = "prompt_tokens";

    private static final String COMPLETION_TOKENS_FIELD = "completion_tokens";

    private static final String TOTAL_TOKENS_FIELD = "total_tokens";

    private final long timeMs;

    private final RequestKind kind;

    private final String host;

    private final String model;

    private final int status;

    private final ChatFailure failure;

    private final String endedBy;

    private final long durationMs;

    private final int promptTokens;

    private final int completionTokens;

    private final int totalTokens;

    private final String details;

    LoggedRequest(long timeMs, RequestKind kind, String host, String model, int status, ChatFailure failure,
            String endedBy, long durationMs, int promptTokens, int completionTokens, int totalTokens, String details) {
        this.timeMs = timeMs;
        this.kind = kind;
        this.host = host;
        this.model = model;
        this.status = status;
        this.failure = failure;
        this.endedBy = endedBy;
        this.durationMs = durationMs;
        this.promptTokens = promptTokens;
        this.completionTokens = completionTokens;
        this.totalTokens = totalTokens;
        this.details = details;
    }

    static LoggedRequest fromJson(JSONObject json) {
        RequestKind kind;
        try {
            kind = RequestKind.valueOf(json.optString(KIND_FIELD));
        } catch (IllegalArgumentException ex) {
            return null;
        }
        String failureName = json.optString(FAILURE_FIELD);
        ChatFailure failure = null;
        if (!failureName.isEmpty()) {
            try {
                failure = ChatFailure.valueOf(failureName);
            } catch (IllegalArgumentException ex) {
                failure = ChatFailure.UNREACHABLE;
            }
        }
        return new LoggedRequest(json.optLong(TIME_FIELD), kind, json.optString(HOST_FIELD),
                json.optString(MODEL_FIELD), json.optInt(STATUS_FIELD), failure, json.optString(ENDED_FIELD),
                json.optLong(DURATION_FIELD), json.optInt(PROMPT_TOKENS_FIELD, Exchange.NOT_REPORTED),
                json.optInt(COMPLETION_TOKENS_FIELD, Exchange.NOT_REPORTED),
                json.optInt(TOTAL_TOKENS_FIELD, Exchange.NOT_REPORTED), json.optString(DETAILS_FIELD));
    }

    JSONObject toJson() throws JSONException {
        return new JSONObject().put(TIME_FIELD, this.timeMs)
            .put(KIND_FIELD, this.kind.name())
            .put(HOST_FIELD, this.host)
            .put(MODEL_FIELD, this.model)
            .put(STATUS_FIELD, this.status)
            .put(FAILURE_FIELD, (this.failure != null) ? this.failure.name() : "")
            .put(ENDED_FIELD, this.endedBy)
            .put(DURATION_FIELD, this.durationMs)
            .put(PROMPT_TOKENS_FIELD, this.promptTokens)
            .put(COMPLETION_TOKENS_FIELD, this.completionTokens)
            .put(TOTAL_TOKENS_FIELD, this.totalTokens)
            .put(DETAILS_FIELD, this.details);
    }

    public long timeMs() {
        return this.timeMs;
    }

    public RequestKind kind() {
        return this.kind;
    }

    public String host() {
        return this.host;
    }

    public String model() {
        return this.model;
    }

    public int status() {
        return this.status;
    }

    public ChatFailure failure() {
        return this.failure;
    }

    public boolean wasStopped() {
        return STOPPED.equals(this.endedBy);
    }

    public boolean wasClosed() {
        return CLOSED.equals(this.endedBy);
    }

    public long durationMs() {
        return this.durationMs;
    }

    public boolean usedTokens() {
        return this.kind.usesTokens();
    }

    public boolean hasUsage() {
        return this.totalTokens != Exchange.NOT_REPORTED || this.promptTokens != Exchange.NOT_REPORTED
                || this.completionTokens != Exchange.NOT_REPORTED;
    }

    public int promptTokens() {
        return this.promptTokens;
    }

    public int completionTokens() {
        return this.completionTokens;
    }

    public int totalTokens() {
        return this.totalTokens;
    }

    public int tokenTotal() {
        if (this.totalTokens >= 0) {
            return this.totalTokens;
        }
        return Math.max(this.promptTokens, 0) + Math.max(this.completionTokens, 0);
    }

    public String details() {
        return this.details;
    }

}
