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

public final class ChatReply {

    final String text;

    final ChatFailure failure;

    final int httpStatus;

    final String providerMessage;

    final int retryAfterSeconds;

    final String thinking;

    final String partialText;

    final String unresolvedHost;

    private ChatReply(String text, ChatFailure failure, int httpStatus, String providerMessage, int retryAfterSeconds,
            String thinking, String partialText, String unresolvedHost) {
        this.text = text;
        this.failure = failure;
        this.httpStatus = httpStatus;
        this.providerMessage = providerMessage;
        this.retryAfterSeconds = retryAfterSeconds;
        this.thinking = thinking;
        this.partialText = partialText;
        this.unresolvedHost = unresolvedHost;
    }

    static ChatReply success(String text, String thinking) {
        return new ChatReply(text, null, 0, "", 0, thinking, "", "");
    }

    public static ChatReply failure(ChatFailure failure) {
        return new ChatReply(null, failure, 0, "", 0, "", "", "");
    }

    static ChatReply failure(ChatFailure failure, int httpStatus, String providerMessage) {
        return new ChatReply(null, failure, httpStatus, providerMessage, 0, "", "", "");
    }

    static ChatReply hostNotFound(String host) {
        return new ChatReply(null, ChatFailure.HOST_NOT_FOUND, 0, "", 0, "", "", host);
    }

    static ChatReply rateLimited(int httpStatus, String providerMessage, int retryAfterSeconds) {
        return new ChatReply(null, ChatFailure.RATE_LIMITED, httpStatus, providerMessage, retryAfterSeconds, "", "",
                "");
    }

    ChatReply withPartial(String partialText, String thinking) {
        return new ChatReply(this.text, this.failure, this.httpStatus, this.providerMessage, this.retryAfterSeconds,
                thinking, partialText, this.unresolvedHost);
    }

    public boolean isSuccess() {
        return this.failure == null;
    }

    public String text() {
        return this.text;
    }

    public ChatFailure failure() {
        return this.failure;
    }

    public int httpStatus() {
        return this.httpStatus;
    }

    public String providerMessage() {
        return this.providerMessage;
    }

    public int retryAfterSeconds() {
        return this.retryAfterSeconds;
    }

    public String thinking() {
        return this.thinking;
    }

    public String partialText() {
        return this.partialText;
    }

    public String unresolvedHost() {
        return this.unresolvedHost;
    }

}
