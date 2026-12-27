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
package app.hxreborn.extension.deepseek.localapi.host;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.chat.ChatSink;

final class HeldOutcome implements ChatSink {

    private final ChatSink sink;

    private ChatFinish finish;

    private ChatFailure failure;

    HeldOutcome(ChatSink sink) {
        this.sink = sink;
    }

    @Override
    public void reasoning(String delta) {
        this.sink.reasoning(delta);
    }

    @Override
    public void text(String delta) {
        this.sink.text(delta);
    }

    @Override
    public void finished(ChatFinish chatFinish) {
        if (!isDecided()) {
            this.finish = chatFinish;
        }
    }

    @Override
    public void failed(ChatFailure chatFailure) {
        if (!isDecided()) {
            this.failure = chatFailure;
        }
    }

    boolean isFinished() {
        return this.finish != null;
    }

    ChatFailure failure() {
        return this.failure;
    }

    void deliver() {
        if (this.finish != null) {
            this.sink.finished(this.finish);
        } else {
            this.sink.failed(this.failure);
        }
    }

    private boolean isDecided() {
        return this.finish != null || this.failure != null;
    }

}
