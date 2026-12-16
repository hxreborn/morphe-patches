/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.deepseek.autocontinue;

import java.util.Map;

import android.os.SystemClock;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;

@SuppressWarnings("unused")
public final class AutoContinue {

    static final String INCOMPLETE_STATUS = "INCOMPLETE";

    static final int MAX_CONTINUES_PER_REPLY = 5;

    static final long MIN_GAP_MS = 2000;

    static final int TRACKED_REPLIES = 32;

    private static final ContinueLedger LEDGER = new ContinueLedger(MAX_CONTINUES_PER_REPLY, MIN_GAP_MS,
            TRACKED_REPLIES);

    private static volatile String lastStreamSessionId;

    private AutoContinue() {
    }

    public static void streamStarted(String sessionId) {
        lastStreamSessionId = sessionId;
    }

    public static void userStopped(String sessionId) {
        if (sessionId != null && sessionId.equals(lastStreamSessionId)) {
            lastStreamSessionId = null;
        }
    }

    public static Integer latestMessageKey(Map<?, ?> messages) {
        Integer latest = null;
        for (Object key : messages.keySet()) {
            if (key instanceof Integer && (Integer) key > 0 && (latest == null || (Integer) key > latest)) {
                latest = (Integer) key;
            }
        }
        return latest;
    }

    public static boolean claimContinue(String sessionId, int messageId, String status, String incompleteMessage) {
        if (!PatchSettings.autoContinue() || sessionId == null || sessionId.isEmpty()
                || !sessionId.equals(lastStreamSessionId)) {
            return false;
        }
        String key = sessionId + ":" + messageId;
        if (!INCOMPLETE_STATUS.equals(status) || incompleteMessage == null || incompleteMessage.trim().isEmpty()) {
            LEDGER.reset(key);
            return false;
        }
        boolean allowed = LEDGER.tryContinue(key, SystemClock.elapsedRealtime());
        if (allowed) {
            Log.i(PatchSettings.LOG_TAG, "Continuing a paused reply");
        }
        return allowed;
    }

}
