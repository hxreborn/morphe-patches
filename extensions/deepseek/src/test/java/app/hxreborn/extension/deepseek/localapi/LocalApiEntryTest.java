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
package app.hxreborn.extension.deepseek.localapi;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.concurrent.TimeUnit;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;
import org.robolectric.shadows.ShadowLooper;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.localapi.service.LocalApiRunner;
import app.hxreborn.extension.deepseek.localapi.service.ServerState;
import app.hxreborn.extension.deepseek.localapi.settings.AppliedLocalApi;
import app.hxreborn.extension.deepseek.localapi.settings.LocalApiControls;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = AppliedLocalApi.class)
public final class LocalApiEntryTest {

    private static final long DEADLINE_MS = 10_000L;

    private static final long POLL_MS = 5L;

    private static final long QUIET_MS = 200L;

    private static final long LEFTOVER_CHECK_DELAY_MS = 10_000L;

    private static final String LEFTOVER_RETRY = "Local API could not delete an earlier chat and will try again later";

    private final Application application = RuntimeEnvironment.getApplication();

    @Before
    public void prepareSettings() throws IOException {
        PatchSettings.initialize(this.application);
        PatchSettings.setInteger(PatchSettings.LOCAL_API_PORT, freePort());
    }

    @After
    public void stopServer() throws InterruptedException {
        PatchSettings.setEnabled(PatchSettings.LOCAL_API, false);
        LocalApiControls.get().apply();
        awaitState(ServerState.OFF);
        this.application.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    @Test
    public void installKeepsServerOffWhileSwitchIsOff() {
        LocalApiEntry.install(this.application);

        ShadowLooper.idleMainLooper();

        Assert.assertTrue(LocalApiControls.get() instanceof LocalApiRunner);
        Assert.assertEquals(ServerState.OFF, LocalApiControls.get().status().state);
    }

    @Test
    public void installStartsServerWhenSwitchIsOn() throws InterruptedException {
        PatchSettings.setEnabled(PatchSettings.LOCAL_API, true);

        LocalApiEntry.install(this.application);

        awaitState(ServerState.LISTENING);
    }

    @Test
    public void resumedActivityAppliesChangedSwitch() throws InterruptedException {
        LocalApiEntry.install(this.application);
        PatchSettings.setEnabled(PatchSettings.LOCAL_API, true);

        Robolectric.buildActivity(Activity.class).setup();

        awaitState(ServerState.LISTENING);
    }

    @Test
    public void resumedActivityRetriesLeftoverChatsWhileSwitchIsOff() throws InterruptedException {
        storeLeftoverChat();
        LocalApiEntry.install(this.application);
        Robolectric.buildActivity(Activity.class).setup();

        ShadowLooper.idleMainLooper(LEFTOVER_CHECK_DELAY_MS, TimeUnit.MILLISECONDS);

        awaitWarning(LEFTOVER_RETRY);
        Assert.assertEquals(ServerState.OFF, LocalApiControls.get().status().state);
    }

    @Test
    public void leftoverChatsWaitForAnActivityWhileSwitchIsOff() throws InterruptedException {
        storeLeftoverChat();
        LocalApiEntry.install(this.application);

        ShadowLooper.idleMainLooper(LEFTOVER_CHECK_DELAY_MS, TimeUnit.MILLISECONDS);
        Thread.sleep(QUIET_MS);

        Assert.assertFalse(hasWarning(LEFTOVER_RETRY));
    }

    private void storeLeftoverChat() {
        PatchSettings.setText(PatchSettings.LOCAL_API_OWNED_SESSIONS, "account-1/a\n");
    }

    private static boolean hasWarning(String message) {
        for (ShadowLog.LogItem item : ShadowLog.getLogsForTag(PatchSettings.LOG_TAG)) {
            if (message.equals(item.msg)) {
                return true;
            }
        }
        return false;
    }

    private static void awaitWarning(String message) throws InterruptedException {
        long endNs = System.nanoTime() + DEADLINE_MS * 1_000_000L;
        while (!hasWarning(message)) {
            Assert.assertTrue("Never logged: " + message, System.nanoTime() < endNs);
            Thread.sleep(POLL_MS);
        }
    }

    private static void awaitState(ServerState state) throws InterruptedException {
        long endNs = System.nanoTime() + DEADLINE_MS * 1_000_000L;
        while (LocalApiControls.get().status().state != state) {
            Assert.assertTrue("Never reached: " + state, System.nanoTime() < endNs);
            ShadowLooper.idleMainLooper();
            Thread.sleep(POLL_MS);
        }
    }

    private static int freePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            return socket.getLocalPort();
        }
    }

}
