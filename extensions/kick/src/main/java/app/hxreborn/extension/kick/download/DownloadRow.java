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

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import app.hxreborn.extension.kick.settings.PatchesMenu;

@SuppressWarnings("unused")
public final class DownloadRow {

    private static final String PLAYER_LINK_PREFIX = PatchesMenu.LINK;

    private static final String FALLBACK_TITLE = "Kick video";

    private static final int PERMISSION_REQUEST_CODE = 0x4B44;

    private DownloadRow() {
    }

    public static boolean open(Activity activity, String link) {
        if (activity == null || link == null || !link.startsWith(PLAYER_LINK_PREFIX) || link.equals(PatchesMenu.LINK)) {
            return false;
        }
        String playerId = link.substring(PLAYER_LINK_PREFIX.length());
        activity.runOnUiThread(() -> {
            if (StoragePrompt.isNeeded(activity)) {
                StoragePrompt.open(activity, playerId);
            } else {
                download(activity, playerId);
            }
        });
        return true;
    }

    static void download(Activity activity, String playerId) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && activity
            .checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            activity.requestPermissions(new String[] { Manifest.permission.POST_NOTIFICATIONS },
                    PERMISSION_REQUEST_CODE);
        }
        for (Object player : HostVideo.players()) {
            String url = HostVideo.url(player);
            if (playerId.equals(HostVideo.playerId(player)) && url != null) {
                start(activity,
                        new Intent(activity, DownloadService.class).putExtra(DownloadService.EXTRA_URL, url)
                            .putExtra(DownloadService.EXTRA_TITLE, titleOrFallback(HostVideo.title(player)))
                            .putExtra(DownloadService.EXTRA_MAX_QUALITY, HostVideo.maxQuality(player)));
                return;
            }
        }
    }

    static String titleOrFallback(CharSequence title) {
        return (title == null || title.toString().trim().isEmpty()) ? FALLBACK_TITLE : title.toString();
    }

    private static void start(Activity activity, Intent download) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            activity.startForegroundService(download);
        } else {
            activity.startService(download);
        }
    }

}
