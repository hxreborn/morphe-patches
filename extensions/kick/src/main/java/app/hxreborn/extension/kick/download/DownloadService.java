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
package app.hxreborn.extension.kick.download;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.TimeUnit;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.util.Log;
import android.widget.Toast;

import app.hxreborn.extension.kick.PatchSettings;

@SuppressWarnings("deprecation")
public final class DownloadService extends Service {

    static final String EXTRA_URL = "url";

    static final String EXTRA_TITLE = "title";

    static final String EXTRA_MAX_QUALITY = "max_quality";

    private static final String ACTION_CANCEL = "app.hxreborn.extension.kick.download.CANCEL";

    private static final String CHANNEL_ID = "hx_kick_downloads";

    private static final String FAILED = "Download failed";

    private static final int PROGRESS_ID = 0x4B44;

    private static final int RESULT_ID = PROGRESS_ID + 1;

    private static final long RETRY_DELAY_MS = 10_000;

    private static final long MAX_DURATION_MS = TimeUnit.HOURS.toMillis(6);

    private NotificationManager notifications;

    private VideoDownload active;

    private volatile Notification progress;

    private volatile boolean timedOut;

    private int latestStartId;

    @Override
    public void onCreate() {
        this.notifications = getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            this.notifications.createNotificationChannel(
                    new NotificationChannel(CHANNEL_ID, "Downloads", NotificationManager.IMPORTANCE_LOW));
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        this.latestStartId = startId;
        if (ACTION_CANCEL.equals(intent.getAction())) {
            if (this.active != null) {
                this.active.cancel();
            } else {
                stopSelf(startId);
            }
            return START_NOT_STICKY;
        }
        String message = "Another download is still running";
        if (this.active == null) {
            message = "Download started";
            VideoDownload download = new VideoDownload(intent.getStringExtra(EXTRA_URL),
                    intent.getIntExtra(EXTRA_MAX_QUALITY, 0), RETRY_DELAY_MS);
            String title = intent.getStringExtra(EXTRA_TITLE);
            this.active = download;
            this.progress = progress(title, 0);
            new Thread(() -> save(download, title), "hxKickDownload").start();
        }
        startForeground(PROGRESS_ID, this.progress);
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        return START_NOT_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    public void onTimeout(int startId, int serviceType) {
        this.timedOut = true;
        stopSelf();
    }

    @Override
    public void onDestroy() {
        if (this.active != null) {
            this.active.cancel();
        }
    }

    private void save(VideoDownload download, String title) {
        PowerManager.WakeLock wakeLock = getSystemService(PowerManager.class)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "hxKick:download");
        wakeLock.acquire(MAX_DURATION_MS);
        String result = saveToMovies(download, title);
        new Handler(Looper.getMainLooper()).post(() -> finish(title, result));
        if (wakeLock.isHeld()) {
            wakeLock.release();
        }
    }

    private String saveToMovies(VideoDownload download, String title) {
        MovieFile file = null;
        try {
            file = new MovieFile(this, title, download.isMp4());
            try (OutputStream output = file.open()) {
                write(download, output, title);
            }
            file.publish();
            return "Saved to Movies";
        } catch (IOException | RuntimeException ex) {
            if (file != null) {
                file.delete();
            }
            if (download.isCancelled()) {
                return this.timedOut ? FAILED : null;
            }
            Log.w(PatchSettings.LOG_TAG, "Video download failed", ex);
            return FAILED;
        }
    }

    private void write(VideoDownload download, OutputStream output, String title) throws IOException {
        List<Segment> segments = download.segments();
        int shownPercent = 0;
        for (int i = 0; i < segments.size(); i++) {
            download.fetch(segments.get(i)).writeTo(output);
            int percent = 100 * (i + 1) / segments.size();
            if (percent != shownPercent) {
                shownPercent = percent;
                this.progress = progress(title, percent);
                this.notifications.notify(PROGRESS_ID, this.progress);
            }
        }
    }

    private void finish(String title, String result) {
        this.active = null;
        stopForeground(true);
        if (result != null) {
            this.notifications.notify(RESULT_ID,
                    notification(title, android.R.drawable.stat_sys_download_done).setContentText(result).build());
        }
        stopSelf(this.latestStartId);
    }

    private Notification progress(String title, int percent) {
        PendingIntent cancel = PendingIntent.getService(this, 0,
                new Intent(this, DownloadService.class).setAction(ACTION_CANCEL), PendingIntent.FLAG_IMMUTABLE);
        return notification(title, android.R.drawable.stat_sys_download).setContentText(percent + "%")
            .setProgress(100, percent, false)
            .setOngoing(true)
            .addAction(new Notification.Action.Builder(0, "Cancel", cancel).build())
            .build();
    }

    private Notification.Builder notification(String title, int icon) {
        Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this).setPriority(Notification.PRIORITY_LOW);
        return builder.setSmallIcon(icon).setContentTitle(title);
    }

}
