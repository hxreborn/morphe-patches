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

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import android.os.SystemClock;

import app.hxreborn.extension.deepseek.localapi.chat.ChatClock;

final class HiddenSessions {

    static final HiddenSessions OF_THIS_PROCESS = new HiddenSessions(SystemClock::elapsedRealtime);

    private static final long HIDDEN_AFTER_DELETE_MS = 60_000L;

    private static final long NO_END = Long.MAX_VALUE;

    private final ChatClock clock;

    private final Map<String, Long> hiddenUntilMs = new HashMap<>();

    HiddenSessions(ChatClock clock) {
        this.clock = clock;
    }

    synchronized void hide(String sessionId) {
        this.hiddenUntilMs.put(sessionId, NO_END);
    }

    synchronized void showLater(String sessionId) {
        removeExpired();
        this.hiddenUntilMs.put(sessionId, this.clock.nowMs() + HIDDEN_AFTER_DELETE_MS);
    }

    synchronized Set<String> ids() {
        if (this.hiddenUntilMs.isEmpty()) {
            return Collections.emptySet();
        }
        removeExpired();
        return new HashSet<>(this.hiddenUntilMs.keySet());
    }

    private void removeExpired() {
        long nowMs = this.clock.nowMs();
        Iterator<Long> ends = this.hiddenUntilMs.values().iterator();
        while (ends.hasNext()) {
            if (ends.next() <= nowMs) {
                ends.remove();
            }
        }
    }

}
