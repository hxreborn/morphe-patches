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
package app.hxreborn.extension.localsend.received;

import java.io.File;
import java.util.Locale;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;
import android.webkit.MimeTypeMap;

final class ReceivedNotification {

    private static final String CHANNEL_ID = "hx_localsend_received";

    private static final String ROOT_PATH_NAME = "root";

    private static final String ANY_MIME_TYPE = "*/*";

    private static final int NOTIFICATION_ID = 0x4C54;

    private static final int CONTENT_REQUEST_CODE = 0;

    private static final int SHARE_REQUEST_CODE = 1;

    private static final String ANDROID_PACKAGE = "android";

    private static final long UPDATE_INTERVAL_MS = 1000L;

    private final Context context;

    private final ReceivedStrings strings;

    private final String fileProviderAuthority;

    private final Handler mainThread;

    private final NotificationManager manager;

    private final Runnable postTask = this::postNotification;

    private int count;

    private String lastPath;

    private boolean lastOpensFile;

    private long lastPostMs = -UPDATE_INTERVAL_MS;

    private boolean postPending;

    ReceivedNotification(Context context, ReceivedStrings strings, String fileProviderAuthority, Handler mainThread) {
        this.context = context;
        this.strings = strings;
        this.fileProviderAuthority = fileProviderAuthority;
        this.mainThread = mainThread;
        this.manager = context.getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            this.manager.createNotificationChannel(new NotificationChannel(CHANNEL_ID, strings.channelName(),
                    NotificationManager.IMPORTANCE_DEFAULT));
        }
    }

    void add(String path, boolean opensFile) {
        if (!this.postPending && SystemClock.uptimeMillis() - this.lastPostMs >= UPDATE_INTERVAL_MS && !isShowing()) {
            this.count = 0;
        }
        this.count++;
        this.lastPath = path;
        this.lastOpensFile = opensFile;
        if (!this.postPending) {
            this.postPending = true;
            this.mainThread.postAtTime(this.postTask, this.lastPostMs + UPDATE_INTERVAL_MS);
        }
    }

    void resetCount() {
        this.mainThread.removeCallbacks(this.postTask);
        this.postPending = false;
        this.count = 0;
    }

    private void postNotification() {
        this.postPending = false;
        this.lastPostMs = SystemClock.uptimeMillis();
        String name = new File(this.lastPath).getName();
        Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                ? new Notification.Builder(this.context, CHANNEL_ID) : new Notification.Builder(this.context);
        builder.setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle((this.count == 1) ? this.strings.one(name) : this.strings.many(this.count))
            .setOnlyAlertOnce(true)
            .setAutoCancel(true);
        if (this.count > 1) {
            builder.setContentText(name);
        }
        PendingIntent content = contentIntent();
        if (content != null) {
            builder.setContentIntent(content);
        }
        if (opensSingleFile()) {
            builder.addAction(shareAction());
        }
        this.manager.notify(NOTIFICATION_ID, builder.build());
    }

    private boolean isShowing() {
        for (StatusBarNotification active : this.manager.getActiveNotifications()) {
            if (active.getId() == NOTIFICATION_ID) {
                return true;
            }
        }
        return false;
    }

    private boolean opensSingleFile() {
        return this.count == 1 && this.lastOpensFile && !this.fileProviderAuthority.isEmpty();
    }

    private Notification.Action shareAction() {
        Uri uri = fileUri(this.lastPath);
        Intent send = new Intent(Intent.ACTION_SEND).setType(mimeType(this.lastPath))
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        send.setClipData(ClipData.newRawUri(null, uri));
        Intent chooser = Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent share = PendingIntent.getActivity(this.context, SHARE_REQUEST_CODE, chooser,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_CANCEL_CURRENT);
        Icon icon = Icon.createWithResource(ANDROID_PACKAGE, android.R.drawable.ic_menu_share);
        return new Notification.Action.Builder(icon, this.strings.share(), share).build();
    }

    private PendingIntent contentIntent() {
        Intent intent;
        if (opensSingleFile()) {
            intent = new Intent(Intent.ACTION_VIEW).setDataAndType(fileUri(this.lastPath), mimeType(this.lastPath))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        } else {
            intent = this.context.getPackageManager().getLaunchIntentForPackage(this.context.getPackageName());
        }
        if (intent == null) {
            return null;
        }
        return PendingIntent.getActivity(this.context, CONTENT_REQUEST_CODE, intent, PendingIntent.FLAG_IMMUTABLE);
    }

    private Uri fileUri(String path) {
        return new Uri.Builder().scheme(ContentResolver.SCHEME_CONTENT)
            .authority(this.fileProviderAuthority)
            .appendPath(ROOT_PATH_NAME)
            .appendEncodedPath(Uri.encode(path.substring(1), "/"))
            .build();
    }

    private static String mimeType(String path) {
        String extension = path.substring(path.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        String type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
        return (type != null) ? type : ANY_MIME_TYPE;
    }

}
