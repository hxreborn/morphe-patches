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
package app.hxreborn.extension.protonvpn.serversorting;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.IpPrefix;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.net.RouteInfo;
import android.os.Process;
import android.provider.Settings;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowNetwork;
import org.robolectric.shadows.ShadowNetworkCapabilities;
import org.robolectric.shadows.ShadowNetworkInfo;
import org.robolectric.shadows.ShadowSystemClock;
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { PatchedHostServers.class })
public final class ServerSortingTest {

    private static final int SHEET = 0;

    private static final int PAGE = 0x4;

    private static final int OTHER_APP_UID = 12_345;

    private static final String HEADER = "Servers (4)";

    private static final ListedServer SLOW = ListedServer.server("slow", "192.0.2.1", 30);

    private static final ListedServer FAST = ListedServer.server("fast", "192.0.2.2", 40);

    private static final ListedServer SILENT = ListedServer.server("silent", "192.0.2.3", 20);

    private static final ListedServer OFFLINE = ListedServer.server("offline", null, 10);

    private static final List<Object> HOST_ITEMS = Arrays.asList(HEADER, OFFLINE, SILENT, SLOW, FAST);

    private static final List<Object> BY_LOAD = Arrays.asList(HEADER, SILENT, SLOW, FAST, OFFLINE);

    private static final List<Object> BY_LATENCY = Arrays.asList(HEADER, FAST, SLOW, SILENT, OFFLINE);

    private static final ListedServer AUSTRIA = ListedServer.country("Austria", "192.0.2.4", 70);

    private static final ListedServer BELGIUM = ListedServer.country("Belgium", "192.0.2.5", 20);

    private static final ListedServer CHILE = ListedServer.country("Chile", null, 10);

    private static final List<Object> COUNTRIES = Arrays.asList("Countries (3)", "Banner", AUSTRIA, CHILE, BELGIUM);

    private final Queue<Runnable> queuedMeasurements = new ArrayDeque<>();

    private final Map<String, Integer> latencies = new HashMap<>();

    private final AtomicBoolean scrolling = new AtomicBoolean();

    private Context context;

    @Before
    public void setUp() {
        this.context = PatchedBuild.useApplicationContext();
        DirectConnection.start(this.context);
        this.latencies.put(SLOW.address, 80);
        this.latencies.put(FAST.address, 12);
        this.latencies.put(SILENT.address, LatencyProbe.NO_ANSWER);
        this.latencies.put(AUSTRIA.address, 25);
        this.latencies.put(BELGIUM.address, 90);
        ServerSorting.setProbe(this.latencies::get, this.queuedMeasurements::add);
        ServerSorting.onSheetChanged();
    }

    @After
    public void clearSettings() {
        this.context.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void loadOrderKeepsTheHostOrderWithOfflineServersLast() {
        assertEquals(BY_LOAD, shownItems());
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void latencyOrderPutsTheFastestFirstAndUnansweredLast() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        shownItems();

        finishMeasurements();
        showGroupedResults();

        assertEquals(BY_LATENCY, shownItems());
    }

    @Test
    public void firstResultsMoveUpBeforeTheRestIsMeasured() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        shownItems();

        ShadowSystemClock.advanceBy(Duration.ofSeconds(1));
        this.queuedMeasurements.remove().run();
        this.queuedMeasurements.remove().run();
        showGroupedResults();

        assertEquals(Arrays.asList(HEADER, SLOW, SILENT, FAST, OFFLINE), shownItems());
    }

    @Test
    public void rowsStayInPlaceDuringAScroll() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        shownItems();
        this.scrolling.set(true);
        finishMeasurements();
        showGroupedResults();
        assertEquals(BY_LOAD, shownItems());

        this.scrolling.set(false);
        showGroupedResults();

        assertEquals(BY_LATENCY, shownItems());
    }

    @Test
    public void closedListStopsItsMeasurements() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        shownItems();

        ServerSorting.onSheetChanged();
        this.latencies.clear();
        finishMeasurements();

        assertEquals("… ms", ServerSorting.caption(FAST, null));
    }

    @Test
    public void reopenedListStartsWithTheMeasuredOrder() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        shownItems();
        finishMeasurements();

        ServerSorting.onSheetChanged();

        assertEquals(BY_LATENCY, shownItems());
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void lockdownKeepsServersUnmeasured() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        Settings.Secure.putInt(this.context.getContentResolver(), NetworkPath.LOCKDOWN_SETTING, 1);

        assertEquals(BY_LOAD, shownItems());
        assertNull(ServerSorting.caption(FAST, null));
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void ownVpnKeepsServersUnmeasured() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        startVpn(Process.myUid(), "198.51.100.0/24");

        assertEquals(BY_LOAD, shownItems());
        assertNull(ServerSorting.caption(FAST, null));
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void otherVpnThatCarriesTheServersKeepsThemUnmeasured() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        startVpn(OTHER_APP_UID, "0.0.0.0/0");

        assertEquals(BY_LOAD, shownItems());
        assertNull(ServerSorting.caption(FAST, null));
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void otherVpnForAnotherSubnetLetsServersBeMeasured() {
        startVpn(OTHER_APP_UID, "198.51.100.0/24");

        assertEquals("… ms", ServerSorting.caption(FAST, null));
        assertEquals(1, this.queuedMeasurements.size());
    }

    @Test
    public void vpnWithoutLinkPropertiesKeepsServersUnmeasured() {
        startVpn(OTHER_APP_UID, "198.51.100.0/24");
        final ConnectivityManager connectivity = this.context.getSystemService(ConnectivityManager.class);
        Shadows.shadowOf(connectivity).setLinkProperties(connectivity.getActiveNetwork(), null);

        assertNull(ServerSorting.caption(FAST, null));
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void listWithoutServersStaysUntouched() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        final List<Object> cities = Arrays.asList("Cities (2)", "Oslo", "Bergen");

        assertSame(cities, ServerSorting.sortedItems(cities, this.scrolling, SHEET));
    }

    @Test
    public void switchedOffKeepsTheHostListAndCaption() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        ServerSortingSettings.setEnabled(false);

        assertSame(HOST_ITEMS, shownItems());
        assertNull(ServerSorting.caption(FAST, null));
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void captionShowsTheMeasuredLatency() {
        assertEquals("… ms", ServerSorting.caption(FAST, null));
        assertEquals("… ms", ServerSorting.caption(SILENT, null));
        finishMeasurements();

        assertEquals("12 ms", ServerSorting.caption(FAST, null));
        assertEquals("No answer", ServerSorting.caption(SILENT, null));
    }

    @Test
    public void captionOfOtherRowsStaysUntouched() {
        assertEquals("via Iceland", ServerSorting.caption("Norway", "via Iceland"));
        assertNull(ServerSorting.caption("Norway", null));
        assertNull(ServerSorting.caption(OFFLINE, null));
    }

    @Test
    public void serversOnOneAddressAreMeasuredOnce() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        final ListedServer neighbour = ListedServer.server("neighbour", FAST.address, 50);

        ServerSorting.sortedItems(Arrays.asList(HEADER, FAST, neighbour), this.scrolling, SHEET);

        assertEquals(1, this.queuedMeasurements.size());
    }

    @Test
    public void countriesKeepTheHostOrderUntilAnOrderIsChosen() {
        assertSame(COUNTRIES, shownCountries());
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void countriesSortByLoad() {
        ServerSortingSettings.setOrder(SortOrder.LOAD);

        assertEquals(Arrays.asList("Countries (3)", "Banner", BELGIUM, AUSTRIA, CHILE), shownCountries());
    }

    @Test
    public void countriesSortByLatency() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        shownCountries();

        finishMeasurements();
        showGroupedResults();

        assertEquals(Arrays.asList("Countries (3)", "Banner", AUSTRIA, BELGIUM, CHILE), shownCountries());
    }

    @Test
    public void otherFilterSortsByTheLatenciesKnownByThen() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        shownCountries();
        ServerSorting.caption(FAST, null);
        ServerSorting.caption(SLOW, null);
        finishMeasurements();
        final List<Object> filtered = Arrays.asList("Countries (2)", SLOW, FAST);

        assertEquals(Arrays.asList("Countries (2)", FAST, SLOW),
                ServerSorting.sortedItems(filtered, this.scrolling, PAGE));
    }

    @Test
    public void countryCaptionShowsLatencyAndLoad() {
        assertEquals("Load 70%, … ms", ServerSorting.caption(AUSTRIA, null));
        finishMeasurements();

        assertEquals("Load 70%, 25 ms", ServerSorting.caption(AUSTRIA, null));
        assertNull(ServerSorting.caption(CHILE, null));
    }

    @Test
    public void countryCaptionKeepsTheLoadWhileTheVpnIsOn() {
        startVpn(Process.myUid(), "0.0.0.0/0");

        assertEquals("Load 70%", ServerSorting.caption(AUSTRIA, null));
    }

    @Test
    public void countriesAreMeasuredInSmallGroups() {
        ServerSortingSettings.setOrder(SortOrder.LATENCY);
        final List<Object> countries = new ArrayList<>(Collections.singletonList("Countries (40)"));
        for (int host = 1; host <= 40; host++) {
            countries.add(ListedServer.country("country " + host, "198.51.100." + host, 50));
        }

        ServerSorting.sortedItems(countries, this.scrolling, PAGE);

        assertEquals(12, this.queuedMeasurements.size());
    }

    private List<?> shownCountries() {
        return ServerSorting.sortedItems(COUNTRIES, this.scrolling, PAGE);
    }

    private void startVpn(int ownerUid, String destination) {
        final ConnectivityManager connectivity = this.context.getSystemService(ConnectivityManager.class);
        final Network vpn = ShadowNetwork.newInstance(ConnectivityManager.TYPE_VPN);
        final NetworkCapabilities capabilities = ShadowNetworkCapabilities.newInstance();
        Shadows.shadowOf(capabilities).addTransportType(NetworkCapabilities.TRANSPORT_VPN);
        ReflectionHelpers.callInstanceMethod(capabilities, "setOwnerUid",
                ReflectionHelpers.ClassParameter.from(int.class, ownerUid));
        final LinkProperties properties = new LinkProperties();
        final IpPrefix covered = ReflectionHelpers.callConstructor(IpPrefix.class,
                ReflectionHelpers.ClassParameter.from(String.class, destination));
        properties.addRoute(ReflectionHelpers.callConstructor(RouteInfo.class,
                ReflectionHelpers.ClassParameter.from(IpPrefix.class, covered)));
        final NetworkInfo info = ShadowNetworkInfo.newInstance(NetworkInfo.DetailedState.CONNECTED,
                ConnectivityManager.TYPE_VPN, 0, true, NetworkInfo.State.CONNECTED);
        Shadows.shadowOf(connectivity).addNetwork(vpn, info);
        Shadows.shadowOf(connectivity).setNetworkCapabilities(vpn, capabilities);
        Shadows.shadowOf(connectivity).setLinkProperties(vpn, properties);
        Shadows.shadowOf(connectivity).setActiveNetworkInfo(info);
    }

    private List<?> shownItems() {
        return ServerSorting.sortedItems(HOST_ITEMS, this.scrolling, SHEET);
    }

    private void finishMeasurements() {
        while (!this.queuedMeasurements.isEmpty()) {
            this.queuedMeasurements.remove().run();
        }
    }

    private static void showGroupedResults() {
        ShadowLooper.idleMainLooper(300, TimeUnit.MILLISECONDS);
    }

}
