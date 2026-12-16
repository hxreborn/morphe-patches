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

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

final class ContinueLedger {

    private final int maxContinues;

    private final long minGapMs;

    private final int capacity;

    private final Map<String, ContinueEntry> entries = new LinkedHashMap<>();

    ContinueLedger(int maxContinues, long minGapMs, int capacity) {
        this.maxContinues = maxContinues;
        this.minGapMs = minGapMs;
        this.capacity = capacity;
    }

    synchronized boolean tryContinue(String key, long nowMs) {
        ContinueEntry entry = this.entries.get(key);
        if (entry == null) {
            entry = new ContinueEntry();
            this.entries.put(key, entry);
            forgetOldestBeyondCapacity();
        }
        if (entry.count() >= this.maxContinues) {
            return false;
        }
        if (entry.count() > 0 && nowMs - entry.lastContinueMs() < this.minGapMs) {
            return false;
        }
        entry.record(nowMs);
        return true;
    }

    synchronized void reset(String key) {
        this.entries.remove(key);
    }

    private void forgetOldestBeyondCapacity() {
        Iterator<String> oldest = this.entries.keySet().iterator();
        while (this.entries.size() > this.capacity) {
            oldest.next();
            oldest.remove();
        }
    }

}
