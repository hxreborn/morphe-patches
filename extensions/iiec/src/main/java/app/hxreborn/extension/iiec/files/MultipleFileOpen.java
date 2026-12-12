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
package app.hxreborn.extension.iiec.files;

import java.io.File;
import java.util.ArrayList;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.widget.ListView;

@SuppressWarnings("unused")
public final class MultipleFileOpen {

    static final String EXTRA_FILE_DIR = "extra_file_dir";

    static final String EXTRA_MORE_FILE_PATHS = "hx_extra_more_file_paths";

    private static final String EXTRA_MODE = "mode";

    private static final String MODE_OPEN_FILE = "mode_open_file";

    private MultipleFileOpen() {
    }

    public static void attach(ListView list) {
        Activity activity = activityOf(list.getContext());
        if (activity != null && MODE_OPEN_FILE.equals(activity.getIntent().getStringExtra(EXTRA_MODE))) {
            FileSelection.install(activity, list);
        }
    }

    public static boolean addSelectionActions(Activity activity, Menu menu) {
        FileSelection selection = FileSelection.of(activity);
        return selection != null && selection.addActions(menu);
    }

    public static boolean clearSelection(Activity activity) {
        FileSelection selection = FileSelection.of(activity);
        return selection != null && selection.clear();
    }

    public static void openMoreFiles(Activity activity, int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK || data == null) {
            return;
        }
        ArrayList<String> paths = data.getStringArrayListExtra(EXTRA_MORE_FILE_PATHS);
        if (paths != null) {
            openNext(activity, requestCode, resultCode, paths, 0);
        }
    }

    private static void openNext(Activity activity, int requestCode, int resultCode, ArrayList<String> paths,
            int index) {
        if (index >= paths.size() || activity.isFinishing()) {
            return;
        }
        new Handler(Looper.getMainLooper()).post(() -> {
            deliverResult(activity, requestCode, resultCode, new Intent().putExtra(EXTRA_FILE_DIR, paths.get(index)));
            openNext(activity, requestCode, resultCode, paths, index + 1);
        });
    }

    private static Activity activityOf(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            current = ((ContextWrapper) current).getBaseContext();
        }
        return null;
    }

    static File itemFile(Object item) {
        return null;
    }

    static int listViewId() {
        return 0;
    }

    static int bottomBarId() {
        return 0;
    }

    static int fileNameId() {
        return 0;
    }

    static int openButtonId() {
        return 0;
    }

    private static void deliverResult(Activity activity, int requestCode, int resultCode, Intent data) {
    }

}
