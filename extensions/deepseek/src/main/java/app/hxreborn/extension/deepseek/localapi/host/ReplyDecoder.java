/*
 * Copyright © 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adapted from lllucccian/Deekseep:
 * https://github.com/lllucccian/Deekseep/commit/f6bf301f90942f982ebcd320fe562eb3fb7e8ff9
 * Commit f6bf301f90942f982ebcd320fe562eb3fb7e8ff9 (2026-08-11),
 * module/src/com/dsmod/probe/Main.java
 * Changed for this project in 2026.
 */
package app.hxreborn.extension.deepseek.localapi.host;

import org.json.JSONArray;
import org.json.JSONObject;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.chat.ChatSink;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

final class ReplyDecoder implements StreamEvents {

    static final int NO_MESSAGE_ID = -1;

    private static final String ERROR = "error";

    private final ChatSink sink;

    private final String modelType;

    private final ReplyMessage message;

    private boolean limited;

    private volatile int responseMessageId = NO_MESSAGE_ID;

    private volatile boolean done;

    ReplyDecoder(ChatSink sink, String modelType) {
        this.sink = sink;
        this.modelType = modelType;
        this.message = new ReplyMessage(sink);
    }

    @Override
    public void event(String nameOrNull, String data) {
        if (this.done) {
            return;
        }
        if (nameOrNull == null) {
            acceptDelta(data);
        } else if ("close".equals(nameOrNull)) {
            conclude();
        } else {
            JSONObject event = JsonText.objectOrNull(data);
            if (event != null) {
                acceptNamed(nameOrNull, event);
            }
        }
    }

    void end() {
        if (!this.done) {
            conclude();
        }
    }

    boolean isDone() {
        return this.done;
    }

    int responseMessageId() {
        return this.responseMessageId;
    }

    private void acceptDelta(String data) {
        if (data.trim().isEmpty()) {
            return;
        }
        JSONObject delta = JsonText.objectOrNull(data);
        if (delta == null) {
            fail(FailureKind.UPSTREAM_ERROR);
            return;
        }
        this.message.accept(delta);
        if (this.message.hasFinalStatus()) {
            conclude();
        }
    }

    private void acceptNamed(String eventName, JSONObject event) {
        switch (eventName) {
            case "ready":
                this.responseMessageId = event.optInt("response_message_id", NO_MESSAGE_ID);
                break;
            case "hint":
                JSONObject nested = event.optJSONObject("hint");
                JSONObject hint = (nested != null) ? nested : event;
                if (hint.isNull("type") || isError(hint)) {
                    refuse(hint);
                }
                break;
            case "toast":
                if (isError(event)) {
                    refuse(event);
                }
                break;
            case "update_chat_status":
                this.limited = isLimited(event);
                break;
            default:
                break;
        }
    }

    private void refuse(JSONObject notice) {
        fail(RefusalText
            .kindOf(JsonText.stringOrEmpty(notice, "finish_reason") + " " + JsonText.stringOrEmpty(notice, "content")));
    }

    private boolean isLimited(JSONObject chatStatus) {
        if (chatStatus.optJSONObject("mute") != null) {
            return true;
        }
        JSONArray quotas = chatStatus.optJSONArray("quotas");
        for (int index = 0; quotas != null && index < quotas.length(); index++) {
            JSONObject quota = quotas.optJSONObject(index);
            if (quota != null && quota.optBoolean("is_exhausted")
                    && (quota.isNull("model_type") || this.modelType.equals(quota.opt("model_type")))) {
                return true;
            }
        }
        return false;
    }

    private void conclude() {
        if (this.message.isFiltered()) {
            finish(FinishReason.CONTENT_FILTER);
        } else if (this.limited && !this.message.isAnswered()) {
            fail(FailureKind.RATE_LIMITED);
        } else {
            concludeByStatus();
        }
    }

    private void concludeByStatus() {
        switch (this.message.status()) {
            case "FINISHED":
                finish(FinishReason.STOP);
                break;
            case "INCOMPLETE":
                finish(FinishReason.LENGTH);
                break;
            default:
                fail(FailureKind.UPSTREAM_ERROR);
                break;
        }
    }

    private void finish(FinishReason reason) {
        this.done = true;
        this.sink.finished(new ChatFinish(reason, this.message.usage()));
    }

    private void fail(FailureKind kind) {
        this.done = true;
        this.sink.failed((kind == FailureKind.UPSTREAM_ERROR)
                ? new ChatFailure(kind, "DeepSeek did not complete the reply") : UpstreamFailure.of(kind));
    }

    private static boolean isError(JSONObject notice) {
        return ERROR.equals(notice.opt("type"));
    }

}
