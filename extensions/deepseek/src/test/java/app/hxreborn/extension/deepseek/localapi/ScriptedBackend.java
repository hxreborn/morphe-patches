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
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import org.junit.Assert;

import app.hxreborn.extension.deepseek.localapi.chat.ChatBackend;
import app.hxreborn.extension.deepseek.localapi.chat.ChatCall;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatModel;
import app.hxreborn.extension.deepseek.localapi.chat.ChatRequest;
import app.hxreborn.extension.deepseek.localapi.chat.ChatSink;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;

final class ScriptedBackend implements ChatBackend {

    private static final long CALL_DEADLINE_MS = 10_000L;

    private final BlockingQueue<ScriptedCall> calls = new LinkedBlockingQueue<>();

    private volatile ChatFailure modelsFailure;

    @Override
    public List<ChatModel> models() throws ChatFailure {
        ChatFailure failure = this.modelsFailure;
        if (failure != null) {
            throw failure;
        }
        return List.of(new ChatModel("fake-chat", false), new ChatModel("fake-reasoner", true));
    }

    @Override
    public ChatCall send(ChatRequest request, ChatSink sink) {
        ScriptedCall call = new ScriptedCall(request, sink);
        this.calls.add(call);
        return call;
    }

    void failModels(FailureKind kind) {
        this.modelsFailure = new ChatFailure(kind, "Scripted failure");
    }

    void restoreModels() {
        this.modelsFailure = null;
    }

    ScriptedCall awaitCall() throws InterruptedException {
        ScriptedCall call = pollCall(CALL_DEADLINE_MS);
        Assert.assertNotNull("No request reached the backend", call);
        return call;
    }

    ScriptedCall pollCall(long waitMs) throws InterruptedException {
        return this.calls.poll(waitMs, TimeUnit.MILLISECONDS);
    }

}
