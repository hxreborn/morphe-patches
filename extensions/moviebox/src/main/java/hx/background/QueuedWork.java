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

import java.io.File;
import java.util.List;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteStatement;
import android.util.Log;
import hx.util.Logs;

final class QueuedWork {

    private static final String DATABASE = "androidx.work.workdb";

    private static final String CANCEL_PENDING_WORK = "UPDATE WorkSpec SET state = 5 WHERE state IN (0, 4) "
            + "AND worker_class_name = ?";

    private QueuedWork() {
    }

    static int cancel(Context context, List<String> workers) {
        File database = new File(context.getNoBackupFilesDir(), DATABASE);
        if (!database.isFile()) {
            return 0;
        }
        int cancelled = 0;
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(database.getPath(), null,
                SQLiteDatabase.OPEN_READWRITE | SQLiteDatabase.ENABLE_WRITE_AHEAD_LOGGING);
                SQLiteStatement update = db.compileStatement(CANCEL_PENDING_WORK)) {
            for (String worker : workers) {
                update.bindString(1, worker);
                cancelled += update.executeUpdateDelete();
            }
        } catch (SQLiteException ex) {
            Log.e(Logs.TAG, "cannot cancel the stopped background workers", ex);
        }
        return cancelled;
    }

}
