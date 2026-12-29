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
package app.hxreborn.extension.protonvpn.disconnect;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.concurrent.TimeUnit;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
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
import org.robolectric.util.ReflectionHelpers;

import app.hxreborn.extension.proton.PatchedBuild;

@RunWith(RobolectricTestRunner.class)
@Config(shadows = { PatchedConnection.class, PatchedWarning.class })
public final class DisconnectWarningTest {

    private static final Object MANAGER = "manager";

    private static final String LAST_CONNECTION = "last connection";

    private final ForwardingReceiver receiver = new ForwardingReceiver();

    private Context context;

    @Before
    public void connect() {
        this.context = PatchedBuild.useApplicationContext();
        startNewProcess();
        PatchedConnection.lastIntent = LAST_CONNECTION;
        PatchedConnection.reconnectedTo = null;
        setNetworkOwner(null);
        this.context.registerReceiver(this.receiver, new IntentFilter());
        DisconnectWarning.onConnect(MANAGER);
        DisconnectWarning.onState(PatchedWarning.CONNECTED);
    }

    @After
    public void unregisterReceiver() {
        this.context.unregisterReceiver(this.receiver);
    }

    @Test
    public void warnsOnceWhenTheVpnEndsByItself() {
        DisconnectWarning.onState(PatchedWarning.DISABLED);
        assertNull(warning());

        pass(ConnectionWatch.ENDED_DELAY_MS);

        assertNotNull(warning());
        notificationManager().cancelAll();
        DisconnectWarning.onState(PatchedWarning.ERROR);
        pass(ConnectionWatch.RECOVERY_DELAY_MS);
        assertNull(warning());
        assertNull(checkAlarm());
    }

    @Test
    public void reconnectButtonRestoresTheLastConnection() throws PendingIntent.CanceledException {
        DisconnectWarning.onState(PatchedWarning.DISABLED);
        pass(ConnectionWatch.ENDED_DELAY_MS);

        warning().actions[0].actionIntent.send();
        ShadowLooper.idleMainLooper();

        assertEquals(LAST_CONNECTION, PatchedConnection.reconnectedTo);
        assertNull(warning());
    }

    @Test
    public void staysSilentWhenTheUserDisconnects() {
        DisconnectWarning.onUserDisconnect();
        DisconnectWarning.onState(PatchedWarning.DISABLED);

        assertStaysSilent();
    }

    @Test
    public void staysSilentAfterLogout() {
        DisconnectWarning.onDisconnecting(PatchedWarning.LOGOUT);
        DisconnectWarning.onState(PatchedWarning.DISABLED);

        assertStaysSilent();
    }

    @Test
    public void warnsWhenTheAppDisconnectsBecauseOfAnError() {
        DisconnectWarning.onDisconnecting("max sessions reached");
        DisconnectWarning.onState(PatchedWarning.DISABLED);

        pass(ConnectionWatch.ENDED_DELAY_MS);

        assertNotNull(warning());
    }

    @Test
    public void staysSilentWhenTheVpnComesBackInTime() {
        DisconnectWarning.onState(PatchedWarning.DISABLED);
        pass(ConnectionWatch.ENDED_DELAY_MS - 1);
        DisconnectWarning.onState(PatchedWarning.CONNECTED);

        assertStaysSilent();
    }

    @Test
    public void staysSilentWhileTheTunnelIsStillThere() {
        setNetworkOwner(Process.myUid());
        DisconnectWarning.onState(PatchedWarning.CONNECTING);

        assertStaysSilent();
    }

    @Test
    public void warnsWhenRecoveryHasNoTunnel() {
        DisconnectWarning.onState(PatchedWarning.CONNECTING);
        pass(ConnectionWatch.ENDED_DELAY_MS);
        assertNull(warning());

        pass(ConnectionWatch.RECOVERY_DELAY_MS);

        assertNotNull(warning());
    }

    @Test
    public void warnsWhenAnotherVpnTakesOver() {
        setNetworkOwner(Process.myUid() + 1);
        DisconnectWarning.onState(PatchedWarning.ERROR);

        pass(ConnectionWatch.ENDED_DELAY_MS);

        assertNotNull(warning());
    }

    @Test
    public void turningTheSwitchOffStopsEverything() {
        DisconnectWarning.setEnabled(false);
        DisconnectWarning.onState(PatchedWarning.DISABLED);

        assertStaysSilent();
        assertNull(checkAlarm());
    }

    @Test
    public void turningTheSwitchOnWatchesTheRunningConnection() {
        DisconnectWarning.setEnabled(false);
        DisconnectWarning.setEnabled(true);
        DisconnectWarning.onState(PatchedWarning.DISABLED);

        pass(ConnectionWatch.ENDED_DELAY_MS);

        assertNotNull(warning());
    }

    @Test
    public void ignoresTheTemporaryGuestConnection() {
        DisconnectWarning.onUserDisconnect();
        PatchedConnection.lastIntent = PatchedConnection.GUEST_HOLE;
        DisconnectWarning.onState(PatchedWarning.CONNECTED);
        DisconnectWarning.onState(PatchedWarning.DISABLED);

        assertStaysSilent();
    }

    @Test
    public void staysSilentWhenThePhoneShutsDown() {
        this.context.sendBroadcast(new Intent(Intent.ACTION_SHUTDOWN));
        ShadowLooper.idleMainLooper();
        DisconnectWarning.onState(PatchedWarning.DISABLED);

        assertStaysSilent();
    }

    @Test
    public void staysSilentWithoutNotifications() {
        Shadows.shadowOf(notificationManager()).setNotificationsEnabled(false);
        DisconnectWarning.onState(PatchedWarning.DISABLED);

        assertStaysSilent();
    }

    @Test
    public void theAlarmWarnsAfterAndroidClosedTheApp() throws PendingIntent.CanceledException {
        startNewProcess();

        checkAlarm().send();
        ShadowLooper.idleMainLooper();
        pass(ConnectionWatch.ENDED_DELAY_MS);

        assertNotNull(warning());
        assertEquals(1, warning().actions.length);
    }

    @Test
    public void theAlarmStaysSilentWhileConnected() throws PendingIntent.CanceledException {
        checkAlarm().send();
        ShadowLooper.idleMainLooper();

        assertStaysSilent();
        assertNotNull(checkAlarm());
        assertTrue(this.receiver.received);
    }

    @Test
    public void theAlarmStaysSilentAfterARestartOfThePhone() throws PendingIntent.CanceledException {
        Settings.Global.putInt(this.context.getContentResolver(), Settings.Global.BOOT_COUNT, 7);
        startNewProcess();

        checkAlarm().send();
        ShadowLooper.idleMainLooper();

        assertStaysSilent();
        assertNull(checkAlarm());
        assertTrue(this.receiver.received);
    }

    @Test
    public void theAlarmStaysSilentAfterAnAppUpdate() throws PendingIntent.CanceledException {
        Shadows.shadowOf(this.context.getPackageManager())
            .getInternalMutablePackageInfo(this.context.getPackageName()).lastUpdateTime += 1L;
        startNewProcess();

        checkAlarm().send();
        ShadowLooper.idleMainLooper();

        assertStaysSilent();
        assertTrue(this.receiver.received);
    }

    @Test
    public void theAlarmNeverWakesThePhone() {
        assertEquals(AlarmManager.ELAPSED_REALTIME, Shadows.shadowOf(alarmManager()).peekNextScheduledAlarm().type);
    }

    @Test
    public void theWarningMakesASoundOnItsOwnChannel() {
        assertEquals(NotificationManager.IMPORTANCE_HIGH,
                notificationManager().getNotificationChannel(DisconnectNotification.CHANNEL).getImportance());
        assertNotNull(notificationManager().getNotificationChannel(DisconnectNotification.CHANNEL).getSound());
    }

    private void startNewProcess() {
        ReflectionHelpers.setStaticField(DisconnectWarning.class, "watch", null);
        ReflectionHelpers.setStaticField(DisconnectWarning.class, "state", null);
        ReflectionHelpers.setStaticField(DisconnectWarning.class, "connectionManager", null);
    }

    private void setNetworkOwner(Integer uid) {
        final ConnectivityManager connectivity = (ConnectivityManager) this.context
            .getSystemService(Context.CONNECTIVITY_SERVICE);
        Shadows.shadowOf(connectivity).clearAllNetworks();
        if (uid == null) {
            return;
        }
        final NetworkCapabilities capabilities = ShadowNetworkCapabilities.newInstance();
        Shadows.shadowOf(capabilities).addTransportType(NetworkCapabilities.TRANSPORT_VPN);
        ReflectionHelpers.callInstanceMethod(capabilities, "setOwnerUid",
                ReflectionHelpers.ClassParameter.from(int.class, uid));
        final Network network = ShadowNetwork.newInstance(1);
        Shadows.shadowOf(connectivity).addNetwork(network, null);
        Shadows.shadowOf(connectivity).setNetworkCapabilities(network, capabilities);
    }

    private void assertStaysSilent() {
        pass(ConnectionWatch.RECOVERY_DELAY_MS);
        assertNull(warning());
    }

    private static void pass(long millis) {
        ShadowLooper.idleMainLooper(millis, TimeUnit.MILLISECONDS);
    }

    private Notification warning() {
        return Shadows.shadowOf(notificationManager()).getNotification(DisconnectNotification.NOTIFICATION_ID);
    }

    private PendingIntent checkAlarm() {
        return (Shadows.shadowOf(alarmManager()).peekNextScheduledAlarm() != null)
                ? Shadows.shadowOf(alarmManager()).peekNextScheduledAlarm().operation : null;
    }

    private AlarmManager alarmManager() {
        return (AlarmManager) this.context.getSystemService(Context.ALARM_SERVICE);
    }

    private NotificationManager notificationManager() {
        return (NotificationManager) this.context.getSystemService(Context.NOTIFICATION_SERVICE);
    }

}
