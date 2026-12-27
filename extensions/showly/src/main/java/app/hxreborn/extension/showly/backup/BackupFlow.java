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
package app.hxreborn.extension.showly.backup;

import java.io.IOException;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import org.json.JSONException;

import app.hxreborn.extension.showly.PatchSettings;

abstract class BackupFlow {

    private static final String WORKER_NAME = "hxShowlyBackup";

    protected final Activity activity;

    protected final Context context;

    protected final BackupDialogs dialogs;

    protected final LibraryStore store;

    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private volatile boolean cancelled;

    protected BackupFlow(Activity activity) {
        this.activity = activity;
        this.context = activity.getApplicationContext();
        this.dialogs = new BackupDialogs(activity);
        this.store = new LibraryStore(this.context);
    }

    protected abstract void showFailure(Exception failure, String reason);

    protected final void runInBackground(String failureReason, BackupTask task) {
        new Thread(() -> {
            try {
                task.run();
            } catch (IOException | JSONException | RuntimeException ex) {
                if (!this.cancelled) {
                    Log.w(PatchSettings.LOG_TAG, "Backup task failed", ex);
                    continueOnScreen(() -> showFailure(ex, failureReason));
                }
            }
        }, WORKER_NAME).start();
    }

    protected final void continueOnScreen(Runnable next) {
        this.mainThread.post(() -> {
            if (isScreenGone()) {
                Toast.makeText(this.context, "Showly was closed. Try again.", Toast.LENGTH_LONG).show();
                return;
            }
            this.dialogs.dismissProgress();
            if (!this.cancelled) {
                next.run();
            }
        });
    }

    protected final void runOnMainThread(Runnable action) {
        this.mainThread.post(action);
    }

    protected final boolean isScreenGone() {
        return this.activity.isDestroyed() || this.activity.isFinishing();
    }

    protected final void cancel() {
        this.cancelled = true;
    }

    protected final boolean isCancelled() {
        return this.cancelled;
    }

}
