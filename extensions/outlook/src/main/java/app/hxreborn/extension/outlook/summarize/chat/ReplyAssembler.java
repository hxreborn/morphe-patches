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

    private static final String FINISH_ERROR = "error";

    private final ChatProgressListener progress;

    private final StringBuilder answer = new StringBuilder();

    private final StringBuilder thinking = new StringBuilder();

    private final StringBuilder refusal = new StringBuilder();

    private final StringBuilder pending = new StringBuilder();

    private boolean insideThink;

    private boolean answerFull;

    private boolean thinkingFull;

    private boolean refusalFull;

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

    boolean finishedWithError() {
        return FINISH_ERROR.equals(this.finishReason);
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
        this.pending.setLength(0);
        return failure.withPartial(this.answer.toString().trim(), this.thinking.toString().trim());
    }

    private void addContent(String delta) {
        if (delta.isEmpty() || this.answerFull) {
            return;
        }
        this.pending.append(delta);
        int start = 0;
        while (start < this.pending.length()) {
            String tag = this.insideThink ? THINK_CLOSE : THINK_OPEN;
            int found = this.pending.indexOf(tag, start);
            int end = (found >= 0) ? found : this.pending.length() - partialTagLength(tag, start);
            if (end > start) {
                appendClassified(this.pending.substring(start, end));
            }
            if (found < 0) {
                this.pending.delete(0, end);
                return;
            }
            start = found + tag.length();
            this.insideThink = !this.insideThink;
        }
        this.pending.setLength(0);
    }

    private int partialTagLength(String tag, int start) {
        int longest = Math.min(tag.length() - 1, this.pending.length() - start);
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
        if (this.thinkingFull) {
            return;
        }
        String whole = (this.thinking.length() == 0) ? withoutLeadingWhitespace(text) : text;
        String piece = PlainText.prefix(whole, MAX_THINKING_CHARS - this.thinking.length());
        this.thinkingFull = piece.length() < whole.length();
        if (piece.isEmpty()) {
            return;
        }
        this.thinking.append(piece);
        if (this.progress != null) {
            this.progress.onThinking(piece);
        }
    }

    private void appendRefusal(String text) {
        if (this.refusalFull) {
            return;
        }
        String piece = PlainText.prefix(text, ChatClient.MAX_ANSWER_CHARS - this.refusal.length());
        this.refusalFull = piece.length() < text.length();
        this.refusal.append(piece);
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
