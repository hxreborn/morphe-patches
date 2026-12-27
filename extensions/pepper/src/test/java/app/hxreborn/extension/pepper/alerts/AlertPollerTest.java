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

    private final RecordingAnnouncer announcer = new RecordingAnnouncer();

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
    public void firstRunRecordsDealsWithoutAnnouncing() {
        poll(deal("1"), deal("2"));

        assertTrue(this.announcer.individualDealIds.isEmpty());
        assertEquals(2, this.store.seenDealIds("alert-1").size());
    }

    @Test
    public void laterRunAnnouncesOnlyUnseenDeals() {
        poll(deal("1"), deal("2"));

        poll(deal("3"), deal("1"));
        poll(deal("3"), deal("1"));

        assertEquals(Collections.singletonList("alert-1"), this.announcer.alertIds);
        assertEquals(Collections.singletonList("3"), this.announcer.individualDealIds);
        assertTrue(this.announcer.groupedDealIds.isEmpty());
    }

    @Test
    public void dealsBeyondTheIndividualLimitAreAnnouncedTogether() {
        poll(deal("1"));

        poll(deal("2"), deal("3"), deal("4"), deal("5"), deal("6"), deal("1"));

        assertEquals(Arrays.asList("2", "3", "4"), this.announcer.individualDealIds);
        assertEquals(Arrays.asList("5", "6"), this.announcer.groupedDealIds);
        assertTrue(this.store.seenDealIds("alert-1").containsAll(Arrays.asList("2", "3", "4", "5", "6")));
    }

    @Test
    public void dealsFoundWhileNotificationsAreOffAreAnnouncedOnTheNextRun() {
        poll(deal("1"));
        this.announcer.notificationsEnabled = false;
        poll(deal("2"), deal("1"));
        assertEquals(Collections.singleton("1"), this.store.seenDealIds("alert-1"));

        this.announcer.notificationsEnabled = true;
        poll(deal("2"), deal("1"));

        assertEquals(Collections.singletonList("2"), this.announcer.individualDealIds);
        assertTrue(this.store.seenDealIds("alert-1").contains("2"));
    }

    @Test
    public void failedSearchLeavesTheBaselineUntouched() {
        DealSource failing = new DealSource() {
            @Override
            public List<Deal> search(LocalAlert alert) throws IOException {
                throw new IOException("offline");
            }
        };

        AlertPoller.poll(this.store, failing, NO_ACCOUNT_ALERTS, this.announcer);

        assertTrue(this.announcer.alertIds.isEmpty());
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

        AlertPoller.poll(this.store, failing, NO_ACCOUNT_ALERTS, this.announcer);

        assertEquals(AlertPoller.MAX_CONSECUTIVE_FAILURES, calls[0]);
    }

    @Test
    public void alertAlsoInTheAccountIsSkipped() {
        poll(deal("1"));

        AlertPoller.poll(this.store, new StubSource(deal("2"), deal("1")), Collections.singleton("ps5"),
                this.announcer);

        assertTrue(this.announcer.alertIds.isEmpty());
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

        AlertPoller.poll(this.store, recording, Collections.singleton("switch 2"), this.announcer);

        assertEquals(Collections.singletonList("alert-1"), searched);
    }

    private void poll(Deal... deals) {
        AlertPoller.poll(this.store, new StubSource(deals), NO_ACCOUNT_ALERTS, this.announcer);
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

    private static final class RecordingAnnouncer implements AlertAnnouncer {

        private final List<String> alertIds = new ArrayList<>();

        private final List<String> individualDealIds = new ArrayList<>();

        private final List<String> groupedDealIds = new ArrayList<>();

        private boolean notificationsEnabled = true;

        @Override
        public boolean announce(LocalAlert alert, List<Deal> individualDeals, List<Deal> groupedDeals) {
            if (!this.notificationsEnabled) {
                return false;
            }
            this.alertIds.add(alert.getId());
            for (Deal deal : individualDeals) {
                this.individualDealIds.add(deal.getId());
            }
            for (Deal deal : groupedDeals) {
                this.groupedDealIds.add(deal.getId());
            }
            return true;
        }

    }

}
