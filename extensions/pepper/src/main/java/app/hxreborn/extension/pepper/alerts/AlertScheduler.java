/*
 * Copyright (C) 2026 hxreborn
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
 * Additional term under GPLv3 Section 7(b): When conveying this material
 * or modified versions, preserve this notice and credit hxreborn for this
 * material in any Appropriate Legal Notices displayed by works containing it.
 */
package app.hxreborn.extension.pepper.alerts;

import java.util.concurrent.atomic.AtomicBoolean;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;

final class AlertScheduler {

    private static final long MILLIS_PER_HOUR = 60L * 60L * 1000L;

    private static final String LOG_TAG = "hxPepper";

    private static final int PERIODIC_JOB_ID = 7413001;

    private static final int IMMEDIATE_JOB_ID = 7413002;

    private static final long IMMEDIATE_DEADLINE_MS = 2000L;

    private static final AtomicBoolean APP_LAUNCH_CHECK_REQUESTED = new AtomicBoolean();

    private AlertScheduler() {
    }

    @SuppressLint("MissingPermission")
    static void ensureScheduled(Context context) {
        JobScheduler scheduler = scheduler(context);
        LocalAlertStore store = new LocalAlertStore(context);
        if (store.isEmpty()) {
            scheduler.cancel(PERIODIC_JOB_ID);
            scheduler.cancel(IMMEDIATE_JOB_ID);
            return;
        }
        if (store.checksOnAppLaunch()) {
            scheduler.cancel(PERIODIC_JOB_ID);
            return;
        }
        long periodMs = store.checkIntervalHours() * MILLIS_PER_HOUR;
        ComponentName service = jobService(context);
        for (JobInfo pending : scheduler.getAllPendingJobs()) {
            if (pending.getId() == PERIODIC_JOB_ID && service.equals(pending.getService())
                    && pending.getIntervalMillis() == periodMs) {
                return;
            }
        }
        JobInfo.Builder periodic = jobInfo(context, PERIODIC_JOB_ID).setPeriodic(periodMs);
        if (context
            .checkSelfPermission(Manifest.permission.RECEIVE_BOOT_COMPLETED) == PackageManager.PERMISSION_GRANTED) {
            periodic.setPersisted(true);
        }
        schedule(scheduler, periodic.build());
    }

    static void requestAppLaunchCheck(Context context) {
        LocalAlertStore store = new LocalAlertStore(context);
        if (store.checksOnAppLaunch() && !store.isEmpty() && APP_LAUNCH_CHECK_REQUESTED.compareAndSet(false, true)) {
            requestImmediateRun(context);
        }
    }

    static void requestImmediateRun(Context context) {
        schedule(scheduler(context),
                jobInfo(context, IMMEDIATE_JOB_ID).setOverrideDeadline(IMMEDIATE_DEADLINE_MS).build());
    }

    private static JobScheduler scheduler(Context context) {
        return (JobScheduler) context.getSystemService(Context.JOB_SCHEDULER_SERVICE);
    }

    private static JobInfo.Builder jobInfo(Context context, int jobId) {
        return new JobInfo.Builder(jobId, jobService(context)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY);
    }

    private static ComponentName jobService(Context context) {
        return new ComponentName(context, AlertJobService.class);
    }

    private static void schedule(JobScheduler scheduler, JobInfo info) {
        if (scheduler.schedule(info) != JobScheduler.RESULT_SUCCESS) {
            Log.w(LOG_TAG, "Local alert job " + info.getId() + " was not scheduled");
        }
    }

}
