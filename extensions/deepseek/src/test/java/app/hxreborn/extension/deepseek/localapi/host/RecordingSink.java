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

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.chat.ChatSink;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.chat.FinishReason;

final class RecordingSink implements ChatSink {

    final List<String> deltas = new ArrayList<>();

    ChatFinish finish;

    ChatFailure failure;

    private int terminalCalls;

    @Override
    public void reasoning(String delta) {
        record("reasoning", delta);
    }

    @Override
    public void text(String delta) {
        record("text", delta);
    }

    @Override
    public void finished(ChatFinish chatFinish) {
        this.terminalCalls++;
        this.finish = chatFinish;
    }

    @Override
    public void failed(ChatFailure chatFailure) {
        this.terminalCalls++;
        this.failure = chatFailure;
    }

    void assertDeltas(String... expected) {
        Assert.assertEquals(List.of(expected), this.deltas);
    }

    void assertFinished(FinishReason reason) {
        Assert.assertEquals(1, this.terminalCalls);
        Assert.assertNotNull(this.finish);
        Assert.assertEquals(reason, this.finish.reason);
    }

    void assertFailed(FailureKind kind) {
        Assert.assertEquals(1, this.terminalCalls);
        Assert.assertNotNull(this.failure);
        Assert.assertEquals(kind, this.failure.kind);
    }

    void assertRunning() {
        Assert.assertEquals(0, this.terminalCalls);
    }

    private void record(String channel, String delta) {
        Assert.assertEquals("a delta after the terminal call", 0, this.terminalCalls);
        Assert.assertFalse("an empty delta", delta.isEmpty());
        this.deltas.add(channel + ":" + delta);
    }

}
