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
import java.net.BindException;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.util.Log;

import app.hxreborn.extension.deepseek.PatchSettings;
import app.hxreborn.extension.deepseek.localapi.LocalApi;
import app.hxreborn.extension.deepseek.localapi.chat.ChatBackend;
import app.hxreborn.extension.deepseek.localapi.settings.LocalApiSettings;
import app.hxreborn.extension.deepseek.localapi.settings.SavedCaptchaHold;

public final class LocalApiRunner implements LocalApiControl {

    private static final int NO_PORT = 0;

    private static final long CHECK_INTERVAL_MS = 60_000L;

    private static final long CLEANUP_CHECK_MS = 250L;

    private static final long CLEANUP_LIMIT_MS = 65_000L;

    private final Context context;

    private final LocalApiSettings settings = new LocalApiSettings();

    private final AwakeBackend backend;

    private final LocalApi api;

    private final Handler worker;

    private final Runnable matchSettings = this::matchSettings;

    private final Runnable checkListener = this::checkListener;

    private final Runnable hideAfterCleanup = this::hideAfterCleanup;

    private volatile ServerState state = ServerState.OFF;

    private long cleanupDeadlineMs;

    public LocalApiRunner(Context context, ChatBackend backend) {
        this.context = context;
        this.backend = new AwakeBackend(backend, () -> RequestWakeLock.acquire(context));
        this.api = new LocalApi(this.backend, this.settings, SystemClock::elapsedRealtime,
                (message) -> Log.w(PatchSettings.LOG_TAG, message), new SavedCaptchaHold());
        HandlerThread thread = new HandlerThread("hx-local-api-control");
        thread.start();
        this.worker = new Handler(thread.getLooper());
    }

    @Override
    public LocalApiStatus status() {
        ServerState current = this.state;
        int listeningPort = this.api.port();
        if (current == ServerState.LISTENING && listeningPort == NO_PORT) {
            current = ServerState.STARTING;
        }
        int port = (current == ServerState.LISTENING) ? listeningPort : this.settings.port();
        return new LocalApiStatus(current, port, this.api.lastFailure(),
                current == ServerState.LISTENING && LocalApiService.isRefused());
    }

    @Override
    public void apply() {
        if (PatchSettings.localApi() && this.state != ServerState.LISTENING) {
            this.state = ServerState.STARTING;
        }
        this.worker.removeCallbacks(this.matchSettings);
        this.worker.post(this.matchSettings);
    }

    public boolean hasForegroundService() {
        return LocalApiService.isInForeground();
    }

    private void matchSettings() {
        this.worker.removeCallbacks(this.checkListener);
        this.worker.removeCallbacks(this.hideAfterCleanup);
        boolean switchedOn = PatchSettings.localApi();
        BootReceiver.setEnabled(this.context, switchedOn);
        if (!switchedOn) {
            this.state = ServerState.OFF;
            this.api.stop();
            hideService();
            return;
        }
        int port = this.settings.port();
        ServerState reached = (port == this.api.port()) ? ServerState.LISTENING : restart(port);
        this.state = reached;
        if (reached != ServerState.LISTENING) {
            hideService();
            return;
        }
        LocalApiService.show(this.context, port);
        this.worker.postDelayed(this.checkListener, CHECK_INTERVAL_MS);
    }

    private ServerState restart(int port) {
        this.state = ServerState.STARTING;
        this.api.stop();
        try {
            this.api.start(port);
            Log.i(PatchSettings.LOG_TAG, "Local API server listens on port " + port);
            return ServerState.LISTENING;
        } catch (BindException ex) {
            Log.w(PatchSettings.LOG_TAG, "Local API server could not take port " + port, ex);
            return ServerState.PORT_TAKEN;
        } catch (IOException | IllegalArgumentException ex) {
            Log.w(PatchSettings.LOG_TAG, "Local API server could not start", ex);
            return ServerState.FAILED;
        }
    }

    private void hideService() {
        this.cleanupDeadlineMs = SystemClock.elapsedRealtime() + CLEANUP_LIMIT_MS;
        hideAfterCleanup();
    }

    private void hideAfterCleanup() {
        if (this.backend.hasUnfinishedRequests() && SystemClock.elapsedRealtime() < this.cleanupDeadlineMs) {
            this.worker.postDelayed(this.hideAfterCleanup, CLEANUP_CHECK_MS);
        } else {
            LocalApiService.hide();
        }
    }

    private void checkListener() {
        if (this.api.isRunning()) {
            this.worker.postDelayed(this.checkListener, CHECK_INTERVAL_MS);
        } else {
            matchSettings();
        }
    }

}
