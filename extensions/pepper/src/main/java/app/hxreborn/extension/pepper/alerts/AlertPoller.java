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
package app.hxreborn.extension.pepper.alerts;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import android.util.Log;

final class AlertPoller {

    static final int MAX_INDIVIDUAL_DEALS = 3;

    static final int MAX_CONSECUTIVE_FAILURES = 3;

    private static final String LOG_TAG = "hxPepper";

    private AlertPoller() {
    }

    static void poll(LocalAlertStore store, DealSource source, Set<String> accountKeywords, AlertAnnouncer announcer) {
        int consecutiveFailures = 0;
        for (LocalAlert alert : store.alerts()) {
            if (accountKeywords.contains(alert.normalizedKeyword())) {
                continue;
            }
            List<Deal> deals;
            try {
                deals = source.search(alert);
                consecutiveFailures = 0;
            } catch (IOException ex) {
                Log.w(LOG_TAG, "Deal search failed for a local alert", ex);
                if (++consecutiveFailures >= MAX_CONSECUTIVE_FAILURES) {
                    break;
                }
                continue;
            }
            Set<String> seen = store.seenDealIds(alert.getId());
            List<String> currentIds = new ArrayList<>(deals.size());
            List<Deal> newDeals = new ArrayList<>();
            for (Deal deal : deals) {
                currentIds.add(deal.getId());
                if (seen != null && !seen.contains(deal.getId())) {
                    newDeals.add(deal);
                }
            }
            int individualCount = Math.min(newDeals.size(), MAX_INDIVIDUAL_DEALS);
            if (newDeals.isEmpty() || announcer.announce(alert, newDeals.subList(0, individualCount),
                    newDeals.subList(individualCount, newDeals.size()))) {
                store.rememberDealIds(alert.getId(), currentIds);
            }
        }
    }

}
