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
package hx.gateway;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import android.os.SystemClock;

final class HostCooldowns {

    private static final long COOLDOWN_MS = 10 * 60 * 1000L;

    private static final long MIN_UNANSWERED_MS = 4000L;

    private final Map<String, Long> endsAtMs = new ConcurrentHashMap<>();

    List<String> hostsReady(String[] hosts) {
        long nowMs = SystemClock.elapsedRealtime();
        List<String> ready = new ArrayList<>();
        for (String host : hosts) {
            Long endAtMs = this.endsAtMs.get(host);
            if (endAtMs == null || nowMs >= endAtMs) {
                ready.add(host);
            }
        }
        return ready;
    }

    void start(String host) {
        this.endsAtMs.put(host, SystemClock.elapsedRealtime() + COOLDOWN_MS);
    }

    void startForUnanswered(Set<String> hosts, long waitedMs) {
        if (waitedMs < MIN_UNANSWERED_MS) {
            return;
        }
        for (String host : hosts) {
            start(host);
        }
    }

    void clear(String host) {
        this.endsAtMs.remove(host);
    }

}
