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
package app.hxreborn.extension.deepseek.localapi.chat;

import java.util.ArrayList;
import java.util.List;

final class FakeBackend implements ChatBackend {

    static final List<ChatModel> MODELS = List.of(new ChatModel("fake-chat", false));

    private final List<FakeCall> calls = new ArrayList<>();

    private Runnable duringNextSend;

    private ChatFailure modelsFailure;

    @Override
    public List<ChatModel> models() throws ChatFailure {
        if (this.modelsFailure != null) {
            throw this.modelsFailure;
        }
        return MODELS;
    }

    @Override
    public ChatCall send(ChatRequest request, ChatSink sink) {
        FakeCall call = new FakeCall(request, sink);
        this.calls.add(call);
        Runnable action = this.duringNextSend;
        this.duringNextSend = null;
        if (action != null) {
            action.run();
        }
        return call;
    }

    void duringNextSend(Runnable action) {
        this.duringNextSend = action;
    }

    void failModels(ChatFailure failure) {
        this.modelsFailure = failure;
    }

    FakeCall call(int index) {
        return this.calls.get(index);
    }

    List<String> sentModels() {
        List<String> models = new ArrayList<>();
        for (FakeCall call : this.calls) {
            models.add(call.request.model);
        }
        return models;
    }

}
