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
package app.hxreborn.extension.protonvpn.wifi;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import android.app.AlarmManager;
import android.app.AppOpsManager;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.os.Process;
import android.os.SystemClock;
import android.provider.Settings;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlarmManager;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowNetwork;
import org.robolectric.shadows.ShadowNetworkCapabilities;
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.proton.PatchedBuild;
import app.hxreborn.extension.protonvpn.connection.VpnConnection;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { PatchedVpnReceivers.class, PatchedDefaultConnection.class, PatchedWifiConnect.class })
public final class WifiConnectTest {

    private static final int HOME = 1;

    private static final int CAFE = 2;

    private static final int VPN = 9;

    private static final int PASSWORD = WifiInfo.SECURITY_TYPE_PSK;

    private static final int NO_PASSWORD = WifiInfo.SECURITY_TYPE_OPEN;

    private static final int PREFIX_LENGTH = 24;

    private static final long SHORT_LOSS_MS = 20_000L;

    private static final Object ANY_SERVER = "server";

    private Context context;

    private int lastNetId = 100;

    @Before
    public void signIn() throws IOException {
        this.context = PatchedBuild.useApplicationContext();
        startNewProcess();
        leaveWifi();
        writeSignedIn(true);
        setVpnAllowed(true);
        this.context.registerReceiver(new SignalReceiver(), new IntentFilter());
        WifiConnect.onState(PatchedWifiConnect.DISABLED);
    }

    @Test
    public void staysOffUntilTurnedOn() {
        joinWifi(HOME, PASSWORD);
        startApp();

        assertEquals(WifiConnectMode.OFF, WifiConnect.mode());
        assertEquals(0, connects());
        assertNull(nextAlarm());
    }

    @Test
    public void connectsWhenThePhoneJoinsWifi() {
        WifiConnect.setMode(WifiConnectMode.ANY);
        assertEquals(0, connects());

        joinWifi(HOME, PASSWORD);
        signal(WifiSignal.JOINED);

        assertEquals(1, connects());
    }

    @Test
    public void connectsAtOnceWhenTurnedOnWhileOnWifi() {
        joinWifi(HOME, PASSWORD);

        WifiConnect.setMode(WifiConnectMode.ANY);

        assertEquals(1, connects());
    }

    @Test
    public void waitsUntilTheNetworkHasInternet() {
        WifiConnect.setMode(WifiConnectMode.ANY);
        final Network network = joinWifi(CAFE, NO_PASSWORD);
        setCapabilities(network, NO_PASSWORD, false);
        signal(WifiSignal.CHECK);
        assertEquals(0, connects());

        setCapabilities(network, NO_PASSWORD, true);
        signal(WifiSignal.JOINED);

        assertEquals(1, connects());
    }

    @Test
    public void ignoresNetworksWithAPasswordWhenLimited() {
        WifiConnect.setMode(WifiConnectMode.WITHOUT_PASSWORD);
        joinWifi(HOME, PASSWORD);
        signal(WifiSignal.JOINED);
        assertEquals(0, connects());

        joinWifi(CAFE, NO_PASSWORD);
        signal(WifiSignal.CHECK);

        assertEquals(1, connects());
    }

    @Test
    @Config(sdk = 30)
    public void offersNoPasswordChoiceBeforeAndroid12() {
        WifiConnect.setMode(WifiConnectMode.WITHOUT_PASSWORD);

        assertFalse(WifiConnectMode.WITHOUT_PASSWORD.isAvailable());
        assertEquals(WifiConnectMode.OFF, WifiConnect.mode());
    }

    @Test
    public void respectsADisconnectUntilTheNextVisit() {
        connectAtHome();
        disconnectByUser();

        signal(WifiSignal.CHECK);
        signal(WifiSignal.MOBILE_DATA);
        startNewProcess();
        startApp();
        assertEquals(1, connects());

        loseWifi(SHORT_LOSS_MS);
        joinWifi(HOME, PASSWORD);
        signal(WifiSignal.JOINED);
        assertEquals(1, connects());

        loseWifi(WifiVisit.ENDS_AFTER_MS);
        joinWifi(HOME, PASSWORD);
        signal(WifiSignal.JOINED);
        assertEquals(2, connects());
    }

    @Test
    public void anotherNetworkIsANewVisit() {
        connectAtHome();
        disconnectByUser();

        joinWifi(CAFE, PASSWORD);
        signal(WifiSignal.CHECK);

        assertEquals(2, connects());
    }

    @Test
    public void aRestartOfThePhoneIsANewVisit() {
        connectAtHome();
        disconnectByUser();
        Settings.Global.putInt(this.context.getContentResolver(), Settings.Global.BOOT_COUNT, 7);
        startNewProcess();

        startApp();

        assertEquals(2, connects());
    }

    @Test
    public void staysAwayFromOtherVpnApps() {
        WifiConnect.setMode(WifiConnectMode.ANY);
        joinWifi(HOME, PASSWORD);
        addVpnNetwork();
        signal(WifiSignal.JOINED);

        assertEquals(0, connects());
    }

    @Test
    public void doesNothingWithoutPermissionOrAccount() throws IOException {
        WifiConnect.setMode(WifiConnectMode.ANY);
        setVpnAllowed(false);
        joinWifi(HOME, PASSWORD);
        signal(WifiSignal.JOINED);
        setVpnAllowed(true);
        writeSignedIn(false);
        joinWifi(CAFE, PASSWORD);
        signal(WifiSignal.CHECK);
        assertTrue(tileStateFile().delete());
        joinWifi(HOME, PASSWORD);
        signal(WifiSignal.CHECK);

        assertEquals(0, connects());
    }

    @Test
    public void keepsAConnectionThatIsAlreadyRunning() {
        WifiConnect.setMode(WifiConnectMode.ANY);
        WifiConnect.setDisconnectOnLeavingEnabled(true);
        WifiConnect.onConnect(ANY_SERVER);
        WifiConnect.onState(PatchedWifiConnect.CONNECTED);
        joinWifi(HOME, PASSWORD);
        signal(WifiSignal.JOINED);
        loseWifi(WifiVisit.ENDS_AFTER_MS);

        assertEquals(0, connects());
        assertEquals(0, disconnects());
    }

    @Test
    public void endsItsOwnConnectionAfterLeaving() {
        WifiConnect.setDisconnectOnLeavingEnabled(true);
        connectAtHome();

        loseWifi(SHORT_LOSS_MS);
        assertEquals(0, disconnects());
        loseWifi(WifiVisit.ENDS_AFTER_MS);

        assertEquals(1, disconnects());
    }

    @Test
    public void keepsItsConnectionWithoutTheSecondSwitch() {
        connectAtHome();

        loseWifi(WifiVisit.ENDS_AFTER_MS);

        assertEquals(0, disconnects());
    }

    @Test
    public void keepsItsConnectionOnTheNextMatchingNetwork() {
        WifiConnect.setDisconnectOnLeavingEnabled(true);
        connectAtHome();

        joinWifi(CAFE, PASSWORD);
        signal(WifiSignal.CHECK);
        assertEquals(0, disconnects());
        loseWifi(WifiVisit.ENDS_AFTER_MS);

        assertEquals(1, connects());
        assertEquals(1, disconnects());
    }

    @Test
    public void endsItsConnectionOnANetworkThatDoesNotMatch() {
        WifiConnect.setDisconnectOnLeavingEnabled(true);
        WifiConnect.setMode(WifiConnectMode.WITHOUT_PASSWORD);
        joinWifi(CAFE, NO_PASSWORD);
        signal(WifiSignal.JOINED);
        connected();

        joinWifi(HOME, PASSWORD);
        signal(WifiSignal.CHECK);

        assertEquals(1, disconnects());
    }

    @Test
    public void aLaterConnectionOfTheUserIsNotEnded() {
        WifiConnect.setDisconnectOnLeavingEnabled(true);
        connectAtHome();
        disconnectByUser();
        connected();

        loseWifi(WifiVisit.ENDS_AFTER_MS);

        assertEquals(0, disconnects());
    }

    @Test
    public void aRestoredConnectionStaysItsOwn() {
        WifiConnect.setDisconnectOnLeavingEnabled(true);
        connectAtHome();
        startNewProcess();
        WifiConnect.onConnectionRestore();
        connected();

        loseWifi(WifiVisit.ENDS_AFTER_MS);

        assertEquals(1, disconnects());
    }

    @Test
    public void anAutomaticReconnectKeepsTheConnectionItsOwn() {
        WifiConnect.setDisconnectOnLeavingEnabled(true);
        connectAtHome();
        VpnConnection.reconnect(null, ANY_SERVER, null);

        loseWifi(WifiVisit.ENDS_AFTER_MS);

        assertEquals(1, disconnects());
    }

    @Test
    public void turningItOffStopsEverySignal() {
        connectAtHome();

        WifiConnect.setMode(WifiConnectMode.OFF);

        assertNull(nextAlarm());
        assertEquals(0, disconnects());
        joinWifi(CAFE, PASSWORD);
        signal(WifiSignal.JOINED);
        assertEquals(1, connects());
    }

    @Test
    public void theCheckNeverWakesThePhone() {
        connectAtHome();

        assertEquals(AlarmManager.ELAPSED_REALTIME, nextAlarm().getType());
    }

    @Test
    public void aCheckOfTheClosedAppKeepsTheLongInterval() {
        connectAtHome();
        assertEquals(WifiSignals.FIRST_CHECK_MS, untilNextCheck());
        startNewProcess();

        signal(WifiSignal.CHECK);
        startApp();

        assertEquals(WifiSignals.CHECK_INTERVAL_MS, untilNextCheck());
    }

    @Test
    public void aGuestConnectionLeavesTheOwnerAlone() {
        WifiConnect.setDisconnectOnLeavingEnabled(true);
        connectAtHome();
        WifiConnect.onConnect(PatchedVpnReceivers.GUEST_HOLE);

        loseWifi(WifiVisit.ENDS_AFTER_MS);

        assertEquals(1, disconnects());
    }

    private void startApp() {
        WifiConnect.onApplicationStart((Application) this.context);
        ShadowLooper.idleMainLooper();
    }

    private long untilNextCheck() {
        return nextAlarm().getTriggerAtMs() - SystemClock.elapsedRealtime();
    }

    private void connectAtHome() {
        if (WifiConnect.mode() == WifiConnectMode.OFF) {
            WifiConnect.setMode(WifiConnectMode.ANY);
        }
        joinWifi(HOME, PASSWORD);
        signal(WifiSignal.JOINED);
        connected();
    }

    private static void connected() {
        WifiConnect.onConnect(ANY_SERVER);
        WifiConnect.onState(PatchedWifiConnect.CONNECTED);
    }

    private static void disconnectByUser() {
        WifiConnect.onUserDisconnect();
        WifiConnect.onState(PatchedWifiConnect.DISABLED);
    }

    private void loseWifi(long durationMs) {
        leaveWifi();
        signal(WifiSignal.MOBILE_DATA);
        ShadowLooper.idleMainLooper(durationMs, TimeUnit.MILLISECONDS);
        signal(WifiSignal.CHECK);
    }

    private void leaveWifi() {
        Shadows.shadowOf(connectivity()).clearAllNetworks();
    }

    private Network joinWifi(int place, int securityType) {
        leaveWifi();
        this.lastNetId++;
        final Network network = ShadowNetwork.newInstance(this.lastNetId);
        Shadows.shadowOf(connectivity()).addNetwork(network, null);
        setCapabilities(network, securityType, true);
        final LinkProperties link = new LinkProperties();
        link.setLinkAddresses(Collections.singletonList(address(place)));
        Shadows.shadowOf(connectivity()).setLinkProperties(network, link);
        return network;
    }

    private void setCapabilities(Network network, int securityType, boolean validated) {
        final NetworkCapabilities capabilities = ShadowNetworkCapabilities.newInstance();
        Shadows.shadowOf(capabilities).addTransportType(NetworkCapabilities.TRANSPORT_WIFI);
        Shadows.shadowOf(capabilities).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        Shadows.shadowOf(capabilities).addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN);
        if (validated) {
            Shadows.shadowOf(capabilities).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        }
        Shadows.shadowOf(capabilities)
            .setTransportInfo(new WifiInfo.Builder().setCurrentSecurityType(securityType).build());
        Shadows.shadowOf(connectivity()).setNetworkCapabilities(network, capabilities);
    }

    private void addVpnNetwork() {
        final NetworkCapabilities capabilities = ShadowNetworkCapabilities.newInstance();
        Shadows.shadowOf(capabilities).addTransportType(NetworkCapabilities.TRANSPORT_VPN);
        final Network network = ShadowNetwork.newInstance(VPN);
        Shadows.shadowOf(connectivity()).addNetwork(network, null);
        Shadows.shadowOf(connectivity()).setNetworkCapabilities(network, capabilities);
    }

    private static LinkAddress address(int place) {
        try {
            return ReflectionHelpers.callConstructor(LinkAddress.class,
                    ReflectionHelpers.ClassParameter.from(InetAddress.class,
                            InetAddress.getByAddress(new byte[] { 10, 0, (byte) place, 20 })),
                    ReflectionHelpers.ClassParameter.from(int.class, PREFIX_LENGTH));
        } catch (UnknownHostException ex) {
            throw new AssertionError(ex);
        }
    }

    private void signal(WifiSignal signal) {
        WifiConnect.onReceive(null, this.context, new Intent(signal.action()));
        ShadowLooper.idleMainLooper();
    }

    private void startNewProcess() {
        ReflectionHelpers.setStaticField(WifiConnect.class, "watch", null);
        ReflectionHelpers.setStaticField(WifiConnect.class, "vpnState", null);
    }

    private void setVpnAllowed(boolean allowed) {
        final AppOpsManager operations = (AppOpsManager) this.context.getSystemService(Context.APP_OPS_SERVICE);
        Shadows.shadowOf(operations)
            .setMode("android:activate_vpn", Process.myUid(), this.context.getPackageName(),
                    (allowed) ? AppOpsManager.MODE_ALLOWED : AppOpsManager.MODE_IGNORED);
    }

    private void writeSignedIn(boolean signedIn) throws IOException {
        final File file = tileStateFile();
        file.getParentFile().mkdirs();
        try (OutputStream output = new FileOutputStream(file)) {
            output.write(("{\"state\":\"Disabled\",\"isLoggedIn\":" + signedIn + "}").getBytes("UTF-8"));
        }
    }

    private File tileStateFile() {
        return new File(this.context.getFilesDir(), DefaultConnection.TILE_STATE_FILE);
    }

    private int connects() {
        return broadcasts(DefaultConnection.ACTION_CONNECT);
    }

    private int disconnects() {
        return broadcasts(DefaultConnection.ACTION_DISCONNECT);
    }

    private int broadcasts(String action) {
        int count = 0;
        for (Intent intent : Shadows.shadowOf((Application) this.context).getBroadcastIntents()) {
            if (action.equals(intent.getAction())) {
                count++;
            }
        }
        return count;
    }

    private ShadowAlarmManager.ScheduledAlarm nextAlarm() {
        return Shadows.shadowOf((AlarmManager) this.context.getSystemService(Context.ALARM_SERVICE))
            .peekNextScheduledAlarm();
    }

    private ConnectivityManager connectivity() {
        return (ConnectivityManager) this.context.getSystemService(Context.CONNECTIVITY_SERVICE);
    }

}
