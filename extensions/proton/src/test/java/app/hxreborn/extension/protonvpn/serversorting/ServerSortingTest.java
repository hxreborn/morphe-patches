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
import static org.junit.Assert.assertFalse;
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
import org.robolectric.shadows.ShadowToast;
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.proton.PatchSettings;
import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { PatchedHostServers.class, PatchedHostUi.class })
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
        ServerSorting.restart();
    }

    @After
    public void clearSettings() {
        this.context.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE).edit().clear().commit();
    }

    @Test
    public void loadOrderPutsTheLowestLoadFirstAndOfflineServersLast() {
        chooseOrder(SortDirection.OFF, SortDirection.LOWEST_FIRST);

        assertEquals(BY_LOAD, shownItems());
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void latencyOrderPutsTheFastestFirstAndUnansweredLast() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        shownItems();

        finishMeasurements();
        showGroupedResults();

        assertEquals(BY_LATENCY, shownItems());
    }

    @Test
    public void firstResultsMoveUpBeforeTheRestIsMeasured() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        shownItems();

        ShadowSystemClock.advanceBy(Duration.ofSeconds(1));
        this.queuedMeasurements.remove().run();
        this.queuedMeasurements.remove().run();
        showGroupedResults();

        assertEquals(Arrays.asList(HEADER, SLOW, SILENT, FAST, OFFLINE), shownItems());
    }

    @Test
    public void rowsStayInPlaceDuringAScroll() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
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
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        shownItems();

        ServerSorting.onSheetChanged();
        this.latencies.clear();
        finishMeasurements();

        assertEquals(RowMetrics.MEASURING, shownLatencyMs(FAST));
    }

    @Test
    public void reopenedListStartsWithTheMeasuredOrder() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        shownItems();
        finishMeasurements();

        ServerSorting.onSheetChanged();

        assertEquals(BY_LATENCY, shownItems());
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void lockdownKeepsServersUnmeasured() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        Settings.Secure.putInt(this.context.getContentResolver(), NetworkPath.LOCKDOWN_SETTING, 1);

        assertEquals(HOST_ITEMS, shownItems());
        assertEquals(LatencyProbe.UNKNOWN, shownLatencyMs(FAST));
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void ownVpnKeepsServersUnmeasured() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        startVpn(Process.myUid(), "198.51.100.0/24");

        assertEquals(HOST_ITEMS, shownItems());
        assertEquals(LatencyProbe.UNKNOWN, shownLatencyMs(FAST));
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void otherVpnThatCarriesTheServersKeepsThemUnmeasured() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        startVpn(OTHER_APP_UID, "0.0.0.0/0");

        assertEquals(HOST_ITEMS, shownItems());
        assertEquals(LatencyProbe.UNKNOWN, shownLatencyMs(FAST));
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void otherVpnForAnotherSubnetLetsServersBeMeasured() {
        startVpn(OTHER_APP_UID, "198.51.100.0/24");

        assertEquals(RowMetrics.MEASURING, shownLatencyMs(FAST));
        assertEquals(1, this.queuedMeasurements.size());
    }

    @Test
    public void vpnWithoutLinkPropertiesKeepsServersUnmeasured() {
        startVpn(OTHER_APP_UID, "198.51.100.0/24");
        final ConnectivityManager connectivity = this.context.getSystemService(ConnectivityManager.class);
        Shadows.shadowOf(connectivity).setLinkProperties(connectivity.getActiveNetwork(), null);
        ServerSorting.restart();

        assertEquals(LatencyProbe.UNKNOWN, shownLatencyMs(FAST));
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void listWithoutServersStaysUntouched() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        final List<Object> cities = Arrays.asList("Cities (2)", "Oslo", "Bergen");

        assertSame(cities, ServerSorting.sortedItems(cities, this.scrolling, SHEET));
    }

    @Test
    public void switchedOffKeepsTheHostListAndRows() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        ServerSortingSettings.setEnabled(false);

        assertSame(HOST_ITEMS, shownItems());
        assertFalse(ServerSorting.showsMetrics(FAST));
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void rowShowsTheMeasuredLatency() {
        assertEquals(RowMetrics.MEASURING, shownLatencyMs(FAST));
        assertEquals(RowMetrics.MEASURING, shownLatencyMs(SILENT));
        finishMeasurements();

        assertEquals(12, shownLatencyMs(FAST));
        assertEquals(LatencyProbe.NO_ANSWER, shownLatencyMs(SILENT));
    }

    @Test
    public void onlyOnlineServersAndPlacesShowMetrics() {
        assertTrue(ServerSorting.showsMetrics(FAST));
        assertTrue(ServerSorting.showsMetrics(AUSTRIA));
        assertFalse(ServerSorting.showsMetrics("Gateway"));
        assertFalse(ServerSorting.showsMetrics(OFFLINE));
        assertFalse(ServerSorting.showsMetrics(CHILE));
    }

    @Test
    public void serverRowsShowTheirTags() {
        final ListedServer locked = ListedServer.server("locked", "192.0.2.6", 10)
            .with(ServerTags.STREAMING, 0.1, false);
        final ListedServer best = ListedServer.server("best", "192.0.2.7", 20)
            .with(ServerTags.STREAMING | ServerTags.IPV6, 0.2, true);
        final ListedServer plain = ListedServer.server("plain", "192.0.2.8", 30).with(0, 0.3, true);
        ServerSorting.sortedItems(Arrays.asList(HEADER, locked, best, plain), this.scrolling, SHEET);

        assertEquals(Arrays.asList("Streaming", "IPv4"), shownTags(locked));
        assertEquals(Arrays.asList("Proton's pick", "Streaming", "IPv4", "IPv6"), shownTags(best));
        assertEquals(Collections.singletonList("IPv4"), shownTags(plain));
    }

    @Test
    public void placesAndOfflineServersShowNoTags() {
        assertEquals(Collections.emptyList(), shownTags(AUSTRIA));
        assertEquals(Collections.emptyList(), shownTags(OFFLINE));
    }

    @Test
    public void lowerLatencyLightsMoreSignalBars() {
        final int[] latencies = { LatencyProbe.UNKNOWN, 201, 200, 120, 50 };

        for (int level = 0; level < latencies.length; level++) {
            assertEquals(level, RowMetrics.signalLevel(latencies[level]));
        }
    }

    @Test
    public void serversOnOneAddressAreMeasuredOnce() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        final ListedServer neighbour = ListedServer.server("neighbour", FAST.address, 50);

        ServerSorting.sortedItems(Arrays.asList(HEADER, FAST, neighbour), this.scrolling, SHEET);

        assertEquals(1, this.queuedMeasurements.size());
    }

    @Test
    public void highestFirstStillPutsUnmeasuredAndOfflineServersLast() {
        chooseOrder(SortDirection.HIGHEST_FIRST, SortDirection.OFF);
        shownItems();
        finishMeasurements();
        showGroupedResults();

        assertEquals(Arrays.asList(HEADER, SLOW, FAST, SILENT, OFFLINE), shownItems());

        chooseOrder(SortDirection.OFF, SortDirection.HIGHEST_FIRST);

        assertEquals(Arrays.asList(HEADER, FAST, SLOW, SILENT, OFFLINE), shownItems());
    }

    @Test
    public void bothOffKeepsTheHostOrder() {
        chooseOrder(SortDirection.OFF, SortDirection.OFF);

        assertEquals(HOST_ITEMS, shownItems());
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void highestLoadFirstKeepsTheLatencyOrderOnTop() {
        final ListedServer busy = ListedServer.server("busy", "192.0.2.12", 90);
        this.latencies.put(busy.address, 15);
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.HIGHEST_FIRST);
        final List<Object> servers = Arrays.asList(HEADER, SLOW, FAST, busy);
        ServerSorting.sortedItems(servers, this.scrolling, SHEET);
        finishMeasurements();
        showGroupedResults();

        assertEquals(Arrays.asList(HEADER, busy, FAST, SLOW),
                ServerSorting.sortedItems(servers, this.scrolling, SHEET));
    }

    @Test
    public void similarLatenciesAreGroupedFromTheFastestServer() {
        final ListedServer calm = ListedServer.server("calm", "192.0.2.13", 46);
        final ListedServer busy = ListedServer.server("busy", "192.0.2.14", 70);
        final ListedServer far = ListedServer.server("far", "192.0.2.15", 90);
        this.latencies.put(calm.address, 99);
        this.latencies.put(busy.address, 103);
        this.latencies.put(far.address, 120);
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.HIGHEST_FIRST);
        final List<Object> servers = Arrays.asList(HEADER, calm, far, busy);
        ServerSorting.sortedItems(servers, this.scrolling, SHEET);
        finishMeasurements();
        showGroupedResults();

        assertEquals(Arrays.asList(HEADER, busy, calm, far), ServerSorting.sortedItems(servers, this.scrolling, SHEET));
    }

    @Test
    public void fasterServerWinsWhenLatencyAndLoadAreSimilar() {
        final ListedServer calm = ListedServer.server("calm", "192.0.2.16", 46);
        final ListedServer fast = ListedServer.server("fast", "192.0.2.17", 51);
        final ListedServer busy = ListedServer.server("busy", "192.0.2.18", 90);
        this.latencies.put(calm.address, 99);
        this.latencies.put(fast.address, 95);
        this.latencies.put(busy.address, 93);
        final List<Object> servers = Arrays.asList(HEADER, busy, calm, fast);
        ServerSorting.sortedItems(servers, this.scrolling, SHEET);
        finishMeasurements();
        showGroupedResults();

        assertEquals(Arrays.asList(HEADER, fast, calm, busy),
                ServerSorting.sortedItems(servers, this.scrolling, SHEET));
    }

    @Test
    public void unmeasuredServerLeavesTheGroupsAlone() {
        final ListedServer near = ListedServer.server("near", "192.0.2.19", 70);
        final ListedServer next = ListedServer.server("next", "192.0.2.20", 20);
        this.latencies.put(near.address, 15);
        this.latencies.put(next.address, 30);
        final List<Object> servers = Arrays.asList(HEADER, SILENT, near, next);
        ServerSorting.sortedItems(servers, this.scrolling, SHEET);
        finishMeasurements();
        showGroupedResults();

        assertEquals(Arrays.asList(HEADER, next, near, SILENT),
                ServerSorting.sortedItems(servers, this.scrolling, SHEET));
    }

    @Test
    public void partlyMeasuredListSortsByLoadWhileTheVpnIsOn() {
        shownLatencyMs(SLOW);
        finishMeasurements();
        startVpn(Process.myUid(), "0.0.0.0/0");

        assertEquals(BY_LOAD, shownItems());
        assertEquals(80, shownLatencyMs(SLOW));
    }

    @Test
    public void measuredListStillSortsByLatencyWhileTheVpnIsOn() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        shownItems();
        finishMeasurements();
        startVpn(Process.myUid(), "0.0.0.0/0");

        assertEquals(BY_LATENCY, shownItems());
    }

    @Test
    public void unavailableTitleExplainsItselfAndKeepsTheChoice() {
        final String key = ServerSortingSettings.latencyKey(ServerSortingSettings.SERVERS_ORDER_KEY);

        new OrderClick(key, SortDirection.HIGHEST_FIRST, false).handle(null, null);
        ShadowLooper.idleMainLooper();

        assertEquals("Latency needs a connection without VPN", ShadowToast.getTextOfLatestToast());
        assertEquals(SortDirection.LOWEST_FIRST,
                ServerSortingSettings.order(ServerSortingSettings.SERVERS_ORDER_KEY).latency);
    }

    @Test
    public void titleGoesUpDownAndOff() {
        assertEquals(SortDirection.HIGHEST_FIRST, SortDirection.LOWEST_FIRST.next());
        assertEquals(SortDirection.OFF, SortDirection.HIGHEST_FIRST.next());
        assertEquals(SortDirection.LOWEST_FIRST, SortDirection.OFF.next());
    }

    @Test
    public void eachScreenKeepsItsOwnOrder() {
        chooseOrder(ServerSortingSettings.SERVERS_ORDER_KEY, SortDirection.OFF, SortDirection.LOWEST_FIRST);
        shownCountries();
        finishMeasurements();
        showGroupedResults();

        assertEquals(Arrays.asList("Countries (3)", "Banner", AUSTRIA, BELGIUM, CHILE), shownCountries());
        assertEquals(BY_LOAD, shownItems());
    }

    @Test
    public void loadStillSortsWhileTheVpnIsOn() {
        startVpn(Process.myUid(), "0.0.0.0/0");

        assertEquals(BY_LOAD, shownItems());
    }

    @Test
    public void loadOrdersSimilarlyFastPlacesWhenBothAreOn() {
        final ListedServer busy = ListedServer.country("busy", "192.0.2.9", 90);
        final ListedServer calm = ListedServer.country("calm", "192.0.2.10", 30);
        final ListedServer far = ListedServer.country("far", "192.0.2.11", 5);
        this.latencies.put(busy.address, 41);
        this.latencies.put(calm.address, 58);
        this.latencies.put(far.address, 180);
        final List<Object> countries = Arrays.asList("Countries (3)", busy, far, calm);
        ServerSorting.sortedItems(countries, this.scrolling, PAGE);

        finishMeasurements();
        showGroupedResults();

        assertEquals(Arrays.asList("Countries (3)", calm, busy, far),
                ServerSorting.sortedItems(countries, this.scrolling, PAGE));
    }

    @Test
    public void countriesSortByLoad() {
        chooseOrder(SortDirection.OFF, SortDirection.LOWEST_FIRST);

        assertEquals(Arrays.asList("Countries (3)", "Banner", BELGIUM, AUSTRIA, CHILE), shownCountries());
    }

    @Test
    public void countriesSortByLatency() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        shownCountries();

        finishMeasurements();
        showGroupedResults();

        assertEquals(Arrays.asList("Countries (3)", "Banner", AUSTRIA, BELGIUM, CHILE), shownCountries());
    }

    @Test
    public void otherFilterSortsByTheLatenciesKnownByThen() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        shownCountries();
        shownLatencyMs(FAST);
        shownLatencyMs(SLOW);
        finishMeasurements();
        final List<Object> filtered = Arrays.asList("Countries (2)", SLOW, FAST);

        assertEquals(Arrays.asList("Countries (2)", FAST, SLOW),
                ServerSorting.sortedItems(filtered, this.scrolling, PAGE));
    }

    @Test
    public void countryRowKeepsTheLoadWhileTheVpnIsOn() {
        startVpn(Process.myUid(), "0.0.0.0/0");

        final RowMetrics metrics = ServerSorting.metrics(AUSTRIA);

        assertEquals(70, metrics.loadPercent);
        assertEquals(LatencyProbe.UNKNOWN, metrics.latencyMs);
    }

    @Test
    public void countriesAreMeasuredInSmallGroups() {
        chooseOrder(SortDirection.LOWEST_FIRST, SortDirection.OFF);
        final List<Object> countries = new ArrayList<>(Collections.singletonList("Countries (40)"));
        for (int host = 1; host <= 40; host++) {
            countries.add(ListedServer.country("country " + host, "198.51.100." + host, 50));
        }

        ServerSorting.sortedItems(countries, this.scrolling, PAGE);

        assertEquals(12, this.queuedMeasurements.size());
    }

    private static void chooseOrder(SortDirection latency, SortDirection load) {
        chooseOrder(ServerSortingSettings.COUNTRIES_ORDER_KEY, latency, load);
        chooseOrder(ServerSortingSettings.SERVERS_ORDER_KEY, latency, load);
    }

    private static void chooseOrder(String orderKey, SortDirection latency, SortDirection load) {
        ServerSortingSettings.setDirection(ServerSortingSettings.latencyKey(orderKey), latency);
        ServerSortingSettings.setDirection(ServerSortingSettings.loadKey(orderKey), load);
    }

    private static List<String> shownTags(ListedServer server) {
        PatchedHostUi.reset();
        ServerSorting.showTags(server, null);
        return new ArrayList<>(PatchedHostUi.TEXTS);
    }

    private static int shownLatencyMs(ListedServer server) {
        return ServerSorting.metrics(server).latencyMs;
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
        ServerSorting.restart();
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
