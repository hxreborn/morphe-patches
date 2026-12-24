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
package hx.quality;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import android.os.SystemClock;
import android.util.Log;
import hx.source.Endpoints;
import hx.util.Logs;
import hx.util.RemoteFile;
import org.json.JSONObject;

public final class NoticeClip {

    private static final long MIN_BYTES_PER_SECOND = 12 * 1024L;

    private static final long SIZE_LOOKUP_TIMEOUT_MS = 2000L;

    private static final long UNKNOWN_SIZE = -1L;

    private final Map<String, FutureTask<Long>> sizeLookups = new HashMap<>();

    private final long deadlineMs = SystemClock.elapsedRealtime() + SIZE_LOOKUP_TIMEOUT_MS;

    private NoticeClip() {
    }

    public static boolean isNotice(JSONObject file) {
        return Endpoints.carriesUpgradeNotice(file.optString("url")) || isTooSmall(file.optLong("size"), file);
    }

    static NoticeClip startSizeLookups(List<JSONObject> files) {
        NoticeClip clip = new NoticeClip();
        for (JSONObject file : files) {
            String url = file.optString("url");
            if (!isNotice(file) && !clip.sizeLookups.containsKey(url)) {
                FutureTask<Long> lookup = new FutureTask<>(() -> RemoteFile.probeLength(url));
                clip.sizeLookups.put(url, lookup);
                Thread worker = new Thread(lookup, "hx-tv-file-size");
                worker.setDaemon(true);
                worker.start();
            }
        }
        return clip;
    }

    List<JSONObject> removeFrom(List<JSONObject> files) {
        List<JSONObject> episodeFiles = new ArrayList<>();
        for (JSONObject file : files) {
            if (!isNotice(file) && !isTooSmall(awaitSize(file.optString("url")), file)) {
                episodeFiles.add(file);
            }
        }
        return episodeFiles;
    }

    void cancelSizeLookups() {
        for (FutureTask<Long> lookup : this.sizeLookups.values()) {
            lookup.cancel(true);
        }
    }

    private long awaitSize(String url) {
        try {
            long remainingMs = Math.max(0L, this.deadlineMs - SystemClock.elapsedRealtime());
            return this.sizeLookups.get(url).get(remainingMs, TimeUnit.MILLISECONDS);
        } catch (ExecutionException ex) {
            if (!(ex.getCause() instanceof IOException) && !(ex.getCause() instanceof NumberFormatException)) {
                throw new IllegalStateException(ex.getCause());
            }
            Log.w(Logs.TAG, "TV file size not read");
        } catch (TimeoutException ex) {
            Log.w(Logs.TAG, "TV file size not read in " + SIZE_LOOKUP_TIMEOUT_MS + " ms");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        return UNKNOWN_SIZE;
    }

    private static boolean isTooSmall(long bytes, JSONObject file) {
        return bytes > 0 && bytes < file.optInt("duration") * MIN_BYTES_PER_SECOND;
    }

}
