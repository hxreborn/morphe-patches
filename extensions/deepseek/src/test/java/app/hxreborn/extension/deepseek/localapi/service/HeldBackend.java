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
package app.hxreborn.extension.deepseek.localapi.service;

import java.util.List;

import app.hxreborn.extension.deepseek.localapi.chat.ChatBackend;
import app.hxreborn.extension.deepseek.localapi.chat.ChatCall;
import app.hxreborn.extension.deepseek.localapi.chat.ChatModel;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRequest;
import app.hxreborn.extension.deepseek.localapi.chat.ChatSink;

final class HeldBackend implements ChatBackend {

    volatile ChatSink sink;

    volatile boolean cancelled;

    Runnable onSend = () -> {
    };

    @Override
    public List<ChatModel> models() {
        return List.of(new ChatModel("fake-chat", false));
    }

    @Override
    public ChatCall send(ChatRequest request, ChatSink opened) {
        this.sink = opened;
        this.onSend.run();
        return () -> this.cancelled = true;
    }

}
