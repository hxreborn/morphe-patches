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
package hx.gateway;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

final class LinkProfiles {

    static final long GATED_COOLDOWN_MS = 10 * 60 * 1000L;

    private final MillisClock clock;

    private final AtomicReference<LinkProfile> preferred = new AtomicReference<>(LinkProfile.ADDRESS_WITHHELD);

    private final Map<LinkProfile, Long> retryAtMs = new ConcurrentHashMap<>();

    LinkProfiles(MillisClock clock) {
        this.clock = clock;
    }

    LinkProfile preferred() {
        return this.preferred.get();
    }

    List<LinkProfile> attemptOrder() {
        LinkProfile first = this.preferred.get();
        long nowMs = this.clock.nowMillis();
        List<LinkProfile> order = new ArrayList<>();
        order.add(first);
        for (LinkProfile profile : LinkProfile.values()) {
            Long retryAt = this.retryAtMs.get(profile);
            if (profile != first && (retryAt == null || nowMs >= retryAt)) {
                order.add(profile);
            }
        }
        return order;
    }

    void recordWithheldEverywhere(List<LinkProfile> withheld) {
        long retryAt = this.clock.nowMillis() + GATED_COOLDOWN_MS;
        LinkProfile first = this.preferred.get();
        for (LinkProfile profile : withheld) {
            if (profile != first) {
                this.retryAtMs.put(profile, retryAt);
            }
        }
    }

    void recordLinks(LinkProfile issuing, List<LinkProfile> withheld) {
        long retryAt = this.clock.nowMillis() + GATED_COOLDOWN_MS;
        for (LinkProfile profile : withheld) {
            this.retryAtMs.put(profile, retryAt);
        }
        this.retryAtMs.remove(issuing);
        this.preferred.set(issuing);
    }

}
