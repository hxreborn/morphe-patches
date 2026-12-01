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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

@RunWith(RobolectricTestRunner.class)
public final class AlertPollerTest {

    private static final Set<String> NO_ACCOUNT_ALERTS = Collections.emptySet();

    private LocalAlertStore store;

    private LocalAlert alert;

    @Before
    public void saveAlert() {
        this.store = new LocalAlertStore(RuntimeEnvironment.getApplication());
        this.alert = this.store.add(new LocalAlert("alert-1", "ps5", null, null, 0));
    }

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication().getSharedPreferences("morphe_pepper_alerts", 0).edit().clear().commit();
    }

    @Test
    public void firstRunRecordsDealsWithoutMatching() {
        StubSource source = new StubSource(deal("1"), deal("2"));

        List<AlertMatch> matches = AlertPoller.poll(this.store, source, NO_ACCOUNT_ALERTS);

        assertTrue(matches.isEmpty());
        assertEquals(2, this.store.seenDealIds("alert-1").size());
    }

    @Test
    public void laterRunMatchesOnlyUnseenDeals() {
        AlertPoller.poll(this.store, new StubSource(deal("1"), deal("2")), NO_ACCOUNT_ALERTS);

        List<AlertMatch> matches = AlertPoller.poll(this.store, new StubSource(deal("3"), deal("1")),
                NO_ACCOUNT_ALERTS);

        assertEquals(1, matches.size());
        assertEquals("3", matches.get(0).getDeal().getId());
        assertEquals("alert-1", matches.get(0).getAlert().getId());
        assertTrue(AlertPoller.poll(this.store, new StubSource(deal("3"), deal("1")), NO_ACCOUNT_ALERTS).isEmpty());
    }

    @Test
    public void matchesPerAlertAreCapped() {
        AlertPoller.poll(this.store, new StubSource(deal("1")), NO_ACCOUNT_ALERTS);

        List<AlertMatch> matches = AlertPoller.poll(this.store,
                new StubSource(deal("2"), deal("3"), deal("4"), deal("5"), deal("1")), NO_ACCOUNT_ALERTS);

        assertEquals(AlertPoller.MAX_MATCHES_PER_ALERT, matches.size());
        assertTrue(this.store.seenDealIds("alert-1").contains("5"));
    }

    @Test
    public void failedSearchLeavesTheBaselineUntouched() {
        DealSource failing = new DealSource() {
            @Override
            public List<Deal> search(LocalAlert alert) throws IOException {
                throw new IOException("offline");
            }
        };

        List<AlertMatch> matches = AlertPoller.poll(this.store, failing, NO_ACCOUNT_ALERTS);

        assertTrue(matches.isEmpty());
        assertNull(this.store.seenDealIds("alert-1"));
        assertNotNull(this.alert);
    }

    @Test
    public void searchStopsAfterRepeatedFailures() {
        for (int index = 2; index <= AlertPoller.MAX_CONSECUTIVE_FAILURES + 2; index++) {
            this.store.add(new LocalAlert("alert-" + index, "keyword " + index, null, null, 0));
        }
        final int[] calls = new int[1];
        DealSource failing = new DealSource() {
            @Override
            public List<Deal> search(LocalAlert alert) throws IOException {
                calls[0]++;
                throw new IOException("offline");
            }
        };

        AlertPoller.poll(this.store, failing, NO_ACCOUNT_ALERTS);

        assertEquals(AlertPoller.MAX_CONSECUTIVE_FAILURES, calls[0]);
    }

    @Test
    public void alertAlsoInTheAccountIsSkipped() {
        AlertPoller.poll(this.store, new StubSource(deal("1")), NO_ACCOUNT_ALERTS);

        List<AlertMatch> matches = AlertPoller.poll(this.store, new StubSource(deal("2"), deal("1")),
                Collections.singleton("ps5"));

        assertTrue(matches.isEmpty());
        assertEquals(1, this.store.seenDealIds("alert-1").size());
    }

    @Test
    public void accountMatchIgnoresCaseAndSpaces() {
        this.store.add(new LocalAlert("alert-2", " Switch 2 ", null, null, 0));
        final List<String> searched = new ArrayList<>();
        DealSource recording = new DealSource() {
            @Override
            public List<Deal> search(LocalAlert alert) {
                searched.add(alert.getId());
                return Collections.emptyList();
            }
        };

        AlertPoller.poll(this.store, recording, Collections.singleton("switch 2"));

        assertEquals(Collections.singletonList("alert-1"), searched);
    }

    private static Deal deal(String id) {
        return new Deal(id, "Deal " + id, "https://www.example.com/deals/" + id, "");
    }

    private static final class StubSource implements DealSource {

        private final List<Deal> deals;

        StubSource(Deal... deals) {
            this.deals = new ArrayList<>(Arrays.asList(deals));
        }

        @Override
        public List<Deal> search(LocalAlert alert) {
            return this.deals;
        }

    }

}
