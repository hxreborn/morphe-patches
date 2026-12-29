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

import java.io.IOException;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.Callable;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowSystemClock;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.localapi.chat.ChatFailure;
import app.hxreborn.extension.deepseek.localapi.chat.FailureKind;
import app.hxreborn.extension.deepseek.localapi.settings.AppliedLocalApi;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28, shadows = AppliedLocalApi.class)
public final class LocalApiRunnerTest {

    private static final long DEADLINE_MS = 10_000L;

    private static final long POLL_MS = 5L;

    private static final int PORT_OUT_OF_RANGE = 70_000;

    private static final int RAPID_ROUNDS = 20;

    private static final Duration CLEANUP_CHECK = Duration.ofMillis(250L);

    private static final Duration CLEANUP_LIMIT = Duration.ofSeconds(65L);

    private static final String CHAT = "{\"model\":\"fake-chat\","
            + "\"messages\":[{\"role\":\"user\",\"content\":\"Hi\"}]}";

    private static final String KEY = "sk-hx-first";

    private static final String NEXT_KEY = "sk-hx-second";

    private final Application application = RuntimeEnvironment.getApplication();

    private final RefusingContext context = new RefusingContext(this.application);

    private final HeldBackend backend = new HeldBackend();

    private LocalApiRunner runner;

    @Before
    public void createRunner() throws IOException {
        PatchSettings.initialize(this.application);
        PatchSettings.setText(PatchSettings.LOCAL_API_KEY, KEY);
        PatchSettings.setInteger(PatchSettings.LOCAL_API_PORT, freePort());
        this.context.refuses = false;
        this.runner = new LocalApiRunner(this.context, this.backend);
    }

    @After
    public void stopRunner() throws Exception {
        saveSwitch(false);
        this.runner.apply();
        awaitState(ServerState.OFF);
        LocalApiService.hide();
        ShadowLooper.idleMainLooper();
        this.application.getSharedPreferences(PatchSettings.PREFERENCES_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit();
    }

    private static int freePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            return socket.getLocalPort();
        }
    }

    private static void saveSwitch(boolean on) {
        PatchSettings.setEnabled(PatchSettings.LOCAL_API, on);
    }

    private void switchTo(boolean on) {
        saveSwitch(on);
        this.runner.apply();
    }

    private int startOnStoredPort() throws Exception {
        switchTo(true);
        awaitState(ServerState.LISTENING);
        return this.runner.status().port;
    }

    private void awaitState(ServerState state) throws Exception {
        await(state.name(), () -> this.runner.status().state == state);
    }

    private static void await(String expected, Callable<Boolean> condition) throws Exception {
        long endNs = System.nanoTime() + DEADLINE_MS * 1_000_000L;
        while (!condition.call()) {
            Assert.assertTrue("Never reached: " + expected, System.nanoTime() < endNs);
            ShadowLooper.idleMainLooper();
            Thread.sleep(POLL_MS);
        }
    }

    private static boolean isOpen(int port) throws IOException {
        try (Socket socket = new Socket("127.0.0.1", port)) {
            return socket.isConnected();
        } catch (ConnectException ex) {
            return false;
        }
    }

    private static int modelsStatus(int port, String key) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) URI.create("http://127.0.0.1:" + port + "/v1/models")
            .toURL()
            .openConnection();
        connection.setRequestProperty("Authorization", "Bearer " + key);
        return connection.getResponseCode();
    }

    @Test
    public void staysOffWhileTheSwitchIsOff() throws Exception {
        this.runner.apply();

        awaitState(ServerState.OFF);
        Assert.assertEquals(PatchSettings.integer(PatchSettings.LOCAL_API_PORT, 0), this.runner.status().port);
    }

    private int bootReceiverState() {
        return this.application.getPackageManager()
            .getComponentEnabledSetting(new ComponentName(this.application, BootReceiver.class));
    }

    @Test
    public void startsAtBootOnlyWhileTheSwitchIsOn() throws Exception {
        startOnStoredPort();
        Assert.assertEquals(PackageManager.COMPONENT_ENABLED_STATE_ENABLED, bootReceiverState());

        switchTo(false);
        awaitState(ServerState.OFF);

        await("disabled boot receiver", () -> bootReceiverState() == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT);
    }

    @Test
    public void reportsStartingAsSoonAsItIsSwitchedOn() {
        saveSwitch(true);

        this.runner.apply();

        Assert.assertNotEquals(ServerState.OFF, this.runner.status().state);
    }

    @Test
    public void listensOnTheStoredPortWhenSwitchedOn() throws Exception {
        int port = startOnStoredPort();

        Assert.assertEquals(PatchSettings.integer(PatchSettings.LOCAL_API_PORT, 0), port);
        Assert.assertEquals(HttpURLConnection.HTTP_OK, modelsStatus(port, KEY));
    }

    @Test
    public void reportsATakenPortAndStaysClosed() throws Exception {
        try (ServerSocket taken = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            PatchSettings.setInteger(PatchSettings.LOCAL_API_PORT, taken.getLocalPort());

            switchTo(true);

            awaitState(ServerState.PORT_TAKEN);
            Assert.assertEquals(taken.getLocalPort(), this.runner.status().port);
            Assert.assertNull(Shadows.shadowOf(this.application).peekNextStartedService());
        }
    }

    @Test
    public void closesTheOldPortWhenTheChangedOneIsTaken() throws Exception {
        int before = startOnStoredPort();
        try (ServerSocket taken = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            PatchSettings.setInteger(PatchSettings.LOCAL_API_PORT, taken.getLocalPort());

            this.runner.apply();

            awaitState(ServerState.PORT_TAKEN);
            Assert.assertFalse(isOpen(before));
        }
    }

    @Test
    public void startsOnAnotherPortAfterATakenOne() throws Exception {
        try (ServerSocket taken = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            PatchSettings.setInteger(PatchSettings.LOCAL_API_PORT, taken.getLocalPort());
            switchTo(true);
            awaitState(ServerState.PORT_TAKEN);
            int changed = freePort();
            PatchSettings.setInteger(PatchSettings.LOCAL_API_PORT, changed);

            this.runner.apply();

            awaitState(ServerState.LISTENING);
            Assert.assertTrue(isOpen(changed));
        }
    }

    @Test
    public void startsTheServiceOnceTheServerListens() throws Exception {
        startOnStoredPort();
        ShadowLooper.idleMainLooper();

        await("service start", () -> {
            Intent started = Shadows.shadowOf(this.application).peekNextStartedService();
            return started != null && LocalApiService.class.getName().equals(started.getComponent().getClassName());
        });
        Assert.assertFalse(this.runner.status().mayBeStoppedInBackground);
    }

    private LocalApiService enterForeground() {
        LocalApiService service = Robolectric.buildService(LocalApiService.class).create().get();
        service.onStartCommand(new Intent(), 0, 1);
        return service;
    }

    private static void openChat(int port) {
        Thread client = new Thread(() -> {
            try {
                HttpURLConnection connection = (HttpURLConnection) URI
                    .create("http://127.0.0.1:" + port + "/v1/chat/completions")
                    .toURL()
                    .openConnection();
                connection.setRequestProperty("Authorization", "Bearer " + KEY);
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);
                connection.getOutputStream().write(CHAT.getBytes(StandardCharsets.UTF_8));
                connection.getResponseCode();
            } catch (IOException ex) {
                Assert.assertNotNull(ex);
            }
        });
        client.setDaemon(true);
        client.start();
    }

    private static boolean hasStoppedAfter(Duration step, LocalApiService service) {
        ShadowSystemClock.advanceBy(step);
        ShadowLooper.idleMainLooper();
        return Shadows.shadowOf(service).isStoppedBySelf();
    }

    @Test
    public void hasNoForegroundServiceBeforeAndroidStartedIt() throws Exception {
        startOnStoredPort();
        ShadowLooper.idleMainLooper();
        Assert.assertFalse(this.runner.hasForegroundService());

        enterForeground();

        Assert.assertTrue(this.runner.hasForegroundService());
    }

    @Test
    public void keepsTheServiceUntilACancelledRequestHasEnded() throws Exception {
        int port = startOnStoredPort();
        ShadowLooper.idleMainLooper();
        LocalApiService service = enterForeground();
        openChat(port);
        await("sent request", () -> this.backend.sink != null);

        switchTo(false);

        await("cancelled request", () -> this.backend.cancelled);
        Assert.assertFalse(hasStoppedAfter(CLEANUP_CHECK, service));
        Assert.assertTrue(this.runner.hasForegroundService());

        this.backend.sink.failed(new ChatFailure(FailureKind.CANCELLED, "Cancelled"));

        await("stopped service", () -> hasStoppedAfter(CLEANUP_CHECK, service));
    }

    @Test
    public void leavesARequestThatNeverEnds() throws Exception {
        int port = startOnStoredPort();
        ShadowLooper.idleMainLooper();
        LocalApiService service = enterForeground();
        openChat(port);
        await("sent request", () -> this.backend.sink != null);
        switchTo(false);
        await("cancelled request", () -> this.backend.cancelled);

        await("stopped service", () -> hasStoppedAfter(CLEANUP_LIMIT, service));
    }

    @Test
    public void closesThePortWhenSwitchedOff() throws Exception {
        int port = startOnStoredPort();

        switchTo(false);

        awaitState(ServerState.OFF);
        await("closed port", () -> !isOpen(port));
    }

    @Test
    public void movesToAChangedPort() throws Exception {
        int before = startOnStoredPort();
        int changed = freePort();
        PatchSettings.setInteger(PatchSettings.LOCAL_API_PORT, changed);

        this.runner.apply();

        await("changed port", () -> this.runner.status().port == changed);
        awaitState(ServerState.LISTENING);
        Assert.assertTrue(isOpen(changed));
        Assert.assertFalse(isOpen(before));
    }

    @Test
    public void endsInTheLastStateAfterRapidChanges() throws Exception {
        for (int round = 0; round < RAPID_ROUNDS; round++) {
            switchTo(true);
            switchTo(false);
        }
        int port = startOnStoredPort();

        Assert.assertTrue(isOpen(port));

        switchTo(true);
        switchTo(false);
        awaitState(ServerState.OFF);
        await("closed port", () -> !isOpen(port));
    }

    @Test
    public void reportsAFailedStart() throws Exception {
        PatchSettings.setInteger(PatchSettings.LOCAL_API_PORT, PORT_OUT_OF_RANGE);

        switchTo(true);

        awaitState(ServerState.FAILED);
    }

    @Test
    public void startsAgainAfterAFailedStart() throws Exception {
        PatchSettings.setInteger(PatchSettings.LOCAL_API_PORT, PORT_OUT_OF_RANGE);
        switchTo(true);
        awaitState(ServerState.FAILED);
        PatchSettings.setInteger(PatchSettings.LOCAL_API_PORT, freePort());

        this.runner.apply();

        awaitState(ServerState.LISTENING);
    }

    @Test
    public void keepsListeningWhenAndroidRefusesTheService() throws Exception {
        this.context.refuses = true;

        int port = startOnStoredPort();

        await("refused service", () -> this.runner.status().mayBeStoppedInBackground);
        Assert.assertEquals(HttpURLConnection.HTTP_OK, modelsStatus(port, KEY));
    }

    @Test
    public void reportsNoBackgroundLimitOnceSwitchedOffAfterARefusal() throws Exception {
        this.context.refuses = true;
        startOnStoredPort();
        await("refused service", () -> this.runner.status().mayBeStoppedInBackground);

        switchTo(false);

        awaitState(ServerState.OFF);
        Assert.assertFalse(this.runner.status().mayBeStoppedInBackground);
    }

    @Test
    public void triesTheRefusedServiceAgainOnTheNextApply() throws Exception {
        this.context.refuses = true;
        startOnStoredPort();
        await("refused service", () -> this.runner.status().mayBeStoppedInBackground);
        this.context.refuses = false;

        this.runner.apply();

        await("started service", () -> !this.runner.status().mayBeStoppedInBackground);
        Assert.assertNotNull(Shadows.shadowOf(this.application).peekNextStartedService());
    }

    @Test
    public void acceptsAReplacedKeyWithoutRestart() throws Exception {
        int port = startOnStoredPort();

        PatchSettings.setText(PatchSettings.LOCAL_API_KEY, NEXT_KEY);

        Assert.assertEquals(HttpURLConnection.HTTP_UNAUTHORIZED, modelsStatus(port, KEY));
        Assert.assertEquals(HttpURLConnection.HTTP_OK, modelsStatus(port, NEXT_KEY));
    }

}
