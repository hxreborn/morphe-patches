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
import java.util.Set;

import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class ChatListFilter {

    private static final ChatListFilter APP_LIST = new ChatListFilter(HiddenSessions.OF_THIS_PROCESS,
            HostCalls::listedSessionId);

    private final HiddenSessions hiddenSessions;

    private final SessionIdReader reader;

    ChatListFilter(HiddenSessions hiddenSessions, SessionIdReader reader) {
        this.hiddenSessions = hiddenSessions;
        this.reader = reader;
    }

    public static List<?> withoutLocalApiChats(List<?> sessions) {
        return APP_LIST.withoutHidden(sessions);
    }

    List<?> withoutHidden(List<?> sessions) {
        Set<String> hidden = this.hiddenSessions.ids();
        if (sessions == null || hidden.isEmpty()) {
            return sessions;
        }
        try {
            List<Object> shown = new ArrayList<>(sessions.size());
            for (Object session : sessions) {
                String sessionId = this.reader.idOf(session);
                if (sessionId == null) {
                    return sessions;
                }
                if (!hidden.contains(sessionId)) {
                    shown.add(session);
                }
            }
            return (shown.size() < sessions.size()) ? shown : sessions;
        } catch (RuntimeException | LinkageError ex) {
            Log.w(PatchSettings.LOG_TAG, "Local API could not remove its chats from the chat list", ex);
            return sessions;
        }
    }

}
