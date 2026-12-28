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

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.Assert;

import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFinish;
import app.hxreborn.extension.deepseek.localapi.chat.ChatSink;

final class AwaitedSink implements ChatSink {

    static final String TERMINAL = "terminal";

    private static final long LATE_TERMINAL_MS = 50L;

    final RecordingSink received = new RecordingSink();

    private final CountDownLatch ended = new CountDownLatch(1);

    private final List<String> calls;

    AwaitedSink(List<String> calls) {
        this.calls = calls;
    }

    @Override
    public synchronized void reasoning(String delta) {
        this.received.reasoning(delta);
    }

    @Override
    public synchronized void text(String delta) {
        this.received.text(delta);
    }

    @Override
    public synchronized void finished(ChatFinish finish) {
        this.calls.add(TERMINAL);
        this.received.finished(finish);
        this.ended.countDown();
    }

    @Override
    public synchronized void failed(ChatFailure failure) {
        this.calls.add(TERMINAL);
        this.received.failed(failure);
        this.ended.countDown();
    }

    RecordingSink awaitEnd() throws InterruptedException {
        Assert.assertTrue("no terminal call", this.ended.await(10, TimeUnit.SECONDS));
        Thread.sleep(LATE_TERMINAL_MS);
        synchronized (this) {
            Assert.assertEquals("work after the terminal call", TERMINAL, this.calls.get(this.calls.size() - 1));
            return this.received;
        }
    }

}
