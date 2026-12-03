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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import app.hxreborn.extension.pepper.auth.SigningCredentials;

@RunWith(RobolectricTestRunner.class)
public final class LocalAlertStoreTest {

    private final LocalAlertStore store = new LocalAlertStore(RuntimeEnvironment.getApplication());

    @After
    public void clearPreferences() {
        RuntimeEnvironment.getApplication().getSharedPreferences("morphe_pepper_alerts", 0).edit().clear().commit();
    }

    @Test
    public void storedAlertKeepsItsFilters() {
        this.store.add(new LocalAlert("a", "ps5", 10, 500, 100));

        LocalAlert read = this.store.alerts().get(0);

        assertEquals("ps5", read.getKeyword());
        assertEquals(Integer.valueOf(10), read.getMinPrice());
        assertEquals(Integer.valueOf(500), read.getMaxPrice());
        assertEquals(100, read.getMinTemperature());
    }

    @Test
    public void sameKeywordAndFiltersAreStoredOnce() {
        LocalAlert first = this.store.add(new LocalAlert("a", "PS5", null, null, 0));

        LocalAlert second = this.store.add(new LocalAlert("b", "ps5", null, null, 0));

        assertEquals(first.getId(), second.getId());
        assertEquals(1, this.store.alerts().size());
    }

    @Test
    public void keywordLookupIgnoresCaseAndSurroundingSpaces() {
        this.store.add(new LocalAlert("a", "lego", null, null, 50));

        assertTrue(this.store.hasKeyword(" LEGO "));
        assertFalse(this.store.hasKeyword("duplo"));
    }

    @Test
    public void checkScheduleDefaultsToEveryHour() {
        assertFalse(this.store.checksOnAppLaunch());
        assertEquals(1, this.store.checkIntervalHours());
    }

    @Test
    public void savedIntervalReplacesAppLaunchChecks() {
        this.store.saveCheckOnAppLaunch();

        this.store.saveCheckIntervalHours(3);

        assertFalse(this.store.checksOnAppLaunch());
        assertEquals(3, this.store.checkIntervalHours());
    }

    @Test
    public void appLaunchChecksKeepTheSavedInterval() {
        this.store.saveCheckIntervalHours(5);

        this.store.saveCheckOnAppLaunch();

        assertTrue(this.store.checksOnAppLaunch());
        assertEquals(5, this.store.checkIntervalHours());
    }

    @Test
    public void listRejectsAlertsBeyondTheLimit() {
        for (int index = 0; index < LocalAlertStore.MAX_ALERTS; index++) {
            assertNotNull(this.store.add(new LocalAlert("id" + index, "keyword " + index, null, null, 0)));
        }

        assertNull(this.store.add(new LocalAlert("extra", "one more", null, null, 0)));
    }

    @Test
    public void removingAnAlertForgetsItsSeenDeals() {
        this.store.add(new LocalAlert("a", "ps5", null, null, 0));
        this.store.rememberDealIds("a", Arrays.asList("1", "2"));

        this.store.remove("a");

        assertTrue(this.store.isEmpty());
        assertNull(this.store.seenDealIds("a"));
    }

    @Test
    public void seenDealsKeepTheNewestEntries() {
        this.store.add(new LocalAlert("a", "ps5", null, null, 0));
        for (int index = 0; index < 250; index++) {
            this.store.rememberDealIds("a", Arrays.asList(String.valueOf(index)));
        }

        assertEquals(200, this.store.seenDealIds("a").size());
        assertTrue(this.store.seenDealIds("a").contains("249"));
        assertTrue(!this.store.seenDealIds("a").contains("0"));
    }

    @Test
    public void credentialsNeedEveryPart() {
        this.store.rememberConsumer("key", "secret");

        assertNull(this.store.credentials());

        this.store.rememberCloudflareSecret("cloudflare");

        SigningCredentials credentials = this.store.credentials();
        assertEquals("key", credentials.getConsumerKey());
        assertEquals("secret", credentials.getConsumerSecret());
        assertEquals("cloudflare", credentials.getCloudflareSecret());
    }

}
