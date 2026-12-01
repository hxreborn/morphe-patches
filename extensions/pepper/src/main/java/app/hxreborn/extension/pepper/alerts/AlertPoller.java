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
package app.hxreborn.extension.pepper.alerts;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import android.util.Log;

final class AlertPoller {

    static final int MAX_MATCHES_PER_ALERT = 3;

    static final int MAX_CONSECUTIVE_FAILURES = 3;

    private static final String LOG_TAG = "hxPepper";

    private AlertPoller() {
    }

    static List<AlertMatch> poll(LocalAlertStore store, DealSource source, Set<String> accountKeywords) {
        List<AlertMatch> matches = new ArrayList<>();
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
            int alertMatches = 0;
            for (Deal deal : deals) {
                currentIds.add(deal.getId());
                if (seen != null && alertMatches < MAX_MATCHES_PER_ALERT && !seen.contains(deal.getId())) {
                    matches.add(new AlertMatch(alert, deal));
                    alertMatches++;
                }
            }
            store.rememberDealIds(alert.getId(), currentIds);
        }
        return matches;
    }

}
