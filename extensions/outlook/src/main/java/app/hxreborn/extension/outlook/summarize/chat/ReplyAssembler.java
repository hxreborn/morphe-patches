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

import org.json.JSONArray;
import org.json.JSONObject;

import app.hxreborn.extension.outlook.summarize.message.PlainText;

final class ReplyAssembler {

    static final int MAX_THINKING_CHARS = 64_000;

    private static final String THINK_OPEN = "<think>";

    private static final String THINK_CLOSE = "</think>";

    private static final String TEXT_PART = "text";

    private static final String FINISH_LENGTH = "length";

    private final ChatProgressListener progress;

    private final StringBuilder answer = new StringBuilder();

    private final StringBuilder thinking = new StringBuilder();

    private final StringBuilder refusal = new StringBuilder();

    private final StringBuilder pending = new StringBuilder();

    private boolean insideThink;

    private boolean answerFull;

    private String finishReason = "";

    ReplyAssembler(ChatProgressListener progress) {
        this.progress = progress;
    }

    void add(JSONObject message) {
        if (message == null) {
            return;
        }
        String reasoning = ChatClient.stringValue(message.opt("reasoning_content"));
        if (reasoning.isEmpty()) {
            reasoning = ChatClient.stringValue(message.opt("reasoning"));
        }
        appendThinking(reasoning);
        addContent(contentText(message.opt("content")));
        appendRefusal(ChatClient.stringValue(message.opt("refusal")));
    }

    void finishWith(String reason) {
        if (!reason.isEmpty()) {
            this.finishReason = reason;
        }
    }

    boolean hasFinishReason() {
        return !this.finishReason.isEmpty();
    }

    boolean isAnswerFull() {
        return this.answerFull;
    }

    ChatReply reply() {
        flushPending();
        String text = this.answer.toString().trim();
        String thoughts = this.thinking.toString().trim();
        if (!text.isEmpty()) {
            return ChatReply.success(text, thoughts);
        }
        String refused = this.refusal.toString().trim();
        if (!refused.isEmpty()) {
            return ChatReply.success(refused, thoughts);
        }
        ChatFailure failure = FINISH_LENGTH.equals(this.finishReason) ? ChatFailure.OUT_OF_TOKENS
                : ChatFailure.EMPTY_REPLY;
        return ChatReply.failure(failure).withPartial("", thoughts);
    }

    ChatReply failed(ChatReply failure) {
        flushPending();
        return failure.withPartial(this.answer.toString().trim(), this.thinking.toString().trim());
    }

    private void addContent(String delta) {
        if (delta.isEmpty() || this.answerFull) {
            return;
        }
        this.pending.append(delta);
        while (this.pending.length() > 0) {
            String tag = this.insideThink ? THINK_CLOSE : THINK_OPEN;
            int found = this.pending.indexOf(tag);
            int end = (found >= 0) ? found : this.pending.length() - partialTagLength(tag);
            if (end > 0) {
                appendClassified(this.pending.substring(0, end));
            }
            if (found < 0) {
                this.pending.delete(0, end);
                return;
            }
            this.pending.delete(0, found + tag.length());
            this.insideThink = !this.insideThink;
        }
    }

    private int partialTagLength(String tag) {
        int longest = Math.min(tag.length() - 1, this.pending.length());
        for (int length = longest; length > 0; length--) {
            if (pendingEndsWithTagPrefix(tag, length)) {
                return length;
            }
        }
        return 0;
    }

    private boolean pendingEndsWithTagPrefix(String tag, int length) {
        int start = this.pending.length() - length;
        for (int offset = 0; offset < length; offset++) {
            if (this.pending.charAt(start + offset) != tag.charAt(offset)) {
                return false;
            }
        }
        return true;
    }

    private void appendClassified(String text) {
        if (this.insideThink) {
            appendThinking(text);
        } else if (!this.answerFull) {
            appendAnswer(text);
        }
    }

    private void flushPending() {
        if (this.pending.length() == 0) {
            return;
        }
        String rest = this.pending.toString();
        this.pending.setLength(0);
        appendClassified(rest);
    }

    private void appendAnswer(String text) {
        String piece = (this.answer.length() == 0) ? withoutLeadingWhitespace(text) : text;
        if (piece.isEmpty()) {
            return;
        }
        int room = ChatClient.MAX_ANSWER_CHARS - this.answer.length();
        if (piece.length() >= room) {
            piece = PlainText.prefix(piece, room);
            this.answerFull = true;
        }
        this.answer.append(piece);
        if (this.progress != null && !piece.isEmpty()) {
            this.progress.onAnswer(piece);
        }
    }

    private void appendThinking(String text) {
        String piece = (this.thinking.length() == 0) ? withoutLeadingWhitespace(text) : text;
        int room = MAX_THINKING_CHARS - this.thinking.length();
        piece = PlainText.prefix(piece, room);
        if (piece.isEmpty()) {
            return;
        }
        this.thinking.append(piece);
        if (this.progress != null) {
            this.progress.onThinking(piece);
        }
    }

    private void appendRefusal(String text) {
        int room = ChatClient.MAX_ANSWER_CHARS - this.refusal.length();
        this.refusal.append(PlainText.prefix(text, room));
    }

    private static String contentText(Object content) {
        if (content instanceof String) {
            return (String) content;
        }
        if (!(content instanceof JSONArray)) {
            return "";
        }
        JSONArray parts = (JSONArray) content;
        StringBuilder text = new StringBuilder();
        for (int index = 0; index < parts.length(); index++) {
            JSONObject part = parts.optJSONObject(index);
            if (part != null && TEXT_PART.equals(ChatClient.stringValue(part.opt("type")))) {
                text.append(ChatClient.stringValue(part.opt(TEXT_PART)));
            }
        }
        return text.toString();
    }

    private static String withoutLeadingWhitespace(String text) {
        int start = 0;
        while (start < text.length() && Character.isWhitespace(text.charAt(start))) {
            start++;
        }
        return text.substring(start);
    }

}
