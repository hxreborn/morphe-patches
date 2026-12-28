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
package app.hxreborn.extension.deepseek.localapi;

import java.util.List;

import app.hxreborn.extension.deepseek.localapi.chat.ChatEvent;
import app.hxreborn.extension.deepseek.localapi.chat.ChatEventKind;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatModel;
import app.hxreborn.extension.deepseek.localapi.chat.ChatReply;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRequest;
import app.hxreborn.extension.deepseek.localapi.chat.ChatService;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class ObservedChat implements ChatService {

    private final ChatService chat;

    private volatile FailureKind lastFailure;

    ObservedChat(ChatService chat) {
        this.chat = chat;
    }

    @Override
    public List<ChatModel> models() throws ChatFailure {
        try {
            List<ChatModel> models = this.chat.models();
            this.lastFailure = null;
            return models;
        } catch (ChatFailure ex) {
            recordFailure(ex.kind);
            throw ex;
        }
    }

    @Override
    public ChatReply open(ChatRequest request) {
        return new ObservedReply(this.chat.open(request), this);
    }

    FailureKind lastFailure() {
        return this.lastFailure;
    }

    void recordOutcome(ChatEvent event) {
        if (event.kind == ChatEventKind.FAILED) {
            recordFailure(event.failure.kind);
        } else {
            this.lastFailure = null;
        }
    }

    private void recordFailure(FailureKind kind) {
        switch (kind) {
            case INVALID_REQUEST:
            case UNKNOWN_MODEL:
            case QUEUE_FULL:
            case CANCELLED:
                break;
            case VERIFICATION_NEEDED:
                this.lastFailure = null;
                break;
            default:
                this.lastFailure = kind;
                break;
        }
    }

}
