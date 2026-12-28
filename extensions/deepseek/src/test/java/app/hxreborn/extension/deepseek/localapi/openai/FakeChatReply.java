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
package app.hxreborn.extension.deepseek.localapi.openai;

import java.util.ArrayList;
import java.util.List;

import app.hxreborn.extension.deepseek.localapi.chat.ChatEvent;
import app.hxreborn.extension.deepseek.localapi.chat.ChatReply;

final class FakeChatReply implements ChatReply {

    boolean closed;

    private final FakeClock clock;

    private final List<ChatEvent> script = new ArrayList<>();

    private final List<Long> delaysMs = new ArrayList<>();

    private int position;

    private boolean interrupted;

    FakeChatReply(FakeClock clock) {
        this.clock = clock;
    }

    FakeChatReply then(ChatEvent event) {
        return thenAfter(0L, event);
    }

    FakeChatReply thenAfter(long delayMs, ChatEvent event) {
        this.script.add(event);
        this.delaysMs.add(delayMs);
        return this;
    }

    FakeChatReply thenEmptyPolls(int count) {
        for (int index = 0; index < count; index++) {
            thenAfter(0L, null);
        }
        return this;
    }

    FakeChatReply thenInterrupt() {
        this.interrupted = true;
        return this;
    }

    @Override
    public ChatEvent poll(long timeoutMs) throws InterruptedException {
        if (this.position == this.script.size()) {
            if (this.interrupted) {
                throw new InterruptedException();
            }
            throw new AssertionError("Polled after the end of the script");
        }
        ChatEvent event = this.script.get(this.position);
        this.clock.advance((event != null) ? this.delaysMs.get(this.position) : timeoutMs);
        this.position++;
        return event;
    }

    @Override
    public void close() {
        this.closed = true;
    }

}
