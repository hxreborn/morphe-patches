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
package app.hxreborn.extension.internetspeedmeter.statusbar;

import java.util.Arrays;
import java.util.List;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;

@SuppressWarnings("unused")
public final class StatusBarChannel {

    private static final List<String> SILENT_CHANNEL_IDS = Arrays.asList("show_lockscreen_v2", "hide_lockscreen_v2");

    private StatusBarChannel() {

    }

    @TargetApi(Build.VERSION_CODES.O)
    @SuppressLint("UseRequiresApi")
    public static void replaceSilentChannels(NotificationManager manager, NotificationChannel channel) {
        channel.setImportance(NotificationManager.IMPORTANCE_DEFAULT);
        channel.setSound(null, null);
        channel.enableVibration(false);
        manager.createNotificationChannel(channel);
        for (String silentChannelId : SILENT_CHANNEL_IDS) {
            manager.deleteNotificationChannel(silentChannelId);
        }
    }

}
