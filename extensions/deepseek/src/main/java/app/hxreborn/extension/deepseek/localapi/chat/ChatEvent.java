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

public final class ChatEvent {

    public final ChatEventKind kind;

    public final String text;

    public final ChatFinish finish;

    public final ChatFailure failure;

    private ChatEvent(ChatEventKind kind, String text, ChatFinish finish, ChatFailure failure) {
        this.kind = kind;
        this.text = text;
        this.finish = finish;
        this.failure = failure;
    }

    public static ChatEvent reasoning(String delta) {
        return new ChatEvent(ChatEventKind.REASONING, delta, null, null);
    }

    public static ChatEvent text(String delta) {
        return new ChatEvent(ChatEventKind.TEXT, delta, null, null);
    }

    public static ChatEvent finished(ChatFinish finish) {
        return new ChatEvent(ChatEventKind.FINISHED, null, finish, null);
    }

    public static ChatEvent failed(ChatFailure failure) {
        return new ChatEvent(ChatEventKind.FAILED, null, null, failure);
    }

    public boolean isTerminal() {
        return this.kind == ChatEventKind.FINISHED || this.kind == ChatEventKind.FAILED;
    }

}
