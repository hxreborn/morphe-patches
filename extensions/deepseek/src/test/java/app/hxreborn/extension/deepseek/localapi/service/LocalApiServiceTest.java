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
package app.hxreborn.extension.deepseek.localapi.service;

import android.app.Application;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ServiceController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowService;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.localapi.settings.AppliedLocalApi;
import app.hxreborn.extension.deepseek.localapi.settings.LocalApiControls;
import app.hxreborn.extension.deepseek.settings.PatchesSettingsActivity;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = AppliedLocalApi.class)
public final class LocalApiServiceTest {

    private static final int MARSHMALLOW = 23;

    private static final int PIE = 28;

    private static final int TIRAMISU = 33;

    private static final int UPSIDE_DOWN_CAKE = 34;

    private static final int PORT = 8765;

    private static final int CHANGED_PORT = 9000;

    private final Application application = RuntimeEnvironment.getApplication();

    private final RecordedControl control = new RecordedControl();

    private ServiceController<LocalApiService> controller;

    @Before
    public void createService() {
        PatchSettings.initialize(this.application);
        PatchSettings.setEnabled(PatchSettings.LOCAL_API, true);
        LocalApiControls.set(this.control);
        this.controller = Robolectric.buildService(LocalApiService.class).create();
    }

    @After
    public void clearState() {
        LocalApiService.hide();
        ShadowLooper.idleMainLooper();
        this.controller.destroy();
        this.application.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    private void show(int port) {
        LocalApiService.show(this.application, port);
        ShadowLooper.idleMainLooper();
    }

    private int start(Intent intent, int startId) {
        return this.controller.get().onStartCommand(intent, 0, startId);
    }

    private int startListening() {
        show(PORT);
        return start(new Intent(), 1);
    }

    private ShadowService shadow() {
        return Shadows.shadowOf(this.controller.get());
    }

    private Notification notification() {
        return shadow().getLastForegroundNotification();
    }

    private static String text(Notification notification, String extra) {
        return String.valueOf(notification.extras.getCharSequence(extra));
    }

    private static Intent stopIntent(Notification notification) {
        return Shadows.shadowOf(notification.actions[0].actionIntent).getSavedIntent();
    }

    @Test
    @Config(sdk = { MARSHMALLOW, PIE, TIRAMISU, UPSIDE_DOWN_CAKE })
    public void showsTheAddressWhileListening() {
        Assert.assertEquals(Service.START_STICKY, startListening());

        Assert.assertEquals("Local API is on", text(notification(), Notification.EXTRA_TITLE));
        Assert.assertEquals("Apps on this phone can use it at 127.0.0.1:8765",
                text(notification(), Notification.EXTRA_TEXT));
        Assert.assertNotEquals(0, notification().flags & Notification.FLAG_ONGOING_EVENT);
        Assert.assertFalse(shadow().isStoppedBySelf());
    }

    @Test
    public void updatesTheAddressWhenThePortChanges() {
        startListening();

        show(CHANGED_PORT);

        Assert.assertEquals("Apps on this phone can use it at 127.0.0.1:9000",
                text(notification(), Notification.EXTRA_TEXT));
    }

    @Test
    public void opensTheLocalApiPageOnTap() {
        startListening();

        Intent page = Shadows.shadowOf(notification().contentIntent).getSavedIntent();

        Assert.assertEquals(PatchesSettingsActivity.class.getName(), page.getComponent().getClassName());
        Assert.assertTrue(page.getBooleanExtra(PatchesSettingsActivity.OPEN_LOCAL_API, false));
    }

    @Test
    public void turnsTheStoredSwitchOffFromTheStopAction() {
        startListening();

        start(stopIntent(notification()), 2);

        Assert.assertFalse(PatchSettings.localApi());
        Assert.assertEquals(1, this.control.applies);
    }

    @Test
    public void stopsAfterAStopActionThatStartedTheService() {
        start(new Intent(this.application, LocalApiService.class).setAction(LocalApiService.ACTION_STOP), 1);

        Assert.assertFalse(PatchSettings.localApi());
        Assert.assertTrue(shadow().isStoppedBySelf());
    }

    @Test
    public void leavesOnceTheServerStopped() {
        startListening();

        LocalApiService.hide();
        ShadowLooper.idleMainLooper();

        Assert.assertTrue(shadow().isForegroundStopped());
        Assert.assertTrue(shadow().getNotificationShouldRemoved());
        Assert.assertTrue(shadow().isStoppedBySelf());
    }

    @Test
    public void entersTheForegroundBeforeLeavingWhenTheServerStoppedFirst() {
        show(PORT);
        LocalApiService.hide();
        ShadowLooper.idleMainLooper();

        int result = start(new Intent(), 1);

        Assert.assertEquals(Service.START_NOT_STICKY, result);
        Assert.assertNotNull(this.application.getSystemService(NotificationManager.class)
            .getNotificationChannel(LocalApiNotification.CHANNEL_ID));
        Assert.assertTrue(shadow().isStoppedBySelf());
    }

    @Test
    public void stopsAfterASystemRestartWithTheSwitchOff() {
        PatchSettings.setEnabled(PatchSettings.LOCAL_API, false);

        int result = start(null, 1);

        Assert.assertEquals(Service.START_NOT_STICKY, result);
        Assert.assertEquals(0, this.control.applies);
        Assert.assertTrue(shadow().isStoppedBySelf());
    }

    @Test
    public void startsTheServerAfterASystemRestartWithTheSwitchOn() {
        int result = start(null, 1);

        Assert.assertEquals(Service.START_STICKY, result);
        Assert.assertEquals(1, this.control.applies);
        Assert.assertEquals("Local API is starting", text(notification(), Notification.EXTRA_TITLE));
        Assert.assertFalse(shadow().isStoppedBySelf());
    }

    @Test
    public void stopsAfterASystemRestartWithoutARunner() {
        this.control.state = ServerState.OFF;

        start(null, 1);

        Assert.assertTrue(shadow().isStoppedBySelf());
    }

    @Test
    public void isInTheForegroundOnlyWhileItRuns() {
        show(PORT);
        Assert.assertFalse(LocalApiService.isInForeground());

        start(new Intent(), 1);
        Assert.assertTrue(LocalApiService.isInForeground());

        LocalApiService.hide();
        ShadowLooper.idleMainLooper();
        Assert.assertFalse(LocalApiService.isInForeground());
    }

    @Test
    public void leavesTheForegroundWhenAndroidDestroysIt() {
        startListening();

        this.controller.get().onDestroy();

        Assert.assertFalse(LocalApiService.isInForeground());
    }

    @Test
    public void appliesTheSettingsAfterAReboot() {
        new BootReceiver().onReceive(this.application, new Intent(Intent.ACTION_BOOT_COMPLETED));

        Assert.assertEquals(1, this.control.applies);
    }

    @Test
    public void stopsWhenAndroidRefusesTheForeground() {
        show(PORT);
        shadow().setThrowInStartForeground(new IllegalStateException("Not allowed"));

        int result = start(new Intent(), 1);

        Assert.assertEquals(Service.START_NOT_STICKY, result);
        Assert.assertTrue(LocalApiService.isRefused());
        Assert.assertFalse(LocalApiService.isInForeground());
        Assert.assertTrue(shadow().isStoppedBySelf());
    }

}
