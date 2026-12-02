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
package hx.downloads;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import hx.platform.Notices;
import hx.util.Logs;

final class ExportQueue {

    static final int IDLE = -1;

    static final int WAITING = -2;

    static final int FAILED = -3;

    private static final ExportQueue INSTANCE = new ExportQueue();

    private final ExecutorService worker = Executors.newSingleThreadExecutor();

    private final Handler main = new Handler(Looper.getMainLooper());

    private final Map<String, Integer> progressByPath = new HashMap<>();

    private WeakReference<ExportProgress> listener;

    private ExportQueue() {
    }

    static ExportQueue get() {
        return INSTANCE;
    }

    int progressOf(String path) {
        Integer progress = this.progressByPath.get(path);
        return (progress != null) ? progress : IDLE;
    }

    void listen(ExportProgress listener) {
        this.listener = (listener != null) ? new WeakReference<>(listener) : null;
    }

    void enqueue(Context context, DownloadRow row, DefaultDownloadKey defaultKey) {
        Context application = context.getApplicationContext();
        ClassLoader hostLoader = context.getClassLoader();
        publish(row.path(), WAITING);
        this.worker.execute(() -> export(application, hostLoader, row, defaultKey));
    }

    private void export(Context application, ClassLoader hostLoader, DownloadRow row, DefaultDownloadKey defaultKey) {
        try {
            DownloadCipher cipher = null;
            if (row.isEncrypted()) {
                byte[] key = row.usesStoredKey() ? row.storedKey() : defaultKey.read(hostLoader);
                cipher = new DownloadCipher(key, row.iv(), row.sizeBytes());
            }
            new MovieExport(application.getContentResolver()).save(row, cipher, this::publish);
            publish(row.path(), IDLE);
            Notices.show("Saved " + row.fileName() + " to " + MovieExport.FOLDER);
        } catch (IOException | GeneralSecurityException | ReflectiveOperationException | RuntimeException ex) {
            Log.e(Logs.TAG, "cannot save a download to " + MovieExport.FOLDER, ex);
            publish(row.path(), FAILED);
            Notices.show("Cannot save " + row.fileName());
        }
    }

    private void publish(String path, int progress) {
        this.main.post(() -> {
            if (progress == IDLE) {
                this.progressByPath.remove(path);
            } else {
                this.progressByPath.put(path, progress);
            }
            notifyListener(path, progress);
        });
    }

    private void notifyListener(String path, int progress) {
        ExportProgress current = (this.listener != null) ? this.listener.get() : null;
        if (current != null) {
            current.onProgress(path, progress);
        }
    }

}
