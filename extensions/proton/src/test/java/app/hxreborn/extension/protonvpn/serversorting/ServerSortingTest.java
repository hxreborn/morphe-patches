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
import java.util.Arrays;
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

    private static final int OTHER_APP_UID = 12_345;

    private static final String HEADER = "Servers (4)";

    private static final ListedServer SLOW = new ListedServer("slow", "192.0.2.1");

    private static final ListedServer FAST = new ListedServer("fast", "192.0.2.2");

    private static final ListedServer SILENT = new ListedServer("silent", "192.0.2.3");

    private static final ListedServer OFFLINE = new ListedServer("offline", null);

    private static final List<Object> HOST_ITEMS = Arrays.asList(HEADER, OFFLINE, SILENT, SLOW, FAST);

    private static final List<Object> BY_LOAD = Arrays.asList(HEADER, SILENT, SLOW, FAST, OFFLINE);

    private static final List<Object> BY_LATENCY = Arrays.asList(HEADER, FAST, SLOW, SILENT, OFFLINE);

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
        ServerSorting.setProbe(this.latencies::get, this.queuedMeasurements::add);
        ServerSorting.onListChanged();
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
        ServerSortingSettings.setByLatency(true);
        shownItems();

        finishMeasurements();
        showGroupedResults();

        assertEquals(BY_LATENCY, shownItems());
    }

    @Test
    public void firstResultsMoveUpBeforeTheRestIsMeasured() {
        ServerSortingSettings.setByLatency(true);
        shownItems();

        ShadowSystemClock.advanceBy(Duration.ofSeconds(1));
        this.queuedMeasurements.remove().run();
        this.queuedMeasurements.remove().run();
        showGroupedResults();

        assertEquals(Arrays.asList(HEADER, SLOW, SILENT, FAST, OFFLINE), shownItems());
    }

    @Test
    public void rowsStayInPlaceDuringAScroll() {
        ServerSortingSettings.setByLatency(true);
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
        ServerSortingSettings.setByLatency(true);
        shownItems();

        ServerSorting.onListChanged();
        this.latencies.clear();
        finishMeasurements();

        assertEquals("… ms", ServerSorting.caption(FAST, null));
    }

    @Test
    public void reopenedListStartsWithTheMeasuredOrder() {
        ServerSortingSettings.setByLatency(true);
        shownItems();
        finishMeasurements();

        ServerSorting.onListChanged();

        assertEquals(BY_LATENCY, shownItems());
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void lockdownKeepsServersUnmeasured() {
        ServerSortingSettings.setByLatency(true);
        Settings.Secure.putInt(this.context.getContentResolver(), NetworkPath.LOCKDOWN_SETTING, 1);

        assertEquals(BY_LOAD, shownItems());
        assertNull(ServerSorting.caption(FAST, null));
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void ownVpnKeepsServersUnmeasured() {
        ServerSortingSettings.setByLatency(true);
        startVpn(Process.myUid(), "198.51.100.0/24");

        assertEquals(BY_LOAD, shownItems());
        assertNull(ServerSorting.caption(FAST, null));
        assertTrue(this.queuedMeasurements.isEmpty());
    }

    @Test
    public void otherVpnThatCarriesTheServersKeepsThemUnmeasured() {
        ServerSortingSettings.setByLatency(true);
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
        ServerSortingSettings.setByLatency(true);
        final List<Object> cities = Arrays.asList("Cities (2)", "Oslo", "Bergen");

        assertSame(cities, ServerSorting.sortedItems(cities, this.scrolling));
    }

    @Test
    public void switchedOffKeepsTheHostListAndCaption() {
        ServerSortingSettings.setByLatency(true);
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
        ServerSortingSettings.setByLatency(true);
        final ListedServer neighbour = new ListedServer("neighbour", FAST.address);

        ServerSorting.sortedItems(Arrays.asList(HEADER, FAST, neighbour), this.scrolling);

        assertEquals(1, this.queuedMeasurements.size());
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
        return ServerSorting.sortedItems(HOST_ITEMS, this.scrolling);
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
