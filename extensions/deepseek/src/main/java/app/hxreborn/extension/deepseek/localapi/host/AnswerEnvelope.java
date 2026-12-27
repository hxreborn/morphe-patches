/*
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from lllucccian/Deekseep:
 * https://github.com/lllucccian/Deekseep/commit/f6bf301f90942f982ebcd320fe562eb3fb7e8ff9
 * Commit f6bf301f90942f982ebcd320fe562eb3fb7e8ff9 (2026-08-11),
 * module/src/com/dsmod/probe/Main.java
 * Changed for this project in 2026.
 */
package app.hxreborn.extension.deepseek.localapi.host;

import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class AnswerEnvelope {

    private static final int SUCCESS = 0;

    private static final int UNREADABLE = -1;

    private static final int SESSION_GONE = 1;

    private final int code;

    private final int bizCode;

    private final String serverText;

    private final JSONObject bizData;

    private AnswerEnvelope(int code, int bizCode, String serverText, JSONObject bizData) {
        this.code = code;
        this.bizCode = bizCode;
        this.serverText = serverText;
        this.bizData = bizData;
    }

    static AnswerEnvelope parse(String body) throws ChatFailure {
        JSONObject envelope = JsonText.objectOrNull(body);
        if (envelope == null || envelope.isNull("code")) {
            throw new ChatFailure(FailureKind.UPSTREAM_ERROR, "DeepSeek sent an answer that cannot be read");
        }
        int code = envelope.optInt("code", UNREADABLE);
        String message = JsonText.stringOrEmpty(envelope, "msg");
        JSONObject data = envelope.optJSONObject("data");
        if (data == null) {
            return new AnswerEnvelope(code, SUCCESS, message, null);
        }
        int bizCode = data.isNull("biz_code") ? SUCCESS : data.optInt("biz_code", UNREADABLE);
        String bizMessage = JsonText.stringOrEmpty(data, "biz_msg");
        return new AnswerEnvelope(code, bizCode, bizMessage.isEmpty() ? message : bizMessage,
                data.optJSONObject("biz_data"));
    }

    boolean isSuccess() {
        return this.code == SUCCESS && this.bizCode == SUCCESS;
    }

    String createdSessionId() {
        JSONObject session = (this.bizData != null) ? this.bizData.optJSONObject("chat_session") : null;
        String id = (session != null) ? JsonText.stringOrEmpty(session, "id") : "";
        return (id.isEmpty() || "null".equals(id)) ? null : id;
    }

    boolean isProofOfWorkRefused() {
        switch (this.code) {
            case 40006:
            case 40007:
            case 40300:
            case 40301:
                return true;
            default:
                return false;
        }
    }

    boolean isSessionGone() {
        if (isSuccess()) {
            return false;
        }
        if (kindOfCodes() != null) {
            return this.bizCode == SESSION_GONE;
        }
        return RefusalText.namesMissingSession(this.serverText);
    }

    String codes() {
        String codes = "DeepSeek code " + this.code;
        return (this.bizCode != SUCCESS) ? codes + ", biz code " + this.bizCode : codes;
    }

    FailureKind failureKind() {
        FailureKind kind = kindOfCodes();
        return (kind != null) ? kind : RefusalText.kindOf(this.serverText);
    }

    private FailureKind kindOfCodes() {
        FailureKind kind = kindOfCode();
        return (kind != null) ? kind : kindOfBizCode();
    }

    private FailureKind kindOfCode() {
        if (isProofOfWorkRefused()) {
            return FailureKind.UPSTREAM_ERROR;
        }
        switch (this.code) {
            case 40002:
            case 40003:
                return FailureKind.SIGNED_OUT;
            case 40005:
                return FailureKind.UNAVAILABLE;
            case 40029:
                return FailureKind.RATE_LIMITED;
            case 40303:
            case 40304:
            case 40305:
            case 40306:
                return FailureKind.VERIFICATION_NEEDED;
            default:
                return null;
        }
    }

    private FailureKind kindOfBizCode() {
        switch (this.bizCode) {
            case SESSION_GONE:
            case 3:
                return FailureKind.UPSTREAM_ERROR;
            case 2:
            case 6:
                return FailureKind.INVALID_REQUEST;
            case 5:
            case 29:
                return FailureKind.RATE_LIMITED;
            case 11:
            case 24:
            case 25:
                return FailureKind.UPSTREAM_BUSY;
            default:
                return null;
        }
    }

}
