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
package app.hxreborn.extension.protonvpn.reconnect;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.ConnectivityManager.NetworkCallback;
import android.net.Network;
import android.net.NetworkCapabilities;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowNetwork;
import org.robolectric.shadows.ShadowNetworkCapabilities;
import org.robolectric.shadows.ShadowPowerManager;
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { RecordedConnections.class, PatchedReconnect.class })
public final class StuckReconnectTest {

    private static final Object MANAGER = "manager";

    private static final String LAST_CONNECTION = "last connection";

    private static final Network WIFI = ShadowNetwork.newInstance(1);

    private static final Network MOBILE = ShadowNetwork.newInstance(2);

    private Context context;

    @Before
    public void startConnecting() {
        this.context = PatchedBuild.useApplicationContext();
        ReflectionHelpers.setStaticField(StuckReconnect.class, "watch", null);
        ReflectionHelpers.setStaticField(StuckReconnect.class, "state", null);
        RecordedConnections.RECONNECTS.clear();
        RecordedConnections.lastIntent = LAST_CONNECTION;
        StuckReconnect.onConnect(MANAGER);
        StuckReconnect.onState(PatchedReconnect.CONNECTING);
    }

    @Test
    public void reconnectsToTheSameConnectionAfterTheDelay() {
        confirm(WIFI);
        pass(StuckWatch.FIRST_DELAY_MS - 1);
        assertReconnects(0);

        pass(1);

        assertEquals(Collections.singletonList(LAST_CONNECTION), RecordedConnections.RECONNECTS);
    }

    @Test
    public void otherConnectingStatesKeepTheTimer() {
        confirm(WIFI);
        pass(StuckWatch.FIRST_DELAY_MS - 1);
        StuckReconnect.onState(PatchedReconnect.error("UNREACHABLE_INTERNAL"));
        StuckReconnect.onState(PatchedReconnect.error("UNREACHABLE"));

        pass(1);

        assertReconnects(1);
    }

    @Test
    public void waitsForAConfirmedNetwork() {
        pass(StuckWatch.THIRD_DELAY_MS);
        assertReconnects(0);
        assertFalse(isWakeLockHeld());

        confirm(WIFI);
        pass(StuckWatch.FIRST_DELAY_MS);

        assertReconnects(1);
    }

    @Test
    public void staysQuietAfterTheNetworkIsLost() {
        confirm(WIFI);
        lose(WIFI);

        assertStaysQuiet();
        assertFalse(isWakeLockHeld());
    }

    @Test
    public void stopsAfterThreeTriesUntilANewNetworkIsConfirmed() {
        confirm(WIFI);
        pass(StuckWatch.FIRST_DELAY_MS);
        assertReconnects(1);
        pass(StuckWatch.SECOND_DELAY_MS);
        assertReconnects(2);
        pass(StuckWatch.THIRD_DELAY_MS);
        assertReconnects(3);
        pass(TimeUnit.DAYS.toMillis(1));
        assertReconnects(3);

        lose(WIFI);
        confirm(MOBILE);
        pass(StuckWatch.FIRST_DELAY_MS);

        assertReconnects(4);
    }

    @Test
    public void aShortLossOfTheSameNetworkKeepsTheCount() {
        confirm(WIFI);
        pass(StuckWatch.FIRST_DELAY_MS);
        lose(WIFI);
        confirm(WIFI);

        pass(StuckWatch.SECOND_DELAY_MS - 1);
        assertReconnects(1);
        pass(1);

        assertReconnects(2);
    }

    @Test
    public void mobileDataDuringAShortWifiLossKeepsTheCount() {
        confirm(WIFI);
        pass(StuckWatch.FIRST_DELAY_MS);
        lose(WIFI);
        confirm(MOBILE);
        confirm(WIFI);

        pass(StuckWatch.SECOND_DELAY_MS - 1);

        assertReconnects(1);
    }

    @Test
    public void mobileDataBesideWifiKeepsTheTimer() {
        confirm(WIFI);
        pass(StuckWatch.FIRST_DELAY_MS - 1);
        confirm(MOBILE);
        lose(MOBILE);

        pass(1);

        assertReconnects(1);
    }

    @Test
    public void joiningWifiStartsTheTriesAgain() {
        confirm(MOBILE);
        pass(StuckWatch.FIRST_DELAY_MS);
        confirm(WIFI);

        pass(StuckWatch.FIRST_DELAY_MS);

        assertReconnects(2);
    }

    @Test
    public void repeatedShortLossesNeverExceedTheThreeTries() {
        confirm(WIFI);
        for (int minute = 0; minute < 60; minute++) {
            pass(TimeUnit.MINUTES.toMillis(1));
            if (minute % 10 == 0) {
                lose(WIFI);
                confirm(WIFI);
            }
        }

        assertReconnects(3);
    }

    @Test
    public void holdsTheWakeLockOnlyForTheFirstTry() {
        confirm(WIFI);
        assertTrue(isWakeLockHeld());

        pass(StuckWatch.FIRST_DELAY_MS);

        assertFalse(isWakeLockHeld());
    }

    @Test
    public void staysQuietOnceConnected() {
        confirm(WIFI);
        StuckReconnect.onState(PatchedReconnect.CONNECTED);

        assertStaysQuiet();
        assertFalse(isWakeLockHeld());
        assertTrue(networkCallbacks().isEmpty());
    }

    @Test
    public void staysQuietAfterTheVpnEnded() {
        confirm(WIFI);
        StuckReconnect.onState(PatchedReconnect.DISABLED);

        assertStaysQuiet();
    }

    @Test
    public void staysQuietAfterAnErrorThatNeedsTheUser() {
        for (String type : new String[] { "MAX_SESSIONS", "AUTH_FAILED", "POLICY_VIOLATION_DELINQUENT" }) {
            StuckReconnect.onState(PatchedReconnect.CONNECTING);
            confirm(WIFI);
            StuckReconnect.onState(PatchedReconnect.error(type));

            assertStaysQuiet();
        }
    }

    @Test
    public void staysQuietAfterTheUserDisconnects() {
        confirm(WIFI);
        StuckReconnect.onUserDisconnect();
        StuckReconnect.onState(PatchedReconnect.CONNECTING);

        assertStaysQuiet();
    }

    @Test
    public void staysQuietAfterLogout() {
        confirm(WIFI);
        StuckReconnect.onDisconnecting("log out");
        StuckReconnect.onState(PatchedReconnect.CONNECTING);

        assertStaysQuiet();
    }

    @Test
    public void aResumedDisconnectKeepsTheNextConnectionWatched() {
        StuckReconnect.onDisconnecting(null);
        confirm(WIFI);

        pass(StuckWatch.FIRST_DELAY_MS);

        assertReconnects(1);
    }

    @Test
    public void aNewConnectionStartsTheWaitAgain() {
        confirm(WIFI);
        pass(StuckWatch.FIRST_DELAY_MS - 1);
        StuckReconnect.onConnect(MANAGER);
        StuckReconnect.onState(PatchedReconnect.CONNECTING);
        confirm(WIFI);
        pass(StuckWatch.FIRST_DELAY_MS - 1);
        assertReconnects(0);

        pass(1);

        assertReconnects(1);
    }

    @Test
    public void ignoresTheTemporaryGuestConnection() {
        RecordedConnections.lastIntent = RecordedConnections.GUEST_HOLE;
        confirm(WIFI);

        assertStaysQuiet();
    }

    @Test
    public void turningTheSwitchOffStopsTheTimer() {
        confirm(WIFI);
        StuckReconnect.setEnabled(false);
        StuckReconnect.onState(PatchedReconnect.CONNECTING);

        assertStaysQuiet();
        assertTrue(networkCallbacks().isEmpty());
    }

    @Test
    public void turningTheSwitchOnWatchesAHangingConnection() {
        StuckReconnect.setEnabled(false);
        StuckReconnect.setEnabled(true);
        confirm(WIFI);

        pass(StuckWatch.FIRST_DELAY_MS);

        assertReconnects(1);
    }

    private void confirm(Network network) {
        for (NetworkCallback callback : networkCallbacks()) {
            callback.onCapabilitiesChanged(network, capabilities(network));
        }
    }

    private static NetworkCapabilities capabilities(Network network) {
        final NetworkCapabilities capabilities = ShadowNetworkCapabilities.newInstance();
        Shadows.shadowOf(capabilities)
            .addTransportType(
                    (network == MOBILE) ? NetworkCapabilities.TRANSPORT_CELLULAR : NetworkCapabilities.TRANSPORT_WIFI);
        return capabilities;
    }

    private void lose(Network network) {
        for (NetworkCallback callback : networkCallbacks()) {
            callback.onLost(network);
        }
    }

    private List<NetworkCallback> networkCallbacks() {
        return new ArrayList<>(Shadows.shadowOf(connectivity()).getNetworkCallbacks());
    }

    private ConnectivityManager connectivity() {
        return (ConnectivityManager) this.context.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

    private void assertStaysQuiet() {
        pass(StuckWatch.THIRD_DELAY_MS);
        assertReconnects(0);
    }

    private static void assertReconnects(int count) {
        assertEquals(count, RecordedConnections.RECONNECTS.size());
    }

    private static boolean isWakeLockHeld() {
        return ShadowPowerManager.getLatestWakeLock() != null && ShadowPowerManager.getLatestWakeLock().isHeld();
    }

    private static void pass(long millis) {
        ShadowLooper.idleMainLooper(millis, TimeUnit.MILLISECONDS);
    }

}
