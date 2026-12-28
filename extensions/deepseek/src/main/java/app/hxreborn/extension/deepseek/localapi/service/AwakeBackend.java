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

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.hxreborn.extension.deepseek.localapi.chat.ChatBackend;
import app.hxreborn.extension.deepseek.localapi.chat.ChatCall;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatModel;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRequest;
import app.hxreborn.extension.deepseek.localapi.chat.ChatSink;

final class AwakeBackend implements ChatBackend {

    private final ChatBackend backend;

    private final RequestLocks locks;

    private final Set<Object> unfinished = Collections.newSetFromMap(new ConcurrentHashMap<>());

    AwakeBackend(ChatBackend backend, RequestLocks locks) {
        this.backend = backend;
        this.locks = locks;
    }

    @Override
    public List<ChatModel> models() throws ChatFailure {
        return this.backend.models();
    }

    @Override
    public ChatCall send(ChatRequest request, ChatSink sink) {
        RequestLock lock = this.locks.acquire();
        Object entry = new Object();
        this.unfinished.add(entry);
        RequestLock untilFinished = () -> {
            if (this.unfinished.remove(entry)) {
                lock.release();
            }
        };
        ChatCall call = null;
        try {
            call = this.backend.send(request, new AwakeSink(sink, untilFinished));
        } finally {
            if (call == null) {
                untilFinished.release();
            }
        }
        return call;
    }

    boolean hasUnfinishedRequests() {
        return !this.unfinished.isEmpty();
    }

}
