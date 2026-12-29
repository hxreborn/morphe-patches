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
package app.hxreborn.extension.deepseek.chat.exportmarkdown;

import java.util.ArrayList;
import java.util.List;

public final class ChatSnapshot {

    private ChatSnapshot() {
    }

    public static List<ExportedMessage> of(Object session) {
        return read(HostChat.messages(session), new HostChat());
    }

    static List<ExportedMessage> read(List<?> messages, MessageSource source) {
        List<ExportedMessage> snapshot = new ArrayList<>();
        if (messages == null) {
            return snapshot;
        }
        for (Object message : messages) {
            if (message == null) {
                continue;
            }
            MessageState state = MessageState.fromStatus(source.status(message));
            String text = (state == MessageState.FILTERED) ? null : source.text(message);
            snapshot.add(new ExportedMessage(source.fromUser(message), state, (text != null) ? text : ""));
        }
        return snapshot;
    }

}
