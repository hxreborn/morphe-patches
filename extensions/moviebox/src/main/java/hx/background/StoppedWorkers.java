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
package hx.background;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import android.content.Context;
import android.util.Log;
import hx.util.Logs;
import hx.util.Streams;

public final class StoppedWorkers {

    static final String ASSET = "hx_stopped_workers";

    private static final String THREAD_NAME = "hxStoppedWorkers";

    private StoppedWorkers() {
    }

    public static void cancelIfEnabled(Context context) {
        List<String> workers;
        try (InputStream asset = context.getAssets().open(ASSET)) {
            workers = parse(asset);
        } catch (FileNotFoundException ex) {
            return;
        } catch (IOException ex) {
            Log.e(Logs.TAG, "cannot read " + ASSET, ex);
            return;
        }
        Context app = context.getApplicationContext();
        new Thread(() -> cancel(app, workers), THREAD_NAME).start();
    }

    static List<String> parse(InputStream asset) throws IOException {
        List<String> workers = new ArrayList<>();
        for (String line : new String(Streams.readAll(asset), StandardCharsets.UTF_8).split("\n")) {
            String worker = line.trim();
            if (!worker.isEmpty()) {
                workers.add(worker);
            }
        }
        if (workers.isEmpty()) {
            throw new IOException(ASSET + " names no worker");
        }
        return workers;
    }

    private static void cancel(Context context, List<String> workers) {
        int cancelled = QueuedWork.cancel(context, workers);
        if (cancelled > 0) {
            Log.i(Logs.TAG, "cancelled " + cancelled + " pending work requests of stopped workers");
        }
    }

}
