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
package hx.downloads;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.widget.TextView;
import hx.loopback.DashServer;
import hx.platform.Notices;
import hx.quality.TvPlayInfo;
import hx.source.SignedResource;
import hx.util.Logs;
import org.json.JSONException;

@SuppressWarnings("unused")
public final class TvDownloads {

    private static final String NO_VIDEO = "No video to download yet";

    private static final String STARTED = "Downloading to " + DownloadFolder.DEFAULT;

    private static final String NOT_STARTED = "Download failed";

    private static final String DOWNLOAD_SERVICE = "app.hxreborn.extension.movieboxtv.downloads.DownloadService";

    private static volatile String shownKey;

    private static volatile Pair<Uri, byte[]> shownPlayInfo;

    private TvDownloads() {
    }

    public static void setShownVideo(String subjectId, Integer season, Integer episode) {
        shownKey = (season != null && episode != null) ? SignedResource.key(subjectId, season, episode) : null;
    }

    public static boolean rewrites(String url) {
        return TvPlayInfo.rewrites(url);
    }

    public static byte[] rewrite(String url, byte[] playInfo) {
        Uri request = Uri.parse(url);
        String key = SignedResource.key(request);
        if (key != null && key.equals(shownKey)) {
            shownPlayInfo = Pair.create(request, playInfo);
        }
        return playInfo;
    }

    public static void bindButton(View playButton, int buttonId, int titleId) {
        View button = ((View) playButton.getParent()).findViewById(buttonId);
        TextView label = button.findViewById(android.R.id.text1);
        Typeface typeface = label.getTypeface();
        button.setOnFocusChangeListener(
                (view, focused) -> label.setTypeface(focused ? Typeface.create(typeface, Typeface.BOLD) : typeface));
        button.setOnClickListener((view) -> chooseQuality((Activity) view.getContext(),
                ((TextView) view.getRootView().findViewById(titleId)).getText().toString()));
    }

    private static TvVideo shownVideo() {
        Pair<Uri, byte[]> response = shownPlayInfo;
        if (response == null || !SignedResource.key(response.first).equals(shownKey)) {
            return null;
        }
        try {
            return TvVideo.fromPlayInfo(response.first, response.second);
        } catch (JSONException ex) {
            Log.w(Logs.TAG, "TV playback response lists no downloads");
            return null;
        }
    }

    static void chooseQuality(Activity activity, String title) {
        TvVideo video = shownVideo();
        if (video == null || video.qualities.length == 0) {
            Notices.show(NO_VIDEO);
            return;
        }
        if (StoragePrompt.isNeeded(activity)) {
            StoragePrompt.open(activity, title);
            return;
        }
        new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert).setTitle(title)
            .setItems(video.qualities,
                    (dialog, quality) -> download(activity, video.url(quality), video.fileName(title, quality)))
            .show();
    }

    @SuppressWarnings("deprecation")
    private static void download(Context context, String url, String fileName) {
        try {
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url)).setTitle(fileName)
                .setMimeType("video/mp4")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_MOVIES,
                        DownloadFolder.SUBFOLDER + "/" + fileName);
            request.allowScanningByMediaScanner();
            long id = ((DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE)).enqueue(request);
            if (DashServer.isLoopbackUrl(url)) {
                context.startService(new Intent().setClassName(context, DOWNLOAD_SERVICE)
                    .putExtra(DownloadManager.EXTRA_DOWNLOAD_ID, id));
            }
            Notices.show(STARTED);
        } catch (IllegalArgumentException | IllegalStateException | SecurityException ex) {
            Log.w(Logs.TAG, "TV download not started", ex);
            Notices.show(NOT_STARTED);
        }
    }

}
