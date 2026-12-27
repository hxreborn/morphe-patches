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

import app.hxreborn.extension.deepseek.localapi.chat.ChatEvent;
import app.hxreborn.extension.deepseek.localapi.chat.ChatReply;

final class ObservedReply implements ChatReply {

    private static final long NO_WAIT_MS = 0L;

    private final ChatReply reply;

    private final ObservedChat chat;

    ObservedReply(ChatReply reply, ObservedChat chat) {
        this.reply = reply;
        this.chat = chat;
    }

    @Override
    public ChatEvent poll(long timeoutMs) throws InterruptedException {
        ChatEvent event = this.reply.poll(timeoutMs);
        if (event != null && event.isTerminal()) {
            this.chat.recordOutcome(event);
        }
        return event;
    }

    @Override
    public void close() {
        this.reply.close();
        recordUnreadOutcome();
    }

    private void recordUnreadOutcome() {
        try {
            ChatEvent event = poll(NO_WAIT_MS);
            while (event != null) {
                event = poll(NO_WAIT_MS);
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

}
